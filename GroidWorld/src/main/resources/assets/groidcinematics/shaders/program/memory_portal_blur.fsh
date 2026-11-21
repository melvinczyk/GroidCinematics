#version 150

const int blur = 4;
uniform sampler2D DiffuseSampler;
uniform sampler2D TimedoorSampler;
uniform float GameTime;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

void main() {

    vec4 worldColor = texture(DiffuseSampler, texCoord);
    vec4 timedoorColor = texture(TimedoorSampler, texCoord);

    vec2 refractedCoord = texCoord + vec2(0.01, -0.02);
    vec4 sum = vec4(0);

    sum += texture(DiffuseSampler, vec2(refractedCoord.x - 4.0 * blur * oneTexel.x, refractedCoord.y - 4.0 * blur * oneTexel.y)) * 0.0162162162;
    sum += texture(DiffuseSampler, vec2(refractedCoord.x - 3.0 * blur * oneTexel.x, refractedCoord.y - 3.0 * blur * oneTexel.y)) * 0.0540540541;
    sum += texture(DiffuseSampler, vec2(refractedCoord.x - 2.0 * blur * oneTexel.x, refractedCoord.y - 2.0 * blur * oneTexel.y)) * 0.1216216216;
    sum += texture(DiffuseSampler, vec2(refractedCoord.x - 1.0 * blur * oneTexel.x, refractedCoord.y - 1.0 * blur * oneTexel.y)) * 0.1945945946;

    sum += worldColor * 0.2270270270;

    sum += texture(DiffuseSampler, vec2(refractedCoord.x + 1.0 * blur * oneTexel.x, refractedCoord.y + 1.0 * blur * oneTexel.y)) * 0.1945945946;
    sum += texture(DiffuseSampler, vec2(refractedCoord.x + 2.0 * blur * oneTexel.x, refractedCoord.y + 2.0 * blur * oneTexel.y)) * 0.1216216216;
    sum += texture(DiffuseSampler, vec2(refractedCoord.x + 3.0 * blur * oneTexel.x, refractedCoord.y + 3.0 * blur * oneTexel.y)) * 0.0540540541;
    sum += texture(DiffuseSampler, vec2(refractedCoord.x + 4.0 * blur * oneTexel.x, refractedCoord.y + 4.0 * blur * oneTexel.y)) * 0.0162162162;

    // spectral: the world ghosts through, drained and tinted; drifting wisps, light curtains and sparks inside; the lit edge as a cold glow; a bloom beyond the frame
    float t = GameTime * 1200.0;
    float inside = step(0.01, timedoorColor.a);
    float m = max(timedoorColor.r, max(timedoorColor.g, timedoorColor.b));
    vec3 hue = timedoorColor.rgb / max(m, 0.001);
    float rim = clamp((m - 0.32) / 0.7, 0.0, 1.0);
    float breath = 0.82 + 0.18 * sin(t * 0.7);
    float w1 = 0.5 + 0.5 * sin(texCoord.y * 26.0 - t * 1.1 + sin(texCoord.x * 17.0 + t * 0.6) * 2.2);
    float w2 = 0.5 + 0.5 * sin(texCoord.x * 41.0 + t * 0.8 + sin(texCoord.y * 31.0 - t * 0.5) * 1.7);
    float wisp = w1 * w2;
    vec3 irid = mix(hue, hue.gbr, 0.5 + 0.5 * sin(texCoord.y * 9.0 + t * 0.4 + wisp * 2.5)) * 0.8 + vec3(0.2);   // the colour drifts toward its neighbour: pearl, not paint
    float curtain = pow(0.5 + 0.5 * sin(texCoord.x * 64.0 + sin(texCoord.y * 3.0 - t * 0.7) * 2.4 + t * 0.3), 5.0) * (0.35 + 0.65 * wisp);
    vec2 cell = floor(texCoord * vec2(300.0, 170.0) + vec2(0.0, t * 3.0));
    float spark = step(0.9965, fract(sin(dot(cell, vec2(12.9898, 78.233))) * 43758.5453)) * (0.5 + 0.5 * sin(t * 3.0 + cell.x));
    float luma = dot(sum.rgb, vec3(0.299, 0.587, 0.114));
    vec3 ghost = mix(sum.rgb, vec3(luma) * irid * 1.6, 0.45) * 0.85;
    vec3 mist = irid * (0.16 + 0.62 * wisp * wisp) * breath;
    vec3 glow = mix(hue, vec3(1.0), 0.5) * pow(rim, 1.2) * 1.5;
    vec3 body = ghost + mist + irid * curtain * 0.55 * breath + vec3(spark) * 0.9 + glow;
    float solid = 0.52 + 0.4 * rim + 0.22 * wisp;                      // the body is a veil: the hall shows through it, the rim and the wisps hold
    vec3 inner = mix(worldColor.rgb, body, min(solid, 1.0));

    // the bloom: the doorway's light spills past its frame (rings of samples of the doorway's own colour, fading out to ~100 px)
    vec3 halo = vec3(0.0);
    float norm = 0.0;
    for (int i = 0; i < 12; i++) {
        float a = float(i) * 0.5235988;
        vec2 dir = vec2(cos(a), sin(a));
        for (int j = 1; j <= 5; j++) {
            vec4 s = texture(TimedoorSampler, texCoord + dir * float(j) * 20.0 * oneTexel);
            float sm = max(s.r, max(s.g, s.b));
            float w = exp(-float(j) * 0.5);
            halo += (s.rgb / max(sm, 0.001)) * step(0.01, s.a) * w;
            norm += w;
        }
    }
    halo /= norm;
    vec3 bloom = worldColor.rgb + halo * (0.55 + 0.15 * sin(t * 0.8)) * (0.6 + 0.4 * breath);
    fragColor = vec4(mix(bloom, inner, inside), 1);
}

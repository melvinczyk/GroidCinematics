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

    // spectral: the world ghosts through, drained and tinted; drifting wisps inside; the lit edge (the box's rim, colour max-normalised in PortalFx) as a cold glow
    float t = GameTime * 1200.0;
    float m = max(timedoorColor.r, max(timedoorColor.g, timedoorColor.b));
    vec3 hue = timedoorColor.rgb / max(m, 0.001);
    float rim = clamp((m - 0.32) / 0.7, 0.0, 1.0);
    float w1 = 0.5 + 0.5 * sin(texCoord.y * 26.0 - t * 1.1 + sin(texCoord.x * 17.0 + t * 0.6) * 2.2);
    float w2 = 0.5 + 0.5 * sin(texCoord.x * 41.0 + t * 0.8 + sin(texCoord.y * 31.0 - t * 0.5) * 1.7);
    float wisp = w1 * w2;
    float luma = dot(sum.rgb, vec3(0.299, 0.587, 0.114));
    vec3 ghost = mix(sum.rgb, vec3(luma) * hue * 1.8, 0.4) * 0.9;
    vec3 mist = hue * (0.05 + 0.5 * wisp * wisp) * (0.6 + 0.4 * sin(t * 0.9));
    vec3 glow = mix(hue, vec3(1.0), 0.45) * pow(rim, 1.4) * 1.5;
    vec3 body = ghost + mist + glow;
    float solid = 0.55 + 0.45 * rim + 0.2 * wisp;                      // the body is a veil: the hall shows through it, the rim and the wisps hold
    fragColor = vec4(mix(worldColor.rgb, body, step(0.01, timedoorColor.a) * min(solid, 1.0)), 1);
}

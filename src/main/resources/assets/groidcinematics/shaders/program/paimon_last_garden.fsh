#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 InSize;
uniform float Time;

in vec2 texCoord;
out vec4 fragColor;

float luminance(vec3 color) {
    return dot(color, vec3(0.2126, 0.7152, 0.0722));
}

void main() {
    vec2 texel = 1.0 / max(InSize, vec2(1.0));

    float oscillation = sin(Time * 6.2831853);
    float split = 3.0 + oscillation * 1.25;

    vec3 center = texture(DiffuseSampler, texCoord).rgb;
    vec3 l = texture(DiffuseSampler, texCoord - vec2(texel.x * split, 0.0)).rgb;
    vec3 r = texture(DiffuseSampler, texCoord + vec2(texel.x * split, 0.0)).rgb;
    vec3 u = texture(DiffuseSampler, texCoord + vec2(0.0, texel.y * split * 0.55)).rgb;
    vec3 d = texture(DiffuseSampler, texCoord - vec2(0.0, texel.y * split * 0.55)).rgb;

    float g = luminance(center);
    g = smoothstep(0.12, 0.78, g);

    // Last Garden is harsher than Kneel: broken white/black engraving.
    float engraved = step(0.48 + oscillation * 0.035, g);
    float soft = smoothstep(0.30, 0.72, g);
    float mono = mix(soft, engraved, 0.63);

    float edge = length(center - (l + r + u + d) * 0.25);
    edge = smoothstep(0.045, 0.30, edge);

    // Strong but thin RGB fracture at geometry boundaries.
    vec3 splitColor = vec3(
        luminance(l),
        luminance(u + d) * 0.5,
        luminance(r)
    );

    vec3 fracture = splitColor * vec3(1.15, 0.22, 1.10);
    fracture.g += edge * 0.58;

    vec3 color = mix(vec3(mono), fracture, edge * 0.88);

    // Slight inversion pulse makes the ultimate feel like the world is failing,
    // without making the whole screen unreadable.
    float inversion = smoothstep(0.74, 1.0, abs(oscillation)) * 0.20;
    color = mix(color, vec3(1.0) - color, inversion);

    vec2 centered = texCoord * 2.0 - 1.0;
    float vignette = 1.0 - smoothstep(0.25, 1.30, dot(centered, centered));
    color *= 0.72 + vignette * 0.35;

    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}

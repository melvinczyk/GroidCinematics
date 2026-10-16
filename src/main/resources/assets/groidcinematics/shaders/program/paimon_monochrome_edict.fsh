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
    vec3 base = texture(DiffuseSampler, texCoord).rgb;

    vec3 left2  = texture(DiffuseSampler, texCoord - vec2(texel.x * 2.0, 0.0)).rgb;
    vec3 right2 = texture(DiffuseSampler, texCoord + vec2(texel.x * 2.0, 0.0)).rgb;
    vec3 up2    = texture(DiffuseSampler, texCoord + vec2(0.0, texel.y * 2.0)).rgb;
    vec3 down2  = texture(DiffuseSampler, texCoord - vec2(0.0, texel.y * 2.0)).rgb;

    float g = luminance(base);
    g = smoothstep(0.14, 0.82, g);
    float engraved = step(0.50, g);
    float hardMono = mix(g, engraved, 0.64);

    vec3 monochrome = vec3(hardMono);

    float edge = length(base - (left2 + right2 + up2 + down2) * 0.25);
    edge = smoothstep(0.08, 0.38, edge);

    float pulse = 0.78 + 0.22 * sin(Time * 6.2831853);

    // The world stays overwhelmingly black/white. Only sharp edges split into RGB.
    vec3 rgbFringe = vec3(
        luminance(left2),
        hardMono,
        luminance(right2)
    );

    rgbFringe = pow(max(rgbFringe, vec3(0.0)), vec3(0.82));
    vec3 chromaTint = vec3(1.00, 0.12 + 0.22 * pulse, 0.82);

    vec3 color = mix(monochrome, rgbFringe * chromaTint, edge * 0.70);

    // White-hot highlights and deep ink blacks.
    float highlight = smoothstep(0.76, 1.0, hardMono);
    color += vec3(highlight * 0.24);
    color *= 0.93 + 0.07 * pulse;

    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}

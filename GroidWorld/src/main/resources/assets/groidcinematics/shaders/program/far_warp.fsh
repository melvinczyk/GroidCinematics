#version 150

// The screen near the far border: a rippling lens that swells and pinches, colour split toward the edges, a cold violet grade and vignette. Strength 0..1.5.

uniform sampler2D DiffuseSampler;
uniform float Time;
uniform float Strength;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    float s = Strength;
    float k = min(s, 1.0);
    vec2 c = texCoord - 0.5;
    float r = length(c);

    // the lens: a slow swell, harder at the edges, and a ripple running down the screen
    float lens = 1.0 + s * 0.05 * sin(Time * 1.3) - s * 0.16 * r * r;
    vec2 ripple = vec2(sin(texCoord.y * 17.0 + Time * 2.3) * 0.0048, sin(texCoord.x * 13.0 - Time * 1.9 + texCoord.y * 5.0) * 0.0036) * s * (0.4 + r * 1.8);
    vec2 uv = 0.5 + c * lens + ripple;

    // colour split along the radius
    vec2 ab = c * s * 0.020 * (0.3 + r);
    vec3 col = vec3(texture(DiffuseSampler, uv + ab).r, texture(DiffuseSampler, uv).g, texture(DiffuseSampler, uv - ab).b);

    // grade: drained and cold, violet in the shadows
    float l = dot(col, vec3(0.299, 0.587, 0.114));
    col = mix(col, vec3(l) * vec3(0.86, 0.72, 1.14), 0.38 * k);
    col += (1.0 - l) * vec3(0.03, 0.0, 0.07) * k;

    // vignette that breathes
    float v = smoothstep(0.30, 0.95, r) * (0.8 + 0.2 * sin(Time * 2.1));
    col = mix(col, vec3(0.17, 0.02, 0.36), v * 0.62 * k);

    // a faint tearing at the strongest warp
    col *= 1.0 - 0.05 * clamp(s - 0.6, 0.0, 1.0) * sin(uv.y * 700.0 + Time * 35.0);

    fragColor = vec4(col, 1.0);
}

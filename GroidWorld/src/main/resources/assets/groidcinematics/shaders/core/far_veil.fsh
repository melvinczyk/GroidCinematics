#version 150

// The far border: a violet membrane (domain-warped flowing noise), rifts of cold light that crawl through it, and curtains that rise up it.
// uv is (distance along the wall in blocks, height in blocks); vertexColor.a fades it with distance.

uniform float FarTime;

in vec2 uv;
in vec4 vertexColor;
out vec4 fragColor;

float hash(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}

float fbm(vec2 p) {
    float s = 0.0, a = 0.5;
    for (int i = 0; i < 5; i++) {
        s += a * noise(p);
        p = p * 2.03 + 17.1;
        a *= 0.5;
    }
    return s;
}

void main() {
    float t = FarTime;
    vec2 p = uv * 0.085;
    vec2 w = vec2(fbm(p + vec2(0.0, -t * 0.05)), fbm(p + vec2(5.2, 1.3 - t * 0.04)));
    float n = fbm(p + 2.2 * w + vec2(t * 0.015, -t * 0.06));

    // rifts: the ridges of a second noise, thin and bright
    float r = 1.0 - abs(fbm(p * 1.7 + 3.0 * w + vec2(0.0, -t * 0.03)) * 2.0 - 1.0);
    float crack = smoothstep(0.94, 0.99, r);
    float halo = smoothstep(0.78, 0.97, r);

    // curtains: tall soft streaks drifting upward
    float cur = noise(vec2(uv.x * 0.30, uv.y * 0.018 - t * 0.22)) * noise(vec2(uv.x * 0.11 + 9.0, uv.y * 0.03 - t * 0.12));
    cur = smoothstep(0.18, 0.55, cur);

    // a slow bright swell climbing the wall
    float sweep = exp(-pow((fract(uv.y * 0.0045 - t * 0.05 + uv.x * 0.0007) - 0.5) * 7.0, 2.0));

    vec3 deep = vec3(0.02, 0.0, 0.07);
    vec3 mid = vec3(0.24, 0.04, 0.58);
    vec3 cold = vec3(0.16, 0.85, 1.0);
    vec3 col = mix(deep, mid, smoothstep(0.25, 0.8, n));
    col += cur * vec3(0.05, 0.22, 0.50);
    col += halo * 0.45 * cold;
    col += sweep * 0.18 * vec3(0.6, 0.35, 1.0);
    col = mix(col, vec3(0.88, 1.0, 1.0), crack);

    float alpha = 0.20 + 0.26 * n + 0.14 * cur + 0.22 * halo + 0.62 * crack + 0.10 * sweep;
    alpha = clamp(alpha, 0.0, 0.96) * vertexColor.a;
    if (alpha < 0.004) discard;
    fragColor = vec4(col, alpha);
}

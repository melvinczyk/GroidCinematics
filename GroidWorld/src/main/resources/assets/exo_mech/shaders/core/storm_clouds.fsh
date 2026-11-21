#version 150

uniform vec4 ColorModulator;
uniform float StormTime;
uniform float StormFlash;
uniform float DefeatGlow;
in vec3 skyDirection;
in vec4 vertexColor;
out vec4 fragColor;

float hash3(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}
float cloudNoise(vec3 p) {
    vec3 cell = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash3(cell), hash3(cell + vec3(1,0,0)), f.x),
                   mix(hash3(cell + vec3(0,1,0)), hash3(cell + vec3(1,1,0)), f.x), f.y),
               mix(mix(hash3(cell + vec3(0,0,1)), hash3(cell + vec3(1,0,1)), f.x),
                   mix(hash3(cell + vec3(0,1,1)), hash3(cell + vec3(1,1,1)), f.x), f.y), f.z);
}
float layers(vec3 p) {
    float sum = 0.0, weight = 0.56;
    for (int i = 0; i < 4; ++i) {
        sum += weight * cloudNoise(p);
        p = p * 2.03 + vec3(7.1, 13.7, 3.9);
        weight *= 0.48;
    }
    return sum;
}
void main() {
    vec3 dir = normalize(skyDirection);
    float time = StormTime;
    // 在球面方向上采样，接缝与天顶连续；横向伸展形成滚动的层状积雨云。
    vec3 p = vec3(dir.x * 3.7, dir.y * 8.5, dir.z * 3.7);
    vec3 drift = vec3(time * 0.055, -time * 0.012, time * 0.023);
    float curl = cloudNoise(p * 0.85 + drift * 0.55);
    float nearCloud = layers(p + drift + vec3(curl * 1.9, curl * 0.6, -curl));
    float farCloud = cloudNoise(p * 1.75 - drift * 0.65 + vec3(9.3, 1.2, 5.1));
    float mass = smoothstep(0.24, 0.74, nearCloud * 0.83 + farCloud * 0.17);
    float billow = smoothstep(0.38, 0.70, nearCloud) * (1.0 - smoothstep(0.62, 0.82, nearCloud));
    vec3 dark = vec3(0.019, 0.023, 0.029);
    vec3 grey = vec3(0.175, 0.185, 0.202);
    vec3 cloud = mix(dark, grey, mass) + billow * vec3(0.029, 0.031, 0.035);
    cloud *= 0.80 + 0.20 * (1.0 - abs(dir.y));
    // 核心过载渐染云层，不盖住地形，也不产生全屏白闪。
    cloud = mix(cloud, vec3(0.10 + mass * 0.34, 0.012 + mass * 0.045, 0.025 + mass * 0.055), clamp(DefeatGlow, 0.0, 1.0));
    cloud += StormFlash * (0.35 + 0.65 * mass) * vec3(0.72, 0.82, 1.0);
    fragColor = vec4(cloud, vertexColor.a) * ColorModulator;
}

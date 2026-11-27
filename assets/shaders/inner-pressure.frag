#define HIGHP

uniform sampler2D u_texture;
uniform sampler2D u_noise;

uniform vec2 u_uv;
uniform vec2 u_uv2;
uniform vec2 u_center;
uniform vec2 u_size;

uniform float u_rot;
uniform float u_scale;
uniform float u_time;
uniform float u_level;
uniform float u_activity;

varying vec2 v_texCoords;
varying vec4 v_color;

void main() {
    float mask = texture2D(u_texture, v_texCoords).a;
    if (mask < 0.001) discard;

    vec2 local = (v_texCoords - vec2(u_uv.x, u_uv2.y)) / vec2(u_uv2.x - u_uv.x, u_uv.y - u_uv2.y) - 0.5;

    vec2 point = local * u_size;

    float c = cos(u_rot);
    float s = sin(u_rot);

    vec2 world = u_center + vec2(point.x * c - point.y * s, point.x * s + point.y * c);

    float scale = max(u_scale, 1.0);
    float time = u_time / 5000.0;

    vec2 driftA = vec2(-0.9, 0.8) * time;
    vec2 driftB = vec2(0.8, -1.0) * time * 1.1;
    vec2 coords = world / scale;

    float noise = (texture2D(u_noise, coords + driftA).r + texture2D(u_noise, coords + driftB).r) * 0.5;

    float cloud = smoothstep(0.34, 0.70, noise);
    float wisp = smoothstep(0.60, 0.82, noise);

    float level = clamp(u_level, -1.0, 1.5);
    float activity = clamp(u_activity, 0.0, 1.0);

    float pressurePresence = 1.0 - exp(-5.0 * abs(level));
    float overload = max(level - 1.0, 0.0);
    float fill = clamp(level, 0.0, 1.0);

    float vacuum = smoothstep(0.0, 0.12, max(-level, 0.0));
    float vacuumCloud = smoothstep(0.34, 0.66, 1.0 - noise);

    float positiveGray = clamp(0.48 + 0.18 * cloud + 0.24 * fill + 0.12 * activity + 0.20 * overload, 0.0, 1.0);

    float vacuumGray = mix(0.20, 0.025, vacuumCloud);
    float gray = mix(positiveGray, vacuumGray, vacuum);

    float positiveAlpha = max(pressurePresence * (.20 + 0.30 * cloud + 0.10 * wisp), activity * (0.20 + 0.20 * cloud));

    positiveAlpha += 0.14 * fill + 0.12 * overload;

    float vacuumAlpha = max(pressurePresence * (0.28 + 0.42 * vacuumCloud), activity * (0.12 + 0.14 * vacuumCloud));

    float alpha = mix(positiveAlpha, vacuumAlpha, vacuum);

    gl_FragColor = vec4(
            vec3(gray) * v_color.rgb,
            mask * v_color.a * clamp(alpha, 0.0, 1.0)
    );
}
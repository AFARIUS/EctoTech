#define HIGHP

uniform sampler2D u_texture;   // маска -ring
uniform sampler2D u_data;      // N×2: строка 0 — цвета, строка 1 — границы

uniform vec4 u_region;         // u, v, u2, v2
uniform vec2 u_texels;         // размер маски в текселях
uniform vec4 u_empty;
uniform vec4 u_params;         // стартовый угол (рад), направление, мягкость (тексели), светотень
uniform float u_count;         // число активных секторов
uniform float u_dataWidth;     // ширина data-текстуры = MAX_ITEMS

varying vec2 v_texCoords;
varying vec4 v_color;

const float TAU = 6.28318530718;

float readEnd(int i) {
    vec4 e = texture2D(u_data, vec2((float(i) + 0.5) / u_dataWidth, 0.75));
    return (e.r * 65280.0 + e.g * 255.0) / 65535.0;
}

vec4 readColor(int i) {
    return texture2D(u_data, vec2((float(i) + 0.5) / u_dataWidth, 0.25));
}

void main() {
    vec4 maskTex = texture2D(u_texture, v_texCoords);
    float mask = maskTex.a;
    if(mask < 0.002) discard;

    vec2 uv01 = (v_texCoords - vec2(u_region.x, u_region.w))
    / vec2(u_region.z - u_region.x, u_region.y - u_region.w);

    vec2 local = floor(uv01 * u_texels) + 0.5 - u_texels * 0.5;
    float r = max(length(local), 0.5);

    float frac = fract((atan(local.y, local.x) - u_params.x) * u_params.y / TAU + 1.0);
    float s = u_params.z / (TAU * r);

    vec3 acc = vec3(0.0);
    float accA = 0.0;
    float prevEnd = 0.0;

    for(int i = 0; i < MAX_ITEMS; i++){
        if(float(i) >= u_count) break;

        float start = prevEnd;
        if(start - s > frac) break;

        float end = readEnd(i);
        prevEnd = end;

        float lead = (i == 0) ? 1.0 : smoothstep(start - s, start + s, frac);
        float tail = (end >= 0.9999) ? 1.0 : 1.0 - smoothstep(end - s, end + s, frac);
        float cover = clamp(lead * tail, 0.0, 1.0);

        vec4 c = readColor(i);
        acc += c.rgb * cover;
        accA += cover;
    }

    accA = clamp(accA, 0.0, 1.0);

    vec3 col = acc + u_empty.rgb * u_empty.a * (1.0 - accA);
    float alpha = accA + u_empty.a * (1.0 - accA);
    col = alpha > 0.0001 ? col / alpha : col;

    float lum = dot(maskTex.rgb, vec3(0.299, 0.587, 0.114));
    col *= mix(1.0, lum, u_params.w);

    gl_FragColor = vec4(col * v_color.rgb, alpha * mask * v_color.a);
}
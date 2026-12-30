#version 150

uniform sampler2D DiffuseSampler;
uniform float Saturation;
uniform float Contrast;
uniform float Shadow;
uniform float Warmth;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec3 c = texture(DiffuseSampler, texCoord).rgb;
    float light = dot(c, vec3(0.299, 0.587, 0.114));
    c = mix(vec3(light), c, Saturation);
    c = (c - 0.5) * Contrast + 0.5;
    c *= 1.0 - Shadow * (1.0 - smoothstep(0.0, 0.5, light));
    c += vec3(Warmth, Warmth * 0.3, -Warmth);
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}

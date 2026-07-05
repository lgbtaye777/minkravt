#version 150

uniform sampler2D DiffuseSampler;
uniform float TintStrength;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 color = texture(DiffuseSampler, texCoord);
    vec3 warmTint = vec3(1.0, 0.68, 0.18);
    color.rgb = mix(color.rgb, warmTint, TintStrength);
    fragColor = vec4(color.rgb, color.a);
}

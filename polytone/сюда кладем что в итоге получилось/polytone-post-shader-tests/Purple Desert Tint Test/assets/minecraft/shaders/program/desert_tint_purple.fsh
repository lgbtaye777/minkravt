#version 150

uniform sampler2D DiffuseSampler;
uniform float TintStrength;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 source = texture(DiffuseSampler, texCoord);
    float strength = clamp(TintStrength, 0.0, 0.85);

    vec3 purpleOverlay = vec3(0.72, 0.08, 1.0);
    vec3 multiplied = source.rgb * vec3(1.18, 0.55, 1.45);
    vec3 tinted = mix(source.rgb, mix(multiplied, purpleOverlay, 0.38), strength);

    fragColor = vec4(clamp(tinted, 0.0, 1.0), source.a);
}

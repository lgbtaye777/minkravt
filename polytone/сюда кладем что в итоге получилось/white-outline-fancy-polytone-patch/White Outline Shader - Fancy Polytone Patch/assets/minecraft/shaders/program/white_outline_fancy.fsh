#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D DiffuseDepthSampler;
uniform vec2 OutSize;
uniform float LineWidth;
uniform float EdgeStrength;
uniform float DepthThreshold;

in vec2 texCoord;
out vec4 fragColor;

float linearDepth(float depth) {
    float nearPlane = 0.04;
    float farPlane = 96.0;
    float z = depth * 2.0 - 1.0;
    return (2.0 * nearPlane * farPlane) / (farPlane + nearPlane - z * (farPlane - nearPlane)) / farPlane;
}

float sampleLinearDepth(vec2 uv) {
    return linearDepth(texture(DiffuseDepthSampler, clamp(uv, vec2(0.0), vec2(1.0))).r);
}

void main() {
    vec4 base = texture(DiffuseSampler, texCoord);
    vec2 pixel = vec2(LineWidth) / max(OutSize, vec2(1.0));

    float rawCenter = texture(DiffuseDepthSampler, texCoord).r;
    float center = linearDepth(rawCenter);

    float edge = 0.0;
    edge = max(edge, abs(center - sampleLinearDepth(texCoord + vec2(0.0, pixel.y))));
    edge = max(edge, abs(center - sampleLinearDepth(texCoord - vec2(0.0, pixel.y))));
    edge = max(edge, abs(center - sampleLinearDepth(texCoord + vec2(pixel.x, 0.0))));
    edge = max(edge, abs(center - sampleLinearDepth(texCoord - vec2(pixel.x, 0.0))));
    edge = max(edge, abs(center - sampleLinearDepth(texCoord + pixel)) * 0.7);
    edge = max(edge, abs(center - sampleLinearDepth(texCoord - pixel)) * 0.7);

    float sceneMask = 1.0 - step(0.999999, rawCenter);
    float outline = smoothstep(DepthThreshold, DepthThreshold * 4.0, edge) * sceneMask;

    vec3 outColor = mix(base.rgb, vec3(1.0), clamp(outline * EdgeStrength, 0.0, 1.0));
    fragColor = vec4(outColor, base.a);
}

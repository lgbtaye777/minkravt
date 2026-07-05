#version 150

in vec4 vertexColor;

uniform vec4 ColorModulator;

out vec4 fragColor;

void main() {
    vec4 color = vertexColor;
    if (color.a == 0.0) {
        discard;
    }
    vec3 skyTint = vec3(3.39, 2.25, 5.07);
    color.rgb *= skyTint;

    fragColor = color * ColorModulator;
}

// by DR7 https://modrinth.com/user/DR7
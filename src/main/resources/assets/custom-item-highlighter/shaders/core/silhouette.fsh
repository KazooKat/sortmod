#version 330

// Silhouette fragment shader for Custom Item Highlighter.
//
// Reads only the texture's alpha channel; outputs the vertex color
// (which carries the user-configured highlight color via blitSprite's
// color parameter), modulated by the alpha. RGB from the source
// texture is discarded, so opaque pixels of any color render as the
// uniform highlight color. The result is a true silhouette of the
// item's shape that follows soft anti-aliased edges.

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

uniform sampler2D Sampler0;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    float texAlpha = texture(Sampler0, texCoord0).a;
    if (texAlpha < 0.1) {
        discard;
    }
    fragColor = vec4(vertexColor.rgb * ColorModulator.rgb,
                     vertexColor.a * ColorModulator.a * texAlpha);
}

#version 330

// Silhouette fragment shader for Custom Item Highlighter.
//
// Reads only the texture's alpha channel; outputs the vertex color
// (which carries the user-configured highlight color via blitSprite's
// color parameter), modulated by the alpha. RGB from the source
// texture is discarded, so opaque pixels of any color render as the
// uniform highlight color.
//
// SHARPNESS is set via .withShaderDefine() per pipeline variant:
//   higher SHARPNESS  -> harder, more binary edge (alpha falls off fast)
//   lower SHARPNESS   -> softer, more feathered edge

#ifndef SHARPNESS
#define SHARPNESS 1.0
#endif

uniform sampler2D Sampler0;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    float texAlpha = texture(Sampler0, texCoord0).a;
    float shapedAlpha = pow(clamp(texAlpha, 0.0, 1.0), 1.0 / SHARPNESS);
    if (shapedAlpha < 0.01) {
        discard;
    }
    fragColor = vec4(vertexColor.rgb, vertexColor.a * shapedAlpha);
}

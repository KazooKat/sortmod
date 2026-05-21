package com.lumamc.customitemhighlighter.render;

import com.lumamc.customitemhighlighter.config.CustomItemHighlighterConfig.SharpnessMode;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.Identifier;

/**
 * Three blaze3d pipelines that render a texture as a flat-colored silhouette
 * (alpha-mask of the source). Reuses the vanilla {@code position_tex_color}
 * vertex shader; pairs with our {@code silhouette.fsh} fragment shader that
 * uses the SHARPNESS compile-time define (set per-pipeline via
 * {@code withShaderDefine}) to shape how fast the alpha falls off at edges.
 *
 * <p>{@code Projection} and {@code DynamicTransforms} uniform buffers are
 * declared because the vanilla vertex shader references ProjMat and
 * ModelViewMat from them. The fragment shader doesn't read either.
 */
public final class SilhouettePipeline {

    private SilhouettePipeline() {}

    public static final RenderPipeline SHARP  = build("sharp",  0.30f);
    public static final RenderPipeline MEDIUM = build("medium", 0.60f);
    public static final RenderPipeline SOFT   = build("soft",   1.50f);

    public static RenderPipeline forMode(SharpnessMode mode) {
        return switch (mode) {
            case SHARP  -> SHARP;
            case MEDIUM -> MEDIUM;
            case SOFT   -> SOFT;
        };
    }

    private static RenderPipeline build(String variant, float sharpness) {
        return RenderPipeline.builder()
                .withLocation(Identifier.parse("custom-item-highlighter:pipeline/silhouette_" + variant))
                .withVertexShader("core/position_tex_color")
                .withFragmentShader(Identifier.parse("custom-item-highlighter:core/silhouette"))
                .withShaderDefine("SHARPNESS", sharpness)
                .withSampler("Sampler0")
                .withUniform("Projection", UniformType.UNIFORM_BUFFER)
                .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
                .build();
    }
}

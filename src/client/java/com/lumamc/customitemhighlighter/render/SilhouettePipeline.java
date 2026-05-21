package com.lumamc.customitemhighlighter.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.Identifier;

/**
 * Custom blaze3d pipeline that renders a texture as a flat silhouette in the
 * vertex color. Reuses the vanilla {@code position_tex_color} vertex shader
 * (so {@code blitSprite}'s emitted vertex layout is compatible) and pairs it
 * with our own {@code silhouette.fsh} that reads only the texture alpha.
 *
 * <p>The pipeline is built lazily once and held statically; the first call to
 * {@code gfx.blitSprite(PIPELINE, sprite, ...)} causes MC to compile/upload
 * the shaders.
 */
public final class SilhouettePipeline {

    private SilhouettePipeline() {}

    public static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.parse("custom-item-highlighter:pipeline/silhouette"))
            .withVertexShader("core/position_tex_color")
            .withFragmentShader(Identifier.parse("custom-item-highlighter:core/silhouette"))
            .withSampler("Sampler0")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
            .build();
}

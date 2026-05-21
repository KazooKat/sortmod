package com.lumamc.customitemhighlighter.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.Identifier;

/**
 * Custom blaze3d pipeline that renders a texture as a flat silhouette in the
 * vertex color. Reuses the vanilla {@code position_tex_color} vertex shader
 * (so {@code blitSprite}'s emitted vertex layout is compatible) and pairs it
 * with our own {@code silhouette.fsh} that reads only the texture alpha.
 *
 * <p>The pipeline must declare {@code Projection} and {@code DynamicTransforms}
 * uniform buffers because the vanilla vertex shader references them
 * (ProjMat and ModelViewMat). The fragment shader itself does not use
 * DynamicTransforms — vertexColor already carries the highlight color.
 */
public final class SilhouettePipeline {

    private SilhouettePipeline() {}

    public static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.parse("custom-item-highlighter:pipeline/silhouette"))
            .withVertexShader("core/position_tex_color")
            .withFragmentShader(Identifier.parse("custom-item-highlighter:core/silhouette"))
            .withSampler("Sampler0")
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
            .build();
}

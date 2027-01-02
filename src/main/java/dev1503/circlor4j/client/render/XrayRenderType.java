package dev1503.circlor4j.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import dev1503.circlor4j.client.mixin.RenderTypeAccessor;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;

public final class XrayRenderType {
	public static final RenderType XRAY = create();
	/** Textured block geometry drawn in front of terrain at full lightmap brightness (Layer mode). */
	public static final RenderType LAYER = createLayer();

	private XrayRenderType() {
	}

	private static RenderType createLayer() {
		RenderPipeline.Snippet globals = RenderPipeline.builder()
			.withBindGroupLayout(BindGroupLayouts.GLOBALS)
			.buildSnippet();
		RenderPipeline pipeline = RenderPipeline.builder(globals)
			.withLocation("circlor4j/xray_layer")
			.withVertexShader("core/block")
			.withFragmentShader("core/block")
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withBindGroupLayout(BindGroupLayouts.FOG)
			.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withBindGroupLayout(BindGroupLayouts.SAMPLER2)
			.withShaderDefine("ALPHA_CUTOUT", RenderPipelines.ALPHA_CUTOUT_THRESHOLD_DEFAULT)
			.withVertexBinding(0, DefaultVertexFormat.BLOCK)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withColorTargetState(ColorTargetState.DEFAULT)
			.withCull(false)
			.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
			.build();
		RenderSetup setup = RenderSetup.nonOitBuilder(pipeline)
			.withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
			.useLightmap()
			.createRenderSetup();
		return RenderTypeAccessor.circlor4jCreate("circlor4j_xray_layer", setup);
	}

	private static RenderType create() {
		RenderPipeline.Snippet globals = RenderPipeline.builder()
			.withBindGroupLayout(BindGroupLayouts.GLOBALS)
			.buildSnippet();
		RenderPipeline.Snippet matricesFog = RenderPipeline.builder(globals)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withBindGroupLayout(BindGroupLayouts.FOG)
			.buildSnippet();
		RenderPipeline pipeline = RenderPipeline.builder(matricesFog)
			.withLocation("circlor4j/xray")
			.withVertexShader("core/rendertype_lines")
			.withFragmentShader("core/rendertype_lines")
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withCull(false)
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
			.withPrimitiveTopology(PrimitiveTopology.LINES)
			.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
			.build();
		RenderSetup setup = RenderSetup.nonOitBuilder(pipeline)
			.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
			.createRenderSetup();
		return RenderTypeAccessor.circlor4jCreate("circlor4j_xray", setup);
	}
}

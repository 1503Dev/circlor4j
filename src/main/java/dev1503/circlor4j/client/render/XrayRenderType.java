package dev1503.circlor4j.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import net.minecraft.client.renderer.RenderType;

/** Lines drawn to the main framebuffer without testing or writing depth. */
public final class XrayRenderType extends RenderType {
	private static final Map<Double, RenderType> WIDTHS = new HashMap<>();
	public static final RenderType XRAY = lines(2.0);

	public static RenderType lines(double width) {
		return WIDTHS.computeIfAbsent(width, XrayRenderType::new);
	}

	private XrayRenderType(double width) {
		this(width, List.of(RENDERTYPE_LINES_SHADER, TRANSLUCENT_TRANSPARENCY,
			NO_CULL, COLOR_WRITE, new LineStateShard(OptionalDouble.of(width))));
	}

	private XrayRenderType(double width, List<net.minecraft.client.renderer.RenderStateShard> states) {
		super("circlor4j_overlay_lines_" + width, DefaultVertexFormat.POSITION_COLOR_NORMAL,
			VertexFormat.Mode.LINES, 1536, false, false,
			() -> {
				states.forEach(state -> state.setupRenderState());
				// In 1.21.1 NO_DEPTH_TEST (GL_ALWAYS) is a no-op state shard.
				// Ground rendering can leave depth testing enabled, so disable it explicitly.
				RenderSystem.disableDepthTest();
			},
			() -> {
				states.reversed().forEach(state -> state.clearRenderState());
				RenderSystem.enableDepthTest();
			});
	}
}

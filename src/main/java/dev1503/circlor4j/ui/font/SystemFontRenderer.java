package dev1503.circlor4j.ui.font;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import dev1503.circlor4j.client.mixin.GuiGraphicsExtractorAccessor;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;

/**
 * Renders text with the operating system's default sans-serif font (AWT) instead of the
 * vanilla bitmap font. Each string is rasterised once into a white alpha-mask texture at
 * {@value #SUPERSAMPLE}x resolution and then blitted through the GUI pipeline with a colour
 * tint, so a single cached texture per string serves every colour and scale.
 */
public final class SystemFontRenderer {
	/** Logical line height in GUI units, matching the vertical footprint of the vanilla font. */
	public static final int LINE_HEIGHT = 10;
	private static final int ASCENT = 8;
	private static final int FONT_SIZE = 10;
	private static final int SUPERSAMPLE = 3;
	private static final int MAX_CACHED_GLYPHS = 384;
	private static final int MAX_CACHED_WIDTHS = 4096;
	private static final long RETIRE_NANOS = 5_000_000_000L;
	private static final String TEXTURE_LABEL = "circlor4j-system-font";

	private static final java.awt.Font LOGICAL_FONT = new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, FONT_SIZE);
	private static final java.awt.Font RASTER_FONT = LOGICAL_FONT.deriveFont((float) (FONT_SIZE * SUPERSAMPLE));
	private static final FontMetrics METRICS;
	private static final Map<String, Integer> WIDTH_CACHE = new HashMap<>();
	private static final LinkedHashMap<String, Glyph> GLYPHS = new LinkedHashMap<>(64, 0.75F, true);
	private static final List<Glyph> RETIRED = new ArrayList<>();
	private static GpuSampler sampler;

	static {
		BufferedImage scratch = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = scratch.createGraphics();
		graphics.setFont(LOGICAL_FONT);
		METRICS = graphics.getFontMetrics();
		graphics.dispose();
	}

	private SystemFontRenderer() {
	}

	private static final class Glyph {
		final GpuTexture texture;
		final GpuTextureView view;
		final int width;
		long retiredAt;

		Glyph(GpuTexture texture, GpuTextureView view, int width) {
			this.texture = texture;
			this.view = view;
			this.width = width;
		}
	}

	/** Logical text width in GUI units. */
	public static int width(String text) {
		if (text == null || text.isEmpty()) {
			return 0;
		}
		Integer cached = WIDTH_CACHE.get(text);
		if (cached != null) {
			return cached;
		}
		int width = METRICS.stringWidth(text);
		if (WIDTH_CACHE.size() >= MAX_CACHED_WIDTHS) {
			WIDTH_CACHE.clear();
		}
		WIDTH_CACHE.put(text, width);
		return width;
	}

	/** Truncates the text to the longest prefix whose width does not exceed maxWidth. */
	public static String plainSubstrByWidth(String text, int maxWidth) {
		if (text == null || text.isEmpty() || maxWidth <= 0) {
			return "";
		}
		if (width(text) <= maxWidth) {
			return text;
		}
		int end = 0;
		int accumulated = 0;
		while (end < text.length()) {
			int codePoint = text.codePointAt(end);
			int pieceWidth = width(new String(Character.toChars(codePoint)));
			if (accumulated + pieceWidth > maxWidth) {
				break;
			}
			accumulated += pieceWidth;
			end += Character.charCount(codePoint);
		}
		return text.substring(0, end);
	}

	/** Draws text with the system font at (x, y) in the current pose. */
	public static void draw(GuiGraphicsExtractor graphics, String text, int x, int y, int color, boolean shadow) {
		if (text == null || text.isEmpty()) {
			return;
		}
		if (((color >>> 24) & 0xFF) == 0) {
			return;
		}
		purgeRetired();
		Glyph glyph = glyphFor(text);
		if (shadow) {
			blit(graphics, glyph, x + 1, y + 1, shadowColor(color));
		}
		blit(graphics, glyph, x, y, color);
	}

	private static int shadowColor(int color) {
		int alpha = color & 0xFF000000;
		int red = ((color >> 16) & 0xFF) / 4;
		int green = ((color >> 8) & 0xFF) / 4;
		int blue = (color & 0xFF) / 4;
		return alpha | (red << 16) | (green << 8) | blue;
	}

	private static void blit(GuiGraphicsExtractor graphics, Glyph glyph, int x, int y, int color) {
		if (sampler == null) {
			sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
		}
		((GuiGraphicsExtractorAccessor) graphics).circlor4jInnerBlit(
			GuiPipeline.TEXTURED,
			glyph.view,
			sampler,
			x,
			y,
			x + glyph.width,
			y + LINE_HEIGHT,
			0.0F,
			1.0F,
			0.0F,
			1.0F,
			color
		);
	}

	private static Glyph glyphFor(String text) {
		Glyph glyph = GLYPHS.get(text);
		if (glyph != null) {
			return glyph;
		}
		glyph = rasterise(text);
		GLYPHS.put(text, glyph);
		if (GLYPHS.size() > MAX_CACHED_GLYPHS) {
			Iterator<Map.Entry<String, Glyph>> iterator = GLYPHS.entrySet().iterator();
			while (GLYPHS.size() > MAX_CACHED_GLYPHS && iterator.hasNext()) {
				Glyph eldest = iterator.next().getValue();
				eldest.retiredAt = System.nanoTime();
				RETIRED.add(eldest);
				iterator.remove();
			}
		}
		return glyph;
	}

	private static Glyph rasterise(String text) {
		int width = Math.max(1, width(text));
		int textureWidth = width * SUPERSAMPLE;
		int textureHeight = LINE_HEIGHT * SUPERSAMPLE;

		BufferedImage image = new BufferedImage(textureWidth, textureHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		graphics.setFont(RASTER_FONT);
		graphics.setColor(Color.WHITE);
		graphics.drawString(text, 0, ASCENT * SUPERSAMPLE);
		graphics.dispose();

		int[] pixels = image.getRGB(0, 0, textureWidth, textureHeight, null, 0, textureWidth);
		NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, textureWidth, textureHeight, false);
		try {
			for (int py = 0; py < textureHeight; py++) {
				for (int px = 0; px < textureWidth; px++) {
					int alpha = (pixels[py * textureWidth + px] >>> 24) & 0xFF;
					nativeImage.setPixel(px, py, (alpha << 24) | 0xFFFFFF);
				}
			}

			GpuDevice device = RenderSystem.getDevice();
			GpuTexture texture = device.createTexture(
				TEXTURE_LABEL,
				GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_COPY_DST,
				GpuFormat.RGBA8_UNORM,
				textureWidth,
				textureHeight,
				1,
				1
			);
			CommandEncoder encoder = device.createCommandEncoder();
			nativeImage.writeToGpuTexture(encoder, texture);
			encoder.submit();
			return new Glyph(texture, device.createTextureView(texture), width);
		} finally {
			nativeImage.close();
		}
	}

	private static void purgeRetired() {
		if (RETIRED.isEmpty()) {
			return;
		}
		long now = System.nanoTime();
		Iterator<Glyph> iterator = RETIRED.iterator();
		while (iterator.hasNext()) {
			Glyph glyph = iterator.next();
			if (now - glyph.retiredAt >= RETIRE_NANOS) {
				glyph.view.close();
				glyph.texture.close();
				iterator.remove();
			}
		}
	}
}

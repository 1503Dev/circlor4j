package dev1503.circlor4j.client.render;

import dev1503.circlor4j.client.mixin.EntityPortraitAccessor;
import dev1503.circlor4j.client.module.modules.TargetHudModule;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class TargetHudRenderer {
	private static final int WIDTH = 158;
	private static final int HEIGHT = 44;
	private static final int BAR_WIDTH = WIDTH - 51;

	// GUI portraits are composited later, so keep the tint with the exact extracted frame.
	private static final Map<EntityRenderState, Integer> PORTRAIT_TINTS = Collections.synchronizedMap(new WeakHashMap<>());
	private static long lastFrame;
	private static float followX;
	private static float followY;

	private TargetHudRenderer() {
	}

	public static void render(GuiGraphicsExtractor graphics) {
		Minecraft mc = Minecraft.getInstance();
		if (!TargetHudModule.isActive() || mc.player == null || mc.gui.hud.isHidden()) {
			lastFrame = 0;
			return;
		}
		LivingEntity target = TargetHudModule.target();
		if (target == null) {
			lastFrame = 0;
			return;
		}
		Camera camera = mc.gameRenderer.mainCamera();
		float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(!mc.level.tickRateManager().isEntityFrozen(target));
		Vec3 center = target.getPosition(partialTick).add(0, target.getBbHeight() * 0.5, 0);
		Vector4f clip = new Vector4f(center.subtract(camera.position()).toVector3f(), 1F);
		clip.mul(camera.getViewRotationProjectionMatrix(new Matrix4f()));
		if (!clip.isFinite() || clip.w <= 0.0001F || Math.abs(clip.x) > clip.w || Math.abs(clip.y) > clip.w) {
			lastFrame = 0;
			return;
		}

		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		float screenX = (1F + clip.x / clip.w) * width * 0.5F;
		float screenY = (1F - clip.y / clip.w) * height * 0.5F;
		boolean smooth = TargetHudModule.smooth();
		int marginX = smooth ? (width + 7) / 8 : 0;
		int marginY = smooth ? (height + 7) / 8 : 0;
		float scale = Math.min(TargetHudModule.scale(), Math.min((width - 2 * marginX) / (float) WIDTH,
			(height - 2 * marginY) / (float) HEIGHT));
		int cardWidth = (int) Math.ceil(WIDTH * scale);
		int cardHeight = (int) Math.ceil(HEIGHT * scale);
		int maxX = Math.max(marginX, width - marginX - cardWidth);
		int maxY = Math.max(marginY, height - marginY - cardHeight);
		float gap = 12 * scale;
		// Keep one continuous anchor in smooth mode: flipping sides would jump a full card width.
		float desiredX = screenX + gap;
		if (!smooth && desiredX > maxX && screenX > width * 0.5F) {
			desiredX = screenX - gap - cardWidth;
		}
		desiredX = Math.clamp(desiredX, marginX, maxX);
		float desiredY = Math.clamp(screenY - cardHeight * 0.5F, marginY, maxY);
		if (smooth) {
			follow(desiredX, desiredY, width, height);
		} else {
			lastFrame = 0;
		}
		int x = Math.clamp(Math.round(smooth ? followX : desiredX), marginX, maxX);
		int y = Math.clamp(Math.round(smooth ? followY : desiredY), marginY, maxY);
		float alpha = TargetHudModule.alpha();

		graphics.pose().pushMatrix();
		try {
			graphics.pose().translate(x, y);
			graphics.pose().scale(scale, scale);
			drawCard(graphics, mc, target, alpha);
		} finally {
			graphics.pose().popMatrix();
		}

		// Entity portraits use absolute GUI bounds and ignore the 2D pose stack.
		int inset = Math.round(6 * scale);
		int end = Math.round(38 * scale);
		float size = 28F * scale / Math.max(0.25F, Math.max(target.getBbHeight(), target.getBbWidth()));
		EntityRenderState portrait = EntityPortraitAccessor.circlor4jPortrait(target);
		if (alpha < 1F) {
			// The portrait texture uses premultiplied alpha, including its RGB channels.
			PORTRAIT_TINTS.put(portrait, ARGB.colorFromFloat(alpha, alpha, alpha, alpha));
		}
		EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics, x + inset, y + inset, x + end, y + end, size, 0F, 0.025F, portrait);
	}

	public static int portraitTint(EntityRenderState portrait, int original) {
		return PORTRAIT_TINTS.getOrDefault(portrait, original);
	}

	private static void follow(float x, float y, int width, int height) {
		long now = System.nanoTime();
		if (lastFrame == 0) {
			followX = x;
			followY = y;
		} else {
			// Exponential easing closes 95% of a small gap in 250 ms. Cap the vector, not each axis.
			double dt = Math.min((now - lastFrame) * 1E-9, 1.0 / 30);
			float dx = x - followX;
			float dy = y - followY;
			double distance = Math.hypot(dx / width, dy / height);
			double step = Math.min(1.0 - Math.exp(-12 * dt), Math.min(dt, 0.02) / Math.max(distance, 1E-6));
			followX += dx * step;
			followY += dy * step;
		}
		lastFrame = now;
	}

	private static void drawCard(GuiGraphicsExtractor graphics, Minecraft mc, LivingEntity target, float alpha) {
		int left = 44;
		float health = target.getHealth();
		float max = target.getMaxHealth();
		float ratio = Math.clamp(health / Math.max(1, max), 0F, 1F);
		int accent = ratio > 0.5F ? 0xFF54E6AE : ratio > 0.25F ? 0xFFFFBE55 : 0xFFFF606C;
		accent = ARGB.multiplyAlpha(accent, alpha);
		graphics.fill(0, 0, WIDTH, HEIGHT, ARGB.multiplyAlpha(0xDB101520, alpha));
		graphics.fill(0, 0, 2, HEIGHT, accent);
		graphics.fill(6, 6, 38, 38, ARGB.multiplyAlpha(0xFF262F40, alpha));

		Font font = mc.font;
		String distance = Math.round(mc.player.distanceTo(target) * 10) / 10F + "m";
		int distanceX = left + BAR_WIDTH - font.width(distance);
		String name = font.plainSubstrByWidth(target.getName().getString(), distanceX - left - 5);
		graphics.text(font, name, left, 7, ARGB.multiplyAlpha(0xFFFFFFFF, alpha), false);
		graphics.text(font, distance, distanceX, 7, ARGB.multiplyAlpha(0xFFB6C3D9, alpha), false);
		String hp = (int) Math.ceil(health) + " / " + (int) Math.ceil(max) + " HP";
		graphics.text(font, hp, left, 20, accent, false);
		int absorption = (int) Math.ceil(target.getAbsorptionAmount());
		if (absorption > 0) {
			String bonus = "+" + absorption;
			graphics.text(font, bonus, left + BAR_WIDTH - font.width(bonus), 20, ARGB.multiplyAlpha(0xFFFFD45E, alpha), false);
		}
		graphics.fill(left, 33, left + BAR_WIDTH, 38, ARGB.multiplyAlpha(0xFF364156, alpha));
		graphics.fill(left, 33, left + Math.round(BAR_WIDTH * ratio), 38, accent);
	}
}

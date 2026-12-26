package dev1503.circlor4j.client.mixin;

import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityPortraitWidget.class)
public interface EntityPortraitAccessor {
	@Invoker("extractRenderState")
	static EntityRenderState circlor4jPortrait(Entity entity) {
		throw new AssertionError("Mixin stub");
	}
}

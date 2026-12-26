package dev1503.circlor4j.client.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev1503.circlor4j.client.module.modules.FreecamModule;
import dev1503.circlor4j.client.module.modules.InventoryMoveModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends Input {

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void circlor4jFreecamInput(boolean slowDown, float scale, CallbackInfo ci) {
		if (FreecamModule.isActive()) {
			this.up = this.down = this.left = this.right = this.jumping = this.shiftKeyDown = false;
			this.leftImpulse = this.forwardImpulse = 0;
			ci.cancel();
		}
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void circlor4jInventoryMove(boolean slowDown, float scale, CallbackInfo ci) {
		if (!InventoryMoveModule.isActive()) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !(mc.screen instanceof AbstractContainerScreen)) {
			return;
		}
		InputConstants.Key up = ((KeyMappingAccessor) (Object) mc.options.keyUp).circlor4jKey();
		InputConstants.Key down = ((KeyMappingAccessor) (Object) mc.options.keyDown).circlor4jKey();
		InputConstants.Key left = ((KeyMappingAccessor) (Object) mc.options.keyLeft).circlor4jKey();
		InputConstants.Key right = ((KeyMappingAccessor) (Object) mc.options.keyRight).circlor4jKey();
		InputConstants.Key jump = ((KeyMappingAccessor) (Object) mc.options.keyJump).circlor4jKey();
		InputConstants.Key shift = ((KeyMappingAccessor) (Object) mc.options.keyShift).circlor4jKey();
		this.up = isKeyDown(up);
		this.down = isKeyDown(down);
		this.left = isKeyDown(left);
		this.right = isKeyDown(right);
		this.jumping = isKeyDown(jump);
		this.shiftKeyDown = isKeyDown(shift);
		this.forwardImpulse = impulse(this.up, this.down);
		this.leftImpulse = impulse(this.left, this.right);
		if (slowDown) {
			this.forwardImpulse *= scale;
			this.leftImpulse *= scale;
		}
	}

	private static boolean isKeyDown(InputConstants.Key key) {
		return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key.getValue());
	}

	private static float impulse(boolean positive, boolean negative) {
		if (positive == negative) {
			return 0.0F;
		}
		return positive ? 1.0F : -1.0F;
	}
}

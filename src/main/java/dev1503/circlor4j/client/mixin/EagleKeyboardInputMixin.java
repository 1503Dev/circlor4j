package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.EagleModule;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class EagleKeyboardInputMixin {

	@Inject(method = "tick", at = @At("TAIL"))
	private void onTick(CallbackInfo ci) {
		if (!EagleModule.isActive()) {
			return;
		}
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		if (mc.player == null) {
			return;
		}

		Input keyPresses = clientInput();
		boolean forward = keyPresses.up;
		boolean backward = keyPresses.down;
		boolean left = keyPresses.left;
		boolean right = keyPresses.right;

		boolean originalSneak = mc.options.keyShift.isDown();
		boolean conditionsMet = EagleModule.conditionsMet(mc.player, originalSneak, forward, backward, left, right);
		boolean isActive = EagleModule.shouldActivateEagle(mc.player, conditionsMet, forward, backward, left, right);

		EagleModule.updateSneakCapture(originalSneak, isActive);
		boolean controlsSneak = EagleModule.shouldOverrideSneak(conditionsMet, isActive);

		boolean newSneak = controlsSneak ? isActive : (originalSneak || isActive);

		keyPresses.shiftKeyDown = newSneak;

		EagleModule.updateSneakState(newSneak);
	}

	private Input clientInput() {
		return (Input)(Object) this;
	}
}

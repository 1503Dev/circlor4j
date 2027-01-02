package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.BoatFlyModule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class BoatFlyInputMixin {

	@Shadow
	private Input lastSentInput;

	/**
	 * While BoatFly controls a boat, Shift is the descend key. The server treats a held sneak
	 * key as a dismount request, so strip the shift flag from the outgoing input packet to keep
	 * the player in the boat while descending. Holding Ctrl together with Shift lets the shift
	 * flag through so the server dismounts the player.
	 */
	@Redirect(
		method = "sendChanges",
		at = @At(
			value = "NEW",
			target = "(Lnet/minecraft/world/entity/player/Input;)Lnet/minecraft/network/protocol/game/ServerboundPlayerInputPacket;"
		)
	)
	private ServerboundPlayerInputPacket circlor4jBoatFlyInput(Input input) {
		LocalPlayer self = (LocalPlayer) (Object) this;
		if (input.shift() && BoatFlyModule.isFlying(self) && !BoatFlyModule.isCtrlDown()) {
			input = new Input(input.forward(), input.backward(), input.left(), input.right(), input.jump(), false, input.sprint());
		}
		return new ServerboundPlayerInputPacket(input);
	}

	/**
	 * If Shift was already held for descending before Ctrl was pressed, the key-press snapshot
	 * is unchanged and {@code sendChanges} would skip sending the input packet. Reset the
	 * last-sent snapshot so the packet carrying the shift flag is sent on this tick.
	 */
	@Inject(method = "sendChanges", at = @At("HEAD"))
	private void circlor4jBoatFlyForceDismount(CallbackInfo ci) {
		LocalPlayer self = (LocalPlayer) (Object) this;
		if (!BoatFlyModule.isFlying(self) || !BoatFlyModule.isCtrlDown()) {
			return;
		}
		Input current = self.input.keyPresses;
		if (current.shift() && current.equals(this.lastSentInput)) {
			this.lastSentInput = new Input(current.forward(), current.backward(), current.left(), current.right(), current.jump(), false, current.sprint());
		}
	}
}

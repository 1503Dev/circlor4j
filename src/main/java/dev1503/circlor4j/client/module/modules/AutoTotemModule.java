package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

public class AutoTotemModule extends Module {

	public AutoTotemModule(StatusManager status) {
		super(status, "auto_totem", "AutoTotem", "Automatically ensures a totem is in the offhand", ModuleCategory.MISC);
	}

	public static boolean isActive() {
		return StatusManager.getInstance().getBoolean("auto_totem/enabled", false);
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.gameMode == null || mc.screen != null) {
			return;
		}

		if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
			return;
		}

		int slot = findTotem(mc.player);
		if (slot == -1) {
			return;
		}

		moveTotemToOffhand(mc, slot);
	}

	private int findTotem(net.minecraft.world.entity.player.Player player) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (player.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) {
				return i;
			}
		}
		return -1;
	}

	private void moveTotemToOffhand(Minecraft mc, int invSlot) {
		int slot = invSlot < 9 ? invSlot + 36 : invSlot;
		if (slot < 9 || slot > 44 || mc.player.containerMenu != mc.player.inventoryMenu) {
			return;
		}
		mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot, 40, ClickType.SWAP, mc.player);
	}
}

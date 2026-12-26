package dev1503.circlor4j.client.compat;

import net.fabricmc.loader.api.FabricLoader;

public final class RenderCompatibility {
	private RenderCompatibility() {}

	public static boolean usesAlternativeTerrain() {
		FabricLoader loader = FabricLoader.getInstance();
		return loader.isModLoaded("sodium") || loader.isModLoaded("iris");
	}
}

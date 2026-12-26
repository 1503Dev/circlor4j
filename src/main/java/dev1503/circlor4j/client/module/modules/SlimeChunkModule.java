package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.WorldgenRandom;

public class SlimeChunkModule extends Module {
	public static final String ID = "slime_chunk";
	private static final Long2ByteOpenHashMap CHUNKS = new Long2ByteOpenHashMap();
	private static long seed;
	private static boolean rendering;

	public SlimeChunkModule(StatusManager status) {
		super(status, ID, "SlimeChunk", "Tints blocks in slime chunks green", ModuleCategory.RENDER);
	}

	// Called once before collecting terrain draws, not once per block or section.
	public static boolean beginTerrain() {
		rendering = false;
		if (!StatusManager.getInstance().getBoolean(ID + "/enabled") || HideAllRendersModule.isActive()) {
			return false;
		}
		Minecraft mc = Minecraft.getInstance();
		var server = mc.getSingleplayerServer();
		if (server == null || mc.level == null || mc.level.dimension() != Level.OVERWORLD) {
			return false;
		}
		long currentSeed = server.overworld().getSeed();
		if (seed != currentSeed || CHUNKS.size() > 16384) {
			CHUNKS.clear();
			seed = currentSeed;
		}
		rendering = true;
		return true;
	}

	public static boolean highlighted(int blockX, int blockZ) {
		if (!rendering) {
			return false;
		}
		int x = blockX >> 4;
		int z = blockZ >> 4;
		long key = ChunkPos.asLong(x, z);
		byte cached = CHUNKS.get(key);
		if (cached == 0) {
			boolean slime = WorldgenRandom.seedSlimeChunk(x, z, seed, 987234911L).nextInt(10) == 0;
			cached = (byte) (slime ? 1 : -1);
			CHUNKS.put(key, cached);
		}
		return cached > 0;
	}
}

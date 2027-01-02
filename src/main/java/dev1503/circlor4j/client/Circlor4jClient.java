package dev1503.circlor4j.client;

import dev1503.circlor4j.ModStatic;
import dev1503.circlor4j.client.keybind.KeyBindManager;
import dev1503.circlor4j.client.update.UpdateChecker;
import dev1503.circlor4j.client.module.ModuleManager;
import dev1503.circlor4j.client.module.modules.AutoClickerModule;
import dev1503.circlor4j.client.module.modules.AimBotModule;
import dev1503.circlor4j.client.module.modules.AntiDebuffModule;
import dev1503.circlor4j.client.module.modules.AntiKnockbackModule;
import dev1503.circlor4j.client.module.modules.AntiBotModule;
import dev1503.circlor4j.client.module.modules.ArraylistModule;
import dev1503.circlor4j.client.module.modules.AutoTotemModule;
import dev1503.circlor4j.client.module.modules.AutoSprintModule;
import dev1503.circlor4j.client.module.modules.BoatFlyModule;
import dev1503.circlor4j.client.module.modules.AirJumpModule;
import dev1503.circlor4j.client.module.modules.AutoFloatModule;
import dev1503.circlor4j.client.module.modules.AutoJumpModule;
import dev1503.circlor4j.client.module.modules.ClickGuiModule;
import dev1503.circlor4j.client.module.modules.ClickTPModule;
import dev1503.circlor4j.client.module.modules.CriticalsModule;
import dev1503.circlor4j.client.module.modules.CrystalAuraModule;
import dev1503.circlor4j.client.module.modules.DeathCoordsModule;
import dev1503.circlor4j.client.module.modules.DerpModule;
import dev1503.circlor4j.client.module.modules.EagleModule;
import dev1503.circlor4j.client.module.modules.ElytraFlyModule;
import dev1503.circlor4j.client.module.modules.EspModule;
import dev1503.circlor4j.client.module.modules.FastStopModule;
import dev1503.circlor4j.client.module.modules.FlyModule;
import dev1503.circlor4j.client.module.modules.FullBrightModule;
import dev1503.circlor4j.client.module.modules.LowFireModule;
import dev1503.circlor4j.client.module.modules.NoHurtCamModule;
import dev1503.circlor4j.client.module.modules.FreecamModule;
import dev1503.circlor4j.client.module.modules.FreelookModule;
import dev1503.circlor4j.client.module.modules.HitColorModule;
import dev1503.circlor4j.client.module.modules.HitboxModule;
import dev1503.circlor4j.client.module.modules.AntiPacketKickModule;
import dev1503.circlor4j.client.module.modules.HighJumpModule;
import dev1503.circlor4j.client.module.modules.HideAllRendersModule;
import dev1503.circlor4j.client.module.modules.InventoryMoveModule;
import dev1503.circlor4j.client.module.modules.ItemTagModule;
import dev1503.circlor4j.client.module.modules.JetpackModule;
import dev1503.circlor4j.client.module.modules.NameTagModule;
import dev1503.circlor4j.client.module.modules.KillAuraModule;
import dev1503.circlor4j.client.module.modules.NoCameraClipModule;
import dev1503.circlor4j.client.module.modules.NoClipModule;
import dev1503.circlor4j.client.module.modules.NoFogModule;
import dev1503.circlor4j.client.module.modules.NoParticlesModule;
import dev1503.circlor4j.client.module.modules.NoFallModule;
import dev1503.circlor4j.client.module.modules.NoSlowDownModule;
import dev1503.circlor4j.client.module.modules.NoWebModule;
import dev1503.circlor4j.client.module.modules.PositionModule;
import dev1503.circlor4j.client.module.modules.NukerModule;
import dev1503.circlor4j.client.module.modules.NoJumpDelayModule;
import dev1503.circlor4j.client.module.modules.ReachModule;
import dev1503.circlor4j.client.module.modules.SafeWalkModule;
import dev1503.circlor4j.client.module.modules.ScaffoldModule;
import dev1503.circlor4j.client.module.modules.SlimeChunkModule;
import dev1503.circlor4j.client.module.modules.SpeedModule;
import dev1503.circlor4j.client.module.modules.SurfaceWalkerModule;
import dev1503.circlor4j.client.module.modules.TimerModule;
import dev1503.circlor4j.client.module.modules.TargetHudModule;
import dev1503.circlor4j.client.module.modules.TrajectoriesModule;
import dev1503.circlor4j.client.module.modules.TracerModule;
import dev1503.circlor4j.client.module.modules.TrueSightModule;
import dev1503.circlor4j.client.module.modules.XrayModule;
import dev1503.circlor4j.client.module.modules.ZoomModule;
import dev1503.circlor4j.ui.StatusManager;
import dev1503.circlor4j.ui.hud.HudManager;

/**
 * Client-side business initialisation, called by the Fabric entry point.
 * Everything after this point is driven by Mixins (see the `mixin` package).
 */
public final class Circlor4jClient {
	private Circlor4jClient() {
	}

	public static void init() {
		StatusManager status = StatusManager.getInstance();
		status.setListener((path, value) -> {
			ModuleManager.applyStatus(path, value);
			HudManager.applyStatus(path, value);
		});

		ModuleManager.register(new ArraylistModule(status));
		ModuleManager.register(new PositionModule(status));
		ModuleManager.register(new AirJumpModule(status));
		ModuleManager.register(new AutoFloatModule(status));
		ModuleManager.register(new AutoJumpModule(status));
		ModuleManager.register(new AntiDebuffModule(status));
		ModuleManager.register(new AimBotModule(status));
		ModuleManager.register(new AntiKnockbackModule(status));
		ModuleManager.register(new AntiBotModule(status));
		ModuleManager.register(new AntiPacketKickModule(status));
		ModuleManager.register(new AutoClickerModule(status));
		ModuleManager.register(new AutoTotemModule(status));
		ModuleManager.register(new AutoSprintModule(status));
		ModuleManager.register(new BoatFlyModule(status));
		ModuleManager.register(new ClickGuiModule(status));
		ModuleManager.register(new ClickTPModule(status));
		ModuleManager.register(new HideAllRendersModule(status));
		ModuleManager.register(new CriticalsModule(status));
		ModuleManager.register(new CrystalAuraModule(status));
		ModuleManager.register(new DeathCoordsModule(status));
		ModuleManager.register(new DerpModule(status));
		ModuleManager.register(new EagleModule(status));
		ModuleManager.register(new ElytraFlyModule(status));
		ModuleManager.register(new EspModule(status));
		ModuleManager.register(new FastStopModule(status));
		ModuleManager.register(new FlyModule(status));
		ModuleManager.register(new FreecamModule(status));
		ModuleManager.register(new FreelookModule(status));
		ModuleManager.register(new FullBrightModule(status));
		ModuleManager.register(new HitColorModule(status));
		ModuleManager.register(new HitboxModule(status));
		ModuleManager.register(new HighJumpModule(status));
		ModuleManager.register(new InventoryMoveModule(status));
		ModuleManager.register(new ItemTagModule(status));
		ModuleManager.register(new JetpackModule(status));
		ModuleManager.register(new NameTagModule(status));
		ModuleManager.register(new KillAuraModule(status));
		ModuleManager.register(new LowFireModule(status));
		ModuleManager.register(new NoHurtCamModule(status));
		ModuleManager.register(new NoCameraClipModule(status));
		ModuleManager.register(new NoClipModule(status));
		ModuleManager.register(new NoFogModule(status));
		ModuleManager.register(new NoParticlesModule(status));
		ModuleManager.register(new NoFallModule(status));
		ModuleManager.register(new NoSlowDownModule(status));
		ModuleManager.register(new NoWebModule(status));
		ModuleManager.register(new NukerModule(status));
		ModuleManager.register(new NoJumpDelayModule(status));
		ModuleManager.register(new ReachModule(status));
		ModuleManager.register(new ScaffoldModule(status));
		ModuleManager.register(new SafeWalkModule(status));
		ModuleManager.register(new SlimeChunkModule(status));
		ModuleManager.register(new SpeedModule(status));
		ModuleManager.register(new SurfaceWalkerModule(status));
		ModuleManager.register(new TargetHudModule(status));
		ModuleManager.register(new TimerModule(status));
		ModuleManager.register(new TrajectoriesModule(status));
		ModuleManager.register(new TracerModule(status));
		ModuleManager.register(new TrueSightModule(status));
		ModuleManager.register(new XrayModule(status));
		ModuleManager.register(new ZoomModule(status));

		HudManager.init(status);

		KeyBindManager.init();

		UpdateChecker.checkForUpdates(ModStatic.VERSION);
	}
}

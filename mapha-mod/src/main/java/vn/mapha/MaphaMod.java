package vn.mapha;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vn.mapha.entity.MaphaEntities;
import vn.mapha.fx.Tasks;
import vn.mapha.item.MaphaItems;
import vn.mapha.magic.MagicData;
import vn.mapha.magic.MagicManager;
import vn.mapha.net.CastPayload;
import vn.mapha.net.CyclePayload;
import vn.mapha.net.SyncPayload;
import vn.mapha.skill.SkillCaster;
import vn.mapha.skill.Skills;
import vn.mapha.skill.ThunderSkills;
import vn.mapha.skill.Zones;

/** Điểm vào chính của mod "Ma Pháp Nguyên Tố". */
public class MaphaMod implements ModInitializer {
	public static final String MOD_ID = "mapha";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		Skills.bootstrap();
		MaphaEntities.register();
		MaphaItems.register();

		PayloadTypeRegistry.playC2S().register(CastPayload.ID, CastPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(CyclePayload.ID, CyclePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(SyncPayload.ID, SyncPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(CastPayload.ID, (payload, context) -> SkillCaster.castPlayer(context.player(), payload.slot()));
		ServerPlayNetworking.registerGlobalReceiver(CyclePayload.ID, (payload, context) -> {
			MagicData d = MagicManager.get(context.player());
			if (d.hasMagic) {
				var before = d.activeElement();
				d.cycle();
				MagicManager.applyPassives(context.player(), d);
				var after = d.activeElement();
				if (after != null && after != before) MagicManager.elementFx(context.player(), after);
			}
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity p = handler.player;
			MagicManager.rollIfNeeded(p);
			MagicManager.applyPassives(p, MagicManager.get(p));
			sync(p);
		});

		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> MagicManager.onRespawn(newPlayer));

		ServerTickEvents.END_SERVER_TICK.register(MaphaMod::serverTick);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			Tasks.clearAll();
			Zones.clear();
			ThunderSkills.clearAll();
		});

		DamageHandlers.register();
		MaphaCommands.register();
		LOGGER.info("Ma Pháp Nguyên Tố đã sẵn sàng!");
	}

	private static void serverTick(MinecraftServer server) {
		Tasks.tick();
		Zones.tick(server);
		for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
			MagicManager.tick(p);
			if (p.age % 3 == 0) sync(p);
		}
	}

	public static void sync(ServerPlayerEntity p) {
		MagicData d = MagicManager.get(p);
		long now = p.getServer().getTicks();
		int[] cd = new int[6];
		for (int i = 0; i < 6; i++) cd[i] = (int) Math.max(0, d.cooldownUntil[i] - now);
		int bubble = d.bubbleCharges > 0 && d.bubbleUntil > now ? d.bubbleCharges : 0;
		int level = MagicManager.level(p);
		ServerPlayNetworking.send(p, new SyncPayload(d.hasMagic, d.rarity.ordinal(), d.mask, d.active, level,
			(float) d.mana, (float) MagicManager.maxMana(d, level), d.orbs, bubble, cd));
		d.dirty = false;
	}
}

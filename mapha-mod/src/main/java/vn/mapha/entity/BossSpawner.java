package vn.mapha.entity;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.PersistentState;
import vn.mapha.MaphaMod;

/** Điều kiện triệu hồi boss: 10 Succubus bị giết -> Succubus King; rừng cháy nghiêm trọng -> Trăn Lửa. */
public final class BossSpawner {
	public static final int SUCCUBUS_NEEDED = 10;
	private static final int FIRE_NEEDED = 25;
	private static long lastPython = -100000;

	private BossSpawner() {}

	/** Bộ đếm lưu cùng thế giới. */
	public static class Counter extends PersistentState {
		public static final Type<Counter> TYPE = new Type<>(Counter::new, Counter::fromNbt, null);
		public int succubusKills;

		public static Counter fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
			Counter c = new Counter();
			c.succubusKills = nbt.getInt("succubusKills");
			return c;
		}

		@Override
		public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
			nbt.putInt("succubusKills", succubusKills);
			return nbt;
		}
	}

	private static Counter counter(MinecraftServer server) {
		Counter c = server.getOverworld().getPersistentStateManager().getOrCreate(Counter.TYPE, "mapha_bosses");
		c.markDirty();
		return c;
	}

	public static void onSuccubusKilled(ServerWorld w, SuccubusEntity s) {
		Counter c = counter(w.getServer());
		c.succubusKills++;
		for (ServerPlayerEntity p : w.getPlayers(pl -> pl.squaredDistanceTo(s) < 64 * 64))
			p.sendMessage(Text.literal("♥ Succubus đã bị hạ: " + c.succubusKills + "/" + SUCCUBUS_NEEDED).formatted(Formatting.LIGHT_PURPLE), true);
		if (c.succubusKills >= SUCCUBUS_NEEDED) {
			c.succubusKills = 0;
			SuccubusKingEntity king = MaphaEntities.SUCCUBUS_KING.create(w);
			if (king == null) return;
			king.refreshPositionAndAngles(s.getX(), s.getY(), s.getZ(), s.getYaw(), 0);
			w.spawnEntity(king);
			w.spawnParticles(net.minecraft.particle.ParticleTypes.HEART, s.getX(), s.getY() + 1, s.getZ(), 80, 1, 1.5, 1, 0.2);
			for (ServerPlayerEntity p : w.getPlayers(pl -> pl.squaredDistanceTo(s) < 128 * 128))
				p.sendMessage(Text.literal("♛ Succubus King đã xuất hiện!").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
			MaphaMod.LOGGER.info("Succubus King được triệu hồi tại {}", s.getBlockPos());
		}
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTicks() % 100 != 0) return;
			for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) checkForestFire(p);
		});
	}

	private static void checkForestFire(ServerPlayerEntity p) {
		if (!(p.getWorld() instanceof ServerWorld w)) return;
		long now = w.getServer().getTicks();
		if (now - lastPython < 20 * 60 * 10) return; // mỗi 10 phút tối đa 1 lần
		if (!w.getBiome(p.getBlockPos()).isIn(BiomeTags.IS_FOREST) && !w.getBiome(p.getBlockPos()).isIn(BiomeTags.IS_TAIGA)
			&& !w.getBiome(p.getBlockPos()).isIn(BiomeTags.IS_JUNGLE)) return;
		int fires = 0;
		BlockPos o = p.getBlockPos();
		for (BlockPos pos : BlockPos.iterate(o.add(-20, -8, -20), o.add(20, 12, 20))) {
			if (w.getBlockState(pos).isOf(Blocks.FIRE)) {
				if (++fires >= FIRE_NEEDED) break;
			}
		}
		if (fires < FIRE_NEEDED) return;
		FirePythonEntity py = MaphaEntities.FIRE_PYTHON.create(w);
		if (py == null) return;
		double a = w.random.nextDouble() * Math.PI * 2;
		int x = (int) (p.getX() + Math.cos(a) * 14), z = (int) (p.getZ() + Math.sin(a) * 14);
		int y = w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
		py.refreshPositionAndAngles(x + 0.5, y, z + 0.5, 0, 0);
		w.spawnEntity(py);
		py.setTarget(p);
		lastPython = now;
		w.spawnParticles(net.minecraft.particle.ParticleTypes.FLAME, x + 0.5, y + 1, z + 0.5, 120, 1.5, 1.5, 1.5, 0.15);
		for (ServerPlayerEntity pl : w.getPlayers(q -> q.squaredDistanceTo(p) < 96 * 96))
			pl.sendMessage(Text.literal("🔥 Khu rừng bị thiêu rụi... Trăn Lửa đã thức giấc!").formatted(Formatting.GOLD, Formatting.BOLD), false);
	}
}

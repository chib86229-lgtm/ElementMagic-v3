package vn.mapha.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import vn.mapha.MaphaMod;
import vn.mapha.fx.Fx;
import vn.mapha.magic.Element;

/**
 * BOSS Sói Vương Lôi Lv.20 — có toàn bộ kỹ năng Lôi trừ kỹ năng đặc biệt, gọi sói con tới trợ chiến.
 * Rơi Nanh Sói Vương và rất nhiều kinh nghiệm.
 */
public class WolfKingEntity extends MagicWolfEntity {
	private final ServerBossBar bossBar = new ServerBossBar(
		Text.translatable("entity.mapha.wolf_king").append(Text.literal("  Lv.20").formatted(Formatting.YELLOW)),
		BossBar.Color.YELLOW, BossBar.Style.NOTCHED_10);
	private final List<MagicWolfEntity> cubs = new ArrayList<>();
	private int summonTimer = 300;
	private boolean enraged;

	public WolfKingEntity(EntityType<? extends WolfEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 800;
		this.setCustomName(Text.translatable("entity.mapha.wolf_king").append(Text.literal(" Lv.20").formatted(Formatting.GOLD)));
		this.setCustomNameVisible(true);
		this.setPersistent();
	}

	public static DefaultAttributeContainer.Builder attributes() {
		return MobEntity.createMobAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 350)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.33)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8)
			.add(EntityAttributes.GENERIC_ARMOR, 4)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.5)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48);
	}

	@Override
	protected int[] thinkSlots() {
		return new int[] { 0, 1, 2, 3, 5 };
	}

	@Override public int mobLevel() { return 20; }

	// Giảm sức mạnh: chiêu tính như Lv.10, hồi chiêu dài hơn, nghỉ lâu hơn giữa các chiêu.
	@Override protected int castLevel() { return 10; }
	@Override protected double cdMul() { return enraged ? 1.1 : 1.5; }
	@Override protected int extraDelay() { return enraged ? 25 : 50; }

	@Override
	public void tick() {
		super.tick();
		if (this.getWorld().isClient || !(this.getWorld() instanceof ServerWorld w)) return;
		bossBar.setPercent(this.getHealth() / this.getMaxHealth());
		if (!enraged && this.getHealth() < this.getMaxHealth() * 0.5f) {
			enraged = true;
			bossBar.setColor(BossBar.Color.RED);
			Fx.sound(w, this.getPos(), SoundEvents.ENTITY_WOLF_HOWL, 3f, 0.5f);
			Fx.sound(w, this.getPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 3f, 0.6f);
			for (ServerPlayerEntity p : w.getPlayers(pl -> pl.squaredDistanceTo(this) < 60 * 60))
				p.sendMessage(Text.literal("⚡ Sói Vương nổi cơn thịnh nộ!").formatted(Formatting.GOLD, Formatting.BOLD), true);
		}
		cubs.removeIf(c -> c.isRemoved() || !c.isAlive());
		LivingEntity t = this.getTarget();
		if (t != null && --summonTimer <= 0 && cubs.size() < 3) {
			summonTimer = enraged ? 340 : 480;
			int n = enraged ? 2 : 1;
			Fx.sound(w, this.getPos(), SoundEvents.ENTITY_WOLF_HOWL, 2.5f, 0.8f);
			for (int i = 0; i < n && cubs.size() < 3; i++) {
				MagicWolfEntity cub = vn.mapha.entity.MaphaEntities.WOLF.create(w);
				if (cub == null) continue;
				double a = w.random.nextDouble() * Math.PI * 2;
				cub.refreshPositionAndAngles(getX() + Math.cos(a) * 3, getY(), getZ() + Math.sin(a) * 3, getYaw(), 0);
				cub.setBaby(true);
				cub.setTarget(t);
				w.spawnEntity(cub);
				cubs.add(cub);
				w.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK, cub.getX(), cub.getY() + 0.5, cub.getZ(), 30, 0.5, 0.5, 0.5, 0.3);
			}
		}
	}

	@Override
	public void onStartedTrackingBy(ServerPlayerEntity player) {
		super.onStartedTrackingBy(player);
		bossBar.addPlayer(player);
	}

	@Override
	public void onStoppedTrackingBy(ServerPlayerEntity player) {
		super.onStoppedTrackingBy(player);
		bossBar.removePlayer(player);
	}

	@Override
	public void onDeath(DamageSource source) {
		super.onDeath(source);
		if (this.getWorld() instanceof ServerWorld w) {
			for (MagicWolfEntity c : cubs) if (!c.isRemoved()) c.discard();
			cubs.clear();
			for (ServerPlayerEntity p : w.getPlayers(pl -> pl.squaredDistanceTo(this) < 80 * 80))
				p.sendMessage(Text.literal("✦ Sói Vương Lôi đã gục ngã!").formatted(Formatting.GOLD, Formatting.BOLD), false);
			MaphaMod.LOGGER.info("Sói Vương bị hạ gục tại {}", this.getBlockPos());
		}
	}

	@Override
	public void remove(RemovalReason reason) {
		super.remove(reason);
		bossBar.clearPlayers();
	}
}

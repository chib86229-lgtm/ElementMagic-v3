package vn.mapha.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import vn.mapha.magic.Element;

/**
 * Quái dùng ma pháp (v3): có nguyên tố, cấp độ, danh sách chiêu được phép dùng, tuỳ chọn thanh máu boss.
 * Các quái cụ thể chỉ cần chọn thông số trong constructor.
 */
public class CasterMob extends HostileEntity implements ElementalMob {
	protected final Element element;
	protected final int level;
	protected final int[] slots;
	protected final long[] next = new long[8];
	protected final int[] delay = { 80 };
	protected double cdMul = 1.0;
	protected int extraDelay = 20;
	protected ServerBossBar bossBar;

	public CasterMob(EntityType<? extends CasterMob> type, World world, Element element, int level, int[] slots, int xp, Formatting nameColor, BossBar.Color bossColor) {
		super(type, world);
		this.element = element;
		this.level = level;
		this.slots = slots;
		this.experiencePoints = xp;
		String key = "entity.mapha." + Registries.ENTITY_TYPE.getId(type).getPath();
		Text name = Text.translatable(key).append(Text.literal(" Lv." + level).formatted(nameColor));
		this.setCustomName(name);
		this.setCustomNameVisible(true);
		if (bossColor != null) {
			this.bossBar = new ServerBossBar(name, bossColor, BossBar.Style.NOTCHED_10);
			this.setPersistent();
		}
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new SwimGoal(this));
		this.goalSelector.add(2, new MeleeAttackGoal(this, 1.1, false));
		this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.8));
		this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 10.0f));
		this.goalSelector.add(5, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.getWorld().isClient) return;
		if (element != null && slots.length > 0) {
			MobBrain.think(this, element, castLevel(), slots, next, delay, cdMul, extraDelay);
		}
		if (bossBar != null) bossBar.setPercent(this.getHealth() / this.getMaxHealth());
	}

	/** Cấp dùng để tính sức mạnh chiêu (mặc định = cấp hiển thị). */
	protected int castLevel() {
		return level;
	}

	@Override public Element mobElement() { return element; }

	@Override public int mobLevel() { return level; }

	@Override
	public void onStartedTrackingBy(ServerPlayerEntity player) {
		super.onStartedTrackingBy(player);
		if (bossBar != null) bossBar.addPlayer(player);
	}

	@Override
	public void onStoppedTrackingBy(ServerPlayerEntity player) {
		super.onStoppedTrackingBy(player);
		if (bossBar != null) bossBar.removePlayer(player);
	}

	@Override
	public void remove(RemovalReason reason) {
		super.remove(reason);
		if (bossBar != null) bossBar.clearPlayers();
	}
}

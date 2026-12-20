package vn.mapha.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import vn.mapha.magic.Element;

/** Sói Lôi Lv.10 — có ma pháp Lôi (không chiêu đặc biệt, không vùng), sống ở đồng bằng / sa mạc / savanna. */
public class MagicWolfEntity extends WolfEntity implements ElementalMob {
	protected final long[] next = new long[8];
	protected final int[] delay = { 60 };

	public MagicWolfEntity(EntityType<? extends WolfEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 20;
		this.setCustomName(Text.translatable("entity.mapha.wolf").append(Text.literal(" Lv.10").formatted(Formatting.YELLOW)));
		this.setCustomNameVisible(true);
	}

	public static DefaultAttributeContainer.Builder attributes() {
		return MobEntity.createMobAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 40)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.36)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new SwimGoal(this));
		this.goalSelector.add(2, new MeleeAttackGoal(this, 1.25, true));
		this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.9));
		this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 10.0f));
		this.goalSelector.add(5, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	/** Không cho thuần hoá bằng xương. */
	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		return ActionResult.PASS;
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.getWorld().isClient) {
			MobBrain.think(this, Element.LOI, castLevel(), thinkSlots(), next, delay, cdMul(), extraDelay());
		}
	}

	/** Chiêu Lôi được phép dùng (bỏ chiêu đặc biệt và vùng). */
	protected int[] thinkSlots() {
		return new int[] { 0, 1, 2, 5 };
	}

	@Override public Element mobElement() { return Element.LOI; }

	@Override public int mobLevel() { return 10; }

	/** Cấp dùng để tính sức mạnh chiêu (có thể thấp hơn cấp hiển thị). */
	protected int castLevel() { return mobLevel(); }
	protected double cdMul() { return 0.75; }
	protected int extraDelay() { return 0; }
}

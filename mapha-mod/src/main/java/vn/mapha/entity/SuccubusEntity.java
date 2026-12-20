package vn.mapha.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import vn.mapha.magic.Element;

/** Succubus Lv.45 — hệ Tình Yêu, sống trong pháo đài Nether. Giết đủ 10 con sẽ triệu hồi Succubus King. */
public class SuccubusEntity extends CasterMob {
	public SuccubusEntity(EntityType<? extends SuccubusEntity> type, World world) {
		super(type, world, Element.TINH, 45, new int[] { 0, 1, 2, 3 }, 150, Formatting.LIGHT_PURPLE, null);
		this.cdMul = 1.1;
	}

	public static DefaultAttributeContainer.Builder attributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 220)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.31)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 12)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 36);
	}

	/** Chỉ spawn trên gạch Nether (nền pháo đài Nether). */
	public static boolean canSpawnInFortress(EntityType<? extends SuccubusEntity> type, net.minecraft.world.ServerWorldAccess world,
											 net.minecraft.entity.SpawnReason reason, net.minecraft.util.math.BlockPos pos,
											 net.minecraft.util.math.random.Random random) {
		return world.getBlockState(pos.down()).isOf(net.minecraft.block.Blocks.NETHER_BRICKS)
			&& net.minecraft.entity.mob.MobEntity.canMobSpawn(type, world, reason, pos, random);
	}

	@Override
	public void onDeath(DamageSource source) {
		super.onDeath(source);
		if (this.getWorld() instanceof ServerWorld w) BossSpawner.onSuccubusKilled(w, this);
	}
}

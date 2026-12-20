package vn.mapha.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import vn.mapha.magic.Element;

/** BOSS Trăn Lửa — hệ Lửa, dùng mọi chiêu trừ chiêu đặc biệt. Xuất hiện khi một khu rừng bị đốt cháy nghiêm trọng. */
public class FirePythonEntity extends CasterMob {
	public FirePythonEntity(EntityType<? extends FirePythonEntity> type, World world) {
		super(type, world, Element.LUA, 35, new int[] { 0, 1, 2, 3 }, 900, Formatting.GOLD, BossBar.Color.RED);
		this.cdMul = 1.3;
		this.extraDelay = 35;
	}

	public static DefaultAttributeContainer.Builder attributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 500)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14)
			.add(EntityAttributes.GENERIC_ARMOR, 6)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.7)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 44);
	}

	@Override
	public boolean isFireImmune() {
		return true;
	}
}

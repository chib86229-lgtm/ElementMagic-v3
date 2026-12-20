package vn.mapha.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import vn.mapha.magic.Element;

/** BOSS Khối END Một Mắt — hệ Bóng Tối, dùng mọi chiêu trừ chiêu cuối. Sống ở The End. */
public class EndEyeEntity extends CasterMob {
	public EndEyeEntity(EntityType<? extends EndEyeEntity> type, World world) {
		super(type, world, Element.TOI, 60, new int[] { 0, 1, 2, 4 }, 2000, Formatting.DARK_PURPLE, BossBar.Color.PURPLE);
		this.cdMul = 1.3;
		this.extraDelay = 35;
	}

	public static DefaultAttributeContainer.Builder attributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 800)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.26)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 18)
			.add(EntityAttributes.GENERIC_ARMOR, 12)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48);
	}
}

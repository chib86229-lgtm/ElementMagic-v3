package vn.mapha.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import vn.mapha.magic.Element;

/** Rắn độc Lv.30 — hệ Độc, sống trong mọi khu rừng. */
public class PoisonSnakeEntity extends CasterMob {
	public PoisonSnakeEntity(EntityType<? extends PoisonSnakeEntity> type, World world) {
		super(type, world, Element.DOC, 30, new int[] { 0, 1, 3 }, 90, Formatting.GREEN, null);
		this.cdMul = 1.2;
	}

	public static DefaultAttributeContainer.Builder attributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 120)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.33)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32);
	}
}

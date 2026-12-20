package vn.mapha.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import vn.mapha.magic.Element;

/** Người bí ẩn Lv.70 — hệ Bóng Tối (không dùng chiêu cuối và chiêu đặc biệt). Thi thoảng ở Overworld, chủ yếu ở The End. */
public class MysteriousManEntity extends CasterMob {
	public MysteriousManEntity(EntityType<? extends MysteriousManEntity> type, World world) {
		super(type, world, Element.TOI, 70, new int[] { 0, 1, 2 }, 400, Formatting.DARK_PURPLE, null);
		this.cdMul = 1.0;
		this.extraDelay = 10;
	}

	public static DefaultAttributeContainer.Builder attributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 420)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 18)
			.add(EntityAttributes.GENERIC_ARMOR, 8)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40);
	}
}

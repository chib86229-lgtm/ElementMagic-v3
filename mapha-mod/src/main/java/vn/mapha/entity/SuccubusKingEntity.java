package vn.mapha.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import vn.mapha.magic.Element;

/** BOSS Succubus King Lv.50 — hệ Vương (Tình Yêu, dùng cả chiêu đặc biệt). Xuất hiện khi 10 Succubus bị giết. */
public class SuccubusKingEntity extends CasterMob {
	public SuccubusKingEntity(EntityType<? extends SuccubusKingEntity> type, World world) {
		super(type, world, Element.TINH, 50, new int[] { 0, 1, 2, 3, 4 }, 1500, Formatting.LIGHT_PURPLE, BossBar.Color.PINK);
		this.cdMul = 1.2;
		this.extraDelay = 30;
	}

	public static DefaultAttributeContainer.Builder attributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 900)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 20)
			.add(EntityAttributes.GENERIC_ARMOR, 10)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48);
	}
}

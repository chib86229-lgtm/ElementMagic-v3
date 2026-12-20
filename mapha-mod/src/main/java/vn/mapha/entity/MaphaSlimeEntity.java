package vn.mapha.entity;

import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import vn.mapha.magic.Element;

/** Slime Lv.1 — không nguyên tố, máu 20, không mana, không phân thân. */
public class MaphaSlimeEntity extends SlimeEntity implements ElementalMob {
	public MaphaSlimeEntity(EntityType<? extends SlimeEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 3;
		this.setCustomName(Text.translatable("entity.mapha.slime").append(Text.literal(" Lv.1").formatted(Formatting.GREEN)));
		this.setCustomNameVisible(true);
	}

	public static DefaultAttributeContainer.Builder attributes() {
		return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 20);
	}

	private void applyStats(boolean heal) {
		EntityAttributeInstance hp = this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
		if (hp != null) hp.setBaseValue(20);
		if (heal || this.getHealth() > 20f) this.setHealth(20f);
	}

	@Override
	public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, EntityData entityData) {
		EntityData r = super.initialize(world, difficulty, spawnReason, entityData);
		NbtCompound n = new NbtCompound();
		n.putInt("Size", 0);
		super.readCustomDataFromNbt(n);
		applyStats(true);
		return r;
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		applyStats(false);
	}

	@Override public Element mobElement() { return null; }

	@Override public int mobLevel() { return 1; }
}

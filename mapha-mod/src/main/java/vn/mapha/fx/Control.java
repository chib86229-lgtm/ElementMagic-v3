package vn.mapha.fx;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** Khống chế: tê liệt / trói, đẩy, làm chậm. */
public final class Control {
	private Control() {}

	private static final Identifier LOCK_SPEED = Identifier.of("mapha", "lock_speed");
	private static final Identifier LOCK_JUMP = Identifier.of("mapha", "lock_jump");
	private static final Map<UUID, LockTask> LOCKS = new HashMap<>();

	private static final class LockTask extends Tasks.Task {
		final LivingEntity e;
		int remaining;

		LockTask(LivingEntity e, int ticks) {
			this.e = e;
			this.remaining = ticks;
			EntityAttributeInstance sp = e.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
			if (sp != null && !sp.hasModifier(LOCK_SPEED))
				sp.addTemporaryModifier(new EntityAttributeModifier(LOCK_SPEED, -1.0, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			EntityAttributeInstance jp = e.getAttributeInstance(EntityAttributes.GENERIC_JUMP_STRENGTH);
			if (jp != null && !jp.hasModifier(LOCK_JUMP))
				jp.addTemporaryModifier(new EntityAttributeModifier(LOCK_JUMP, -1.0, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}

		@Override protected void tick() {
			if (e.isRemoved() || e.isDead() || --remaining <= 0) finish();
		}

		@Override protected void end() {
			EntityAttributeInstance sp = e.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
			if (sp != null) sp.removeModifier(LOCK_SPEED);
			EntityAttributeInstance jp = e.getAttributeInstance(EntityAttributes.GENERIC_JUMP_STRENGTH);
			if (jp != null) jp.removeModifier(LOCK_JUMP);
			LOCKS.remove(e.getUuid());
		}
	}

	/** Tê liệt / trói hoàn toàn: không đi, không nhảy. */
	public static void lock(LivingEntity e, int ticks) {
		LockTask t = LOCKS.get(e.getUuid());
		if (t != null) {
			t.remaining = Math.max(t.remaining, ticks);
			return;
		}
		t = new LockTask(e, ticks);
		LOCKS.put(e.getUuid(), t);
		Tasks.add(t);
	}

	public static boolean isLocked(Entity e) {
		return LOCKS.containsKey(e.getUuid());
	}

	public static void slow(LivingEntity e, int ticks, int amplifier) {
		e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, ticks, amplifier, false, false, true));
	}

	/** Đặt vận tốc và đồng bộ ngay cho người chơi. */
	public static void push(Entity e, Vec3d v) {
		e.setVelocity(v);
		e.velocityModified = true;
		if (e instanceof ServerPlayerEntity sp && sp.networkHandler != null) {
			sp.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(sp));
		}
	}

	public static void addVelocity(Entity e, Vec3d v) {
		push(e, e.getVelocity().add(v));
	}
}

package vn.mapha.skill;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import vn.mapha.magic.Element;
import vn.mapha.magic.MagicData;
import vn.mapha.magic.MagicManager;

/** Ngữ cảnh khi thi triển một chiêu (người chơi hoặc quái). */
public final class SkillContext {
	public final ServerWorld world;
	public final LivingEntity caster;
	public final ServerPlayerEntity player;
	public final MagicData data;
	public final Element element;
	public final int level;
	public final boolean overcharge;
	public final Vec3d aim;
	/** nếu khác null: thay cho mana tính sẵn (vd. Cổ Thụ tiêu hao theo mana hiện có) */
	public Double costOverride;

	public SkillContext(ServerWorld world, LivingEntity caster, Element element, int level, boolean overcharge, Vec3d aim) {
		this.world = world;
		this.caster = caster;
		this.player = caster instanceof ServerPlayerEntity p ? p : null;
		this.data = player != null ? MagicManager.get(player) : null;
		this.element = element;
		this.level = level;
		this.overcharge = overcharge;
		this.aim = aim.lengthSquared() < 1e-6 ? new Vec3d(0, 0, 1) : aim.normalize();
	}

	/** Hệ số sức mạnh: theo cấp và Cường Hoá. */
	public float power() {
		return MagicManager.levelScale(level) * (overcharge ? 1.6f : 1f);
	}

	public Vec3d eye() { return caster.getEyePos(); }

	public Vec3d feet() { return caster.getPos(); }

	public Vec3d flatAim() {
		Vec3d f = new Vec3d(aim.x, 0, aim.z);
		return f.lengthSquared() < 1e-6 ? new Vec3d(0, 0, 1) : f.normalize();
	}

	public boolean fail(String msg) {
		if (player != null) player.sendMessage(Text.literal("✖ " + msg).formatted(Formatting.RED), true);
		return false;
	}

	public float dmg(float base) {
		return base * power();
	}

	/** Điểm ngắm (va chạm block) trong tầm range. */
	public Vec3d targetPoint(double range) {
		Vec3d from = eye();
		Vec3d to = from.add(aim.multiply(range));
		var hit = world.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, caster));
		return hit.getType() == HitResult.Type.MISS ? to : hit.getPos();
	}

	/** Điểm ngắm "đặt xuống mặt đất". */
	public Vec3d groundPoint(double range) {
		Vec3d p = targetPoint(range);
		Vec3d from = p.add(0, 1.5, 0);
		var hit = world.raycast(new RaycastContext(from, from.add(0, -40, 0), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, caster));
		return hit.getType() == HitResult.Type.MISS ? p : hit.getPos();
	}

	/** Sinh vật đầu tiên trên đường ngắm. */
	public LivingEntity targetEntity(double range, double inflate) {
		Vec3d from = eye();
		Vec3d to = from.add(aim.multiply(range));
		LivingEntity best = null;
		double bestD = Double.MAX_VALUE;
		for (Entity e : world.getOtherEntities(caster, caster.getBoundingBox().stretch(aim.multiply(range)).expand(2.0),
				x -> x instanceof LivingEntity le && le.isAlive() && !le.isSpectator())) {
			var r = e.getBoundingBox().expand(inflate).raycast(from, to);
			if (r.isPresent()) {
				double d = from.squaredDistanceTo(r.get());
				if (d < bestD) {
					bestD = d;
					best = (LivingEntity) e;
				}
			}
		}
		return best;
	}
}

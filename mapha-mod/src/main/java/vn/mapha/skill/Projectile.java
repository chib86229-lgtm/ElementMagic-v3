package vn.mapha.skill;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import vn.mapha.fx.Displays;
import vn.mapha.fx.Tasks;

/** Đạn ma pháp mô phỏng phía server: hình block_display + hạt, va chạm block / sinh vật. */
public class Projectile extends Tasks.Task {
	public final ServerWorld world;
	public final LivingEntity owner;
	public Vec3d pos;
	public Vec3d vel;
	public double gravity = 0;
	public int maxAge = 60;
	public double hitRadius = 0.6;
	public boolean pierce = false;
	public boolean hitBlocks = true;
	public Entity display;
	/** các display phụ đi theo đạn */
	public final List<Entity> extras = new ArrayList<>();
	public Consumer<Projectile> trail = p -> {};
	public BiConsumer<Projectile, LivingEntity> onEntity = (p, e) -> {};
	public Consumer<Projectile> onImpact = p -> {};
	private final Set<UUID> hit = new HashSet<>();

	public Projectile(ServerWorld world, LivingEntity owner, Vec3d pos, Vec3d vel) {
		this.world = world;
		this.owner = owner;
		this.pos = pos;
		this.vel = vel;
	}

	public Projectile launch() {
		Tasks.add(this);
		return this;
	}

	@Override
	protected void tick() {
		double speed = vel.length();
		int steps = Math.max(1, (int) Math.ceil(speed / 0.6));
		Vec3d stepVec = vel.multiply(1.0 / steps);
		for (int i = 0; i < steps; i++) {
			Vec3d next = pos.add(stepVec);
			if (hitBlocks) {
				var bh = world.raycast(new RaycastContext(pos, next, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, owner));
				if (bh.getType() != HitResult.Type.MISS) {
					pos = bh.getPos();
					onImpact.accept(this);
					finish();
					return;
				}
			}
			pos = next;
			Box box = new Box(pos, pos).expand(hitRadius);
			List<LivingEntity> list = world.getEntitiesByClass(LivingEntity.class, box,
				e -> e.isAlive() && e != owner && !e.isSpectator() && !hit.contains(e.getUuid()));
			for (LivingEntity e : list) {
				if (!MagicDamage.canHurt(owner, e)) continue;
				hit.add(e.getUuid());
				onEntity.accept(this, e);
				if (!pierce) {
					onImpact.accept(this);
					finish();
					return;
				}
			}
		}
		vel = vel.add(0, -gravity, 0);
		if (display != null && !display.isRemoved()) display.setPosition(pos);
		for (Entity x : extras) if (!x.isRemoved()) x.setPosition(pos);
		trail.accept(this);
		if (age >= maxAge) {
			onImpact.accept(this);
			finish();
		}
	}

	@Override
	protected void end() {
		Displays.remove(display);
		for (Entity x : extras) Displays.remove(x);
	}
}

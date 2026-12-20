package vn.mapha.skill;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import vn.mapha.fx.Fx;
import vn.mapha.magic.Element;

/** Một "vùng" ma pháp. */
public class Zone {
	public interface Logic {
		void tick(Zone z);

		default void end(Zone z) {}
	}

	public final ServerWorld world;
	public final UUID owner;
	public final Element element;
	public final String kind;
	public Vec3d center;
	public double radius;
	public int life;
	public int age;
	public boolean followOwner;
	public boolean showCircle = true;
	/** tầng: vùng tạo sau nằm "trên" vùng tạo trước */
	public int layer;
	public long createdTick;
	/** hệ số bán kính hiệu lực (Mưa Nước thu hẹp vùng đối thủ) */
	public double radiusMod = 1.0;
	/** máu của lá chắn (nếu là lá chắn) */
	public double shieldHp = 0;
	public Zone partner;
	public int contestEnd = -1;
	public Vec3d contestMid;
	public Vec3d contestNormal;
	public boolean removed;
	public Logic logic;
	public double heightRange;

	public Zone(ServerWorld world, UUID owner, Element element, String kind, Vec3d center, double radius, int life) {
		this.world = world;
		this.owner = owner;
		this.element = element;
		this.kind = kind;
		this.center = center;
		this.radius = radius * sizeMul(world.getEntity(owner));
		this.life = life;
		this.heightRange = Math.max(4, this.radius * 0.7);
		this.createdTick = world.getServer().getTicks();
	}

	/** Vùng/chiêu lớn dần theo cấp: +2.5% mỗi cấp, tối đa x2.5 (đạt ở Lv.61). Quái tối đa x1.3. */
	public static double sizeMul(net.minecraft.entity.Entity e) {
		int lv = 1;
		double cap = 2.5;
		if (e instanceof net.minecraft.server.network.ServerPlayerEntity p) lv = vn.mapha.magic.MagicManager.level(p);
		else if (e instanceof vn.mapha.entity.ElementalMob m) { lv = m.mobLevel(); cap = 1.3; }
		return Math.min(cap, 1.0 + 0.025 * (lv - 1));
	}

	public double effRadius() {
		return radius * radiusMod;
	}

	public boolean contains(Vec3d p) {
		double dx = p.x - center.x, dz = p.z - center.z, dy = p.y - center.y;
		double r = effRadius();
		if (dx * dx + dz * dz > r * r || dy < -2.5 || dy > heightRange) return false;
		if (partner != null && contestNormal != null) {
			Vec3d rel = new Vec3d(p.x - contestMid.x, 0, p.z - contestMid.z);
			return rel.dotProduct(contestNormal) >= 0;
		}
		return true;
	}

	public boolean contains(LivingEntity e) {
		return e.getWorld() == world && contains(e.getPos());
	}

	public List<LivingEntity> inside() {
		double r = effRadius();
		Box box = new Box(center.x - r, center.y - 3, center.z - r, center.x + r, center.y + heightRange, center.z + r);
		List<LivingEntity> out = new ArrayList<>();
		for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, box, x -> x.isAlive() && !x.isSpectator())) {
			if (contains(e)) out.add(e);
		}
		return out;
	}

	public LivingEntity ownerEntity() {
		var e = world.getEntity(owner);
		return e instanceof LivingEntity le ? le : null;
	}

	public boolean isOwner(LivingEntity e) {
		return e.getUuid().equals(owner);
	}

	public Vec3d layerCenter() {
		return center.add(0, 0.12 + layer * 2.4, 0);
	}

	/** Vòng ma thuật xoay: vòng ngoài, vòng trong và ngôi sao 6 cánh, màu theo nguyên tố. */
	public void drawCircle() {
		if (!showCircle || age % 3 != 0) return;
		Vec3d c = layerCenter();
		double r = effRadius();
		double phase = age * 0.04;
		var main = Fx.dust(element, 1.3f);
		var soft = Fx.dust2(element.color, 0xFFFFFF, 0.9f);
		int n = (int) Math.min(120, Math.max(24, r * 7));
		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n;
			double x = c.x + Math.cos(a) * r, z = c.z + Math.sin(a) * r;
			if (partner != null && contestNormal != null) {
				Vec3d rel = new Vec3d(x - contestMid.x, 0, z - contestMid.z);
				if (rel.dotProduct(contestNormal) < 0) continue;
			}
			world.spawnParticles(main, x, c.y, z, 1, 0, 0, 0, 0);
		}
		Fx.ring(world, soft, c, r * 0.82, Math.max(12, n / 2), -phase);
		for (int t = 0; t < 2; t++) {
			Vec3d[] v = new Vec3d[3];
			for (int k = 0; k < 3; k++) {
				double a = phase + Math.PI * 2 * k / 3 + t * Math.PI / 3;
				v[k] = new Vec3d(c.x + Math.cos(a) * r * 0.82, c.y, c.z + Math.sin(a) * r * 0.82);
			}
			for (int k = 0; k < 3; k++) Fx.line(world, main, v[k], v[(k + 1) % 3], 0.8);
		}
		world.spawnParticles(ParticleTypes.END_ROD, c.x, c.y + 0.2, c.z, 1, r * 0.4, 0.1, r * 0.4, 0.002);
	}
}

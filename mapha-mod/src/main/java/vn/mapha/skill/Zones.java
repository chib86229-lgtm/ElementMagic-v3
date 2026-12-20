package vn.mapha.skill;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import vn.mapha.fx.Fx;
import vn.mapha.magic.Element;

/**
 * Quản lý mọi vùng ma pháp. Quy tắc chồng vùng (file nguyên tắc mod):
 *  - Hai vùng chồng nhau: cả hai cùng gây hiệu ứng; vùng ấn trước ở tầng dưới, ấn sau ở tầng trên.
 *  - Nếu hai vùng ấn cùng lúc (<= 10 tick): mỗi vùng chỉ chiếm nửa; sau 5 giây, chủ vùng nào thấp máu hơn
 *    sẽ mất vùng và vùng kia chiếm trọn.
 */
public final class Zones {
	private static final List<Zone> ALL = new ArrayList<>();
	private static final List<Zone> PENDING = new ArrayList<>();

	private Zones() {}

	public static Zone spawn(Zone z) {
		List<Zone> all = new ArrayList<>(ALL);
		all.addAll(PENDING);
		for (Zone o : all) {
			if (o.world != z.world || o.removed || o.owner.equals(z.owner)) continue;
			if (o.center.distanceTo(z.center) >= o.effRadius() + z.effRadius()) continue;
			z.layer = Math.max(z.layer, o.layer + 1);
			if (Math.abs(z.createdTick - o.createdTick) <= 10 && o.partner == null && z.partner == null) {
				Vec3d mid = o.center.add(z.center).multiply(0.5);
				Vec3d n = new Vec3d(z.center.x - o.center.x, 0, z.center.z - o.center.z);
				if (n.lengthSquared() < 1e-4) n = new Vec3d(1, 0, 0);
				n = n.normalize();
				z.partner = o;
				o.partner = z;
				z.contestMid = o.contestMid = mid;
				z.contestNormal = n;
				o.contestNormal = n.negate();
				z.contestEnd = o.age + 100;
				o.contestEnd = z.contestEnd;
				z.layer = o.layer;
				announce(z, o, "⚔ Hai vùng ma pháp va chạm! Sau 5 giây, ai thấp máu hơn sẽ mất vùng!");
			}
		}
		PENDING.add(z);
		return z;
	}

	private static void announce(Zone a, Zone b, String msg) {
		for (UUID id : new UUID[] { a.owner, b.owner }) {
			var e = a.world.getEntity(id);
			if (e instanceof ServerPlayerEntity sp) sp.sendMessage(Text.literal(msg).formatted(Formatting.GOLD), true);
		}
	}

	public static List<Zone> all() {
		return ALL;
	}

	/** Vùng của chính người này (theo nguyên tố / loại). */
	public static Zone ownZone(LivingEntity caster, Element el, String kind) {
		for (Zone z : ALL) {
			if (z.removed || !z.owner.equals(caster.getUuid()) || z.element != el) continue;
			if (kind != null && !z.kind.equals(kind)) continue;
			return z;
		}
		return null;
	}

	/** Vùng của chính người này mà vị trí p đang nằm trong. */
	public static Zone ownZoneContaining(LivingEntity caster, Element el, Vec3d p, String... kinds) {
		for (Zone z : ALL) {
			if (z.removed || !z.owner.equals(caster.getUuid()) || z.element != el || z.world != caster.getWorld()) continue;
			boolean okKind = kinds.length == 0;
			for (String k : kinds) if (z.kind.equals(k)) okKind = true;
			if (okKind && z.contains(p)) return z;
		}
		return null;
	}

	public static void remove(Zone z) {
		if (z.removed) return;
		z.removed = true;
		try {
			if (z.logic != null) z.logic.end(z);
		} catch (Throwable ignored) {
		}
	}

	public static void tick(MinecraftServer server) {
		if (!PENDING.isEmpty()) {
			ALL.addAll(PENDING);
			PENDING.clear();
		}
		// Mưa Nước thu hẹp vùng của đối thủ nằm trong mưa
		for (Zone z : ALL) {
			if (z.removed) continue;
			z.radiusMod = 1.0;
			for (Zone rain : ALL) {
				if (rain.removed || rain == z || !rain.kind.equals("rain") || rain.owner.equals(z.owner) || rain.world != z.world) continue;
				if (rain.contains(z.center)) {
					z.radiusMod = 0.6;
					break;
				}
			}
		}
		Iterator<Zone> it = ALL.iterator();
		while (it.hasNext()) {
			Zone z = it.next();
			if (z.removed) {
				it.remove();
				continue;
			}
			z.age++;
			LivingEntity owner = z.ownerEntity();
			if (z.followOwner) {
				if (owner == null || !owner.isAlive()) {
					remove(z);
					it.remove();
					continue;
				}
				z.center = owner.getPos();
			}
			resolveContest(z, owner);
			if (z.removed) {
				it.remove();
				continue;
			}
			z.drawCircle();
			try {
				if (z.logic != null) z.logic.tick(z);
			} catch (Throwable t) {
				vn.mapha.MaphaMod.LOGGER.error("Zone lỗi", t);
				z.removed = true;
			}
			if (z.removed || z.age >= z.life) {
				remove(z);
				it.remove();
			}
		}
	}

	private static void resolveContest(Zone z, LivingEntity owner) {
		if (z.partner == null || z.contestEnd < 0 || z.age < z.contestEnd) return;
		Zone o = z.partner;
		if (o.removed) {
			z.partner = null;
			return;
		}
		// chỉ một trong hai vùng xử lý: vùng có uuid chủ nhỏ hơn
		if (z.owner.compareTo(o.owner) > 0) return;
		LivingEntity oo = o.ownerEntity();
		float hz = owner != null ? owner.getHealth() : -1;
		float ho = oo != null ? oo.getHealth() : -1;
		Zone loser = hz < ho ? z : o;
		Zone winner = loser == z ? o : z;
		winner.partner = null;
		loser.partner = null;
		winner.radius *= 1.15;
		winner.life += 100;
		Fx.sphere(loser.world, ParticleTypes.EXPLOSION, loser.layerCenter().add(0, 1, 0), 2, 8);
		Fx.sound(loser.world, loser.center, SoundEvents.BLOCK_GLASS_BREAK, 1.5f, 0.7f);
		announce(winner, loser, "✦ Vùng " + winner.element.vi + " đã chiếm trọn vùng đối phương!");
		remove(loser);
	}

	public static void clear() {
		for (Zone z : ALL) remove(z);
		for (Zone z : PENDING) remove(z);
		ALL.clear();
		PENDING.clear();
	}
}

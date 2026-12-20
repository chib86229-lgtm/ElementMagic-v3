package vn.mapha.skill;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import vn.mapha.entity.ElementalMob;
import vn.mapha.magic.Element;
import vn.mapha.magic.MagicData;
import vn.mapha.magic.MagicManager;

/** Gây sát thương ma pháp có tính khắc chế nguyên tố (x1.5 / x0.5). */
public final class MagicDamage {
	private MagicDamage() {}

	public static Element elementOf(Entity e) {
		if (e instanceof ServerPlayerEntity p) {
			MagicData d = MagicManager.get(p);
			return d.hasMagic ? d.activeElement() : null;
		}
		if (e instanceof ElementalMob m) return m.mobElement();
		return null;
	}

	public static boolean canHurt(LivingEntity attacker, LivingEntity target) {
		if (target == null || target == attacker || !target.isAlive() || target.isSpectator()) return false;
		if (target instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())) return false;
		return true;
	}

	public static boolean hurt(ServerWorld w, LivingEntity attacker, LivingEntity target, Element el, float dmg) {
		if (!canHurt(attacker, target)) return false;
		float mult = Element.multiplier(el, elementOf(target));
		DamageSource src = w.getDamageSources().indirectMagic(attacker != null ? attacker : target, attacker);
		target.timeUntilRegen = 0;
		boolean ok = target.damage(src, dmg * mult);
		if (ok && mult > 1f) {
			w.spawnParticles(ParticleTypes.CRIT, target.getX(), target.getBodyY(0.6), target.getZ(), 8, 0.3, 0.3, 0.3, 0.2);
		} else if (ok && mult < 1f) {
			w.spawnParticles(ParticleTypes.SMOKE, target.getX(), target.getBodyY(0.6), target.getZ(), 5, 0.3, 0.3, 0.3, 0.02);
		}
		return ok;
	}

	/** Sát thương ngạt (bỏ qua khắc chế): dùng cho "gây ngạt". */
	public static void suffocate(ServerWorld w, LivingEntity attacker, LivingEntity target, float dmg) {
		if (!canHurt(attacker, target)) return;
		target.timeUntilRegen = 0;
		target.damage(w.getDamageSources().drown(), dmg);
	}

	/** Mọi sinh vật sống trong cầu bán kính r. */
	public static List<LivingEntity> near(ServerWorld w, Vec3d c, double r, LivingEntity exclude) {
		Box box = new Box(c, c).expand(r);
		return w.getEntitiesByClass(LivingEntity.class, box, e ->
			e.isAlive() && e != exclude && !e.isSpectator()
				&& e.getPos().add(0, e.getHeight() * 0.5, 0).squaredDistanceTo(c) <= r * r);
	}
}

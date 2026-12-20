package vn.mapha.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import vn.mapha.magic.Element;
import vn.mapha.skill.Skill;
import vn.mapha.skill.SkillCaster;
import vn.mapha.skill.Skills;

/** Bộ não dùng chiêu cho quái ma pháp: chọn chiêu hợp khoảng cách + hồi chiêu. */
public final class MobBrain {
	private MobBrain() {}

	public static void think(MobEntity mob, Element el, int level, int[] slots, long[] next, int[] delay) {
		think(mob, el, level, slots, next, delay, 0.75, 0);
	}

	/** cdMul: hệ số hồi chiêu (1.0 = nguyên bản), extraDelay: nghỉ thêm giữa 2 chiêu (tick). */
	public static void think(MobEntity mob, Element el, int level, int[] slots, long[] next, int[] delay, double cdMul, int extraDelay) {
		if (!(mob.getWorld() instanceof ServerWorld w)) return;
		LivingEntity t = mob.getTarget();
		if (t == null || !t.isAlive()) return;
		if (delay[0] > 0) {
			delay[0]--;
			return;
		}
		double d = Math.sqrt(mob.squaredDistanceTo(t));
		if (d > 36) return;
		long now = w.getTime();
		List<Integer> ok = new ArrayList<>();
		for (int slot : slots) {
			Skill s = Skills.get(el, slot);
			if (s == null || now < next[slot]) continue;
			boolean inRange = switch (slot) {
				case 0 -> d > 3 && d < 26;
				case 1 -> d < 24;
				case 2 -> d < 30;
				case 3 -> d < 11;
				case 5 -> d > 8 && d < 30;
				default -> true;
			};
			if (inRange) ok.add(slot);
		}
		if (ok.isEmpty()) return;
		int slot = ok.get(w.random.nextInt(ok.size()));
		mob.getLookControl().lookAt(t, 40f, 40f);
		Vec3d aim = t.getPos().add(0, t.getHeight() * 0.5, 0).subtract(mob.getEyePos());
		if (SkillCaster.castMob(mob, el, slot, level, aim)) {
			Skill s = Skills.get(el, slot);
			next[slot] = now + Math.max(60, (long) (s.cooldown() * cdMul));
			delay[0] = 30 + w.random.nextInt(30) + extraDelay;
			mob.swingHand(Hand.MAIN_HAND);
		}
	}
}

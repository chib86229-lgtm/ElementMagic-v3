package vn.mapha.skill;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import vn.mapha.magic.Element;
import vn.mapha.magic.MagicData;
import vn.mapha.magic.MagicManager;

/** Cổng thi triển chiêu: kiểm tra mana, hồi chiêu, điều kiện. */
public final class SkillCaster {
	public static final int CLICK_SLOT = 100;

	private SkillCaster() {}

	public static double costOf(Skill s, int level, boolean overcharge) {
		return s.mana() * (1 + 0.02 * (level - 1)) * (overcharge ? 2.0 : 1.0);
	}

	public static void castPlayer(ServerPlayerEntity p, int slot) {
		MagicData d = MagicManager.get(p);
		if (!d.hasMagic) {
			p.sendMessage(Text.literal("Bạn không có ma pháp.").formatted(Formatting.GRAY), true);
			return;
		}
		Element el = d.activeElement();
		if (el == null || !p.isAlive() || p.isSpectator()) return;
		ServerWorld w = p.getServerWorld();

		if (slot == CLICK_SLOT) {
			if (el == Element.LOI && d.orbs > 0) ThunderSkills.fireOrb(p);
			return;
		}
		Skill s = Skills.get(el, slot);
		if (s == null) return;
		long now = w.getServer().getTicks();
		if (now < d.cooldownUntil[slot]) {
			double sec = (d.cooldownUntil[slot] - now) / 20.0;
			p.sendMessage(Text.literal(String.format("⏳ %s còn hồi %.1fs", s.name(), sec)).formatted(Formatting.GRAY), true);
			return;
		}
		int level = MagicManager.level(p);
		boolean over = p.isSneaking() && s.scalable();
		double cost = costOf(s, level, over);
		if (d.mana + 1e-6 < cost) {
			p.sendMessage(Text.literal(String.format("✖ Không đủ mana (%.0f / %.0f)", d.mana, cost)).formatted(Formatting.RED), true);
			return;
		}
		SkillContext ctx = new SkillContext(w, p, el, level, over, p.getRotationVec(1.0f));
		boolean ok;
		try {
			ok = s.exec().cast(ctx);
		} catch (Throwable t) {
			vn.mapha.MaphaMod.LOGGER.error("Lỗi khi dùng chiêu " + s.name(), t);
			ok = false;
		}
		if (!ok) return;
		double finalCost = ctx.costOverride != null ? ctx.costOverride : cost;
		d.mana = Math.max(0, d.mana - finalCost);
		d.cooldownUntil[slot] = now + s.cooldown();
		d.dirty = true;
		p.swingHand(Hand.MAIN_HAND, true);
		if (over) p.sendMessage(Text.literal("✦ CƯỜNG HOÁ: " + s.name()).withColor(el.color), true);
	}

	/** Quái dùng chiêu (không tốn mana, hồi chiêu do AI quản lý). */
	public static boolean castMob(MobEntity mob, Element el, int slot, int level, Vec3d aim) {
		Skill s = Skills.get(el, slot);
		if (s == null || !(mob.getWorld() instanceof ServerWorld w)) return false;
		SkillContext ctx = new SkillContext(w, mob, el, level, false, aim);
		try {
			return s.exec().cast(ctx);
		} catch (Throwable t) {
			vn.mapha.MaphaMod.LOGGER.error("Quái lỗi khi dùng chiêu " + s.name(), t);
			return false;
		}
	}
}

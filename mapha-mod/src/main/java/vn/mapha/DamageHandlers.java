package vn.mapha;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import vn.mapha.magic.Element;
import vn.mapha.magic.MagicData;
import vn.mapha.magic.MagicManager;
import vn.mapha.skill.TreeSkills;
import vn.mapha.skill.WaterSkills;

/** Xử lý các hiệu ứng bị động khi nhận sát thương: kháng lửa, bong bóng nước, lá chắn gỗ. */
public final class DamageHandlers {
	private DamageHandlers() {}

	public static void register() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (entity.getWorld().isClient) return true;
			LivingEntity attacker = source.getAttacker() instanceof LivingEntity a ? a : null;

			if (entity instanceof ServerPlayerEntity p) {
				MagicData d = MagicManager.get(p);
				// Lửa: kháng hiệu ứng lửa
				if (d.hasMagic && d.activeElement() == Element.LUA && source.isIn(DamageTypeTags.IS_FIRE)) return false;
				// Nước: bong bóng bảo vệ
				if (d.bubbleCharges > 0 && attacker != null && WaterSkills.onBubbleHit(p, attacker)) return false;
			}
			// Cây: lá chắn gỗ hấp thụ sát thương
			if (TreeSkills.absorb(entity, attacker, amount)) return false;
			return true;
		});
	}
}

package vn.mapha.mixin;

import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.mapha.item.GearItems;

/** Hiệu ứng xấu của giáp dân làng: dân làng đòi giá cao hơn khi trao đổi. */
@Mixin(VillagerEntity.class)
public abstract class VillagerEntityMixin {
	@Inject(method = "prepareOffersFor", at = @At("TAIL"), require = 0)
	private void mapha$expensive(PlayerEntity player, CallbackInfo ci) {
		int n = GearItems.villagerPieces(player);
		if (n <= 0) return;
		for (TradeOffer offer : ((VillagerEntity) (Object) this).getOffers()) {
			int base = offer.getOriginalFirstBuyItem().getCount();
			offer.increaseSpecialPrice(Math.max(1, (int) Math.ceil(base * 0.25 * n)));
		}
	}
}

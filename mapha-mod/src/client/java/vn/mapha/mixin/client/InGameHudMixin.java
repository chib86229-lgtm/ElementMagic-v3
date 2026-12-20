package vn.mapha.mixin.client;

import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.mapha.client.MaphaHud;

/** Ẩn hàng tim mặc định để thay bằng thanh máu có số (máu cao hàng nghìn sẽ tạo "bức tường tim"). */
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
	@Inject(method = "renderHealthBar", at = @At("HEAD"), cancellable = true, require = 0)
	private void mapha$hideHearts(CallbackInfo ci) {
		if (MaphaHud.hpBarActive()) ci.cancel();
	}
}

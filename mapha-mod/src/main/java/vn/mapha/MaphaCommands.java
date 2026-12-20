package vn.mapha;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.Arrays;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import vn.mapha.entity.MaphaEntities;
import vn.mapha.entity.WolfKingEntity;
import vn.mapha.magic.Element;
import vn.mapha.magic.MagicData;
import vn.mapha.magic.MagicManager;

/** Lệnh quản trị: /mapha set|all|reroll|mana|boss */
public final class MaphaCommands {
	private MaphaCommands() {}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
			CommandManager.literal("mapha").requires(src -> src.hasPermissionLevel(2))
				.then(CommandManager.literal("set")
					.then(CommandManager.argument("element", StringArgumentType.word())
						.suggests((ctx, b) -> CommandSource.suggestMatching(Arrays.stream(Element.values()).map(e -> e.id), b))
						.executes(ctx -> {
							ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
							Element e = Element.byId(StringArgumentType.getString(ctx, "element"));
							if (e == null) {
								ctx.getSource().sendError(Text.literal("Nguyên tố hợp lệ: lua, bang, nuoc, cay, dat, loi"));
								return 0;
							}
							MagicManager.setElement(p, MagicManager.get(p), e);
							MagicManager.applyPassives(p, MagicManager.get(p));
							ctx.getSource().sendFeedback(() -> Text.literal("Đã đặt ma pháp: " + e.vi), false);
							return 1;
						})))
				.then(CommandManager.literal("all").executes(ctx -> {
					ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
					MagicManager.setAll(p, MagicManager.get(p));
					ctx.getSource().sendFeedback(() -> Text.literal("Bạn đã trở thành Vạn Nguyên (Vô Địch)."), false);
					return 1;
				}))
				.then(CommandManager.literal("reroll").executes(ctx -> {
					ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
					MagicManager.reroll(p, MagicManager.get(p));
					MagicManager.applyPassives(p, MagicManager.get(p));
					return 1;
				}))
				.then(CommandManager.literal("mana").executes(ctx -> {
					ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
					MagicData d = MagicManager.get(p);
					d.mana = MagicManager.maxMana(p);
					d.dirty = true;
					java.util.Arrays.fill(d.cooldownUntil, 0);
					ctx.getSource().sendFeedback(() -> Text.literal("Đã hồi đầy mana và xoá hồi chiêu."), false);
					return 1;
				}))
				.then(CommandManager.literal("boss").executes(ctx -> {
					ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
					ServerWorld w = p.getServerWorld();
					WolfKingEntity k = MaphaEntities.WOLF_KING.create(w);
					if (k == null) return 0;
					var dir = p.getRotationVec(1f).multiply(1, 0, 1).normalize().multiply(8);
					k.refreshPositionAndAngles(p.getX() + dir.x, p.getY(), p.getZ() + dir.z, p.getYaw() + 180, 0);
					w.spawnEntity(k);
					ctx.getSource().sendFeedback(() -> Text.literal("Sói Vương Lôi xuất hiện!"), true);
					return 1;
				}))
		));
	}
}

package vn.mapha.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import vn.mapha.entity.GoblinEntity;
import vn.mapha.entity.MaphaEntities;
import vn.mapha.entity.OrcEntity;
import vn.mapha.net.CastPayload;
import vn.mapha.net.CyclePayload;
import vn.mapha.net.SyncPayload;

public class MaphaClient implements ClientModInitializer {
	public static final String CAT = "key.categories.mapha";
	public static final KeyBinding[] CAST = new KeyBinding[6];
	public static KeyBinding CYCLE_KEY;
	public static KeyBinding OPEN_KEY;
	private static boolean prevAttack;

	private static Identifier tex(String name) {
		return Identifier.of("mapha", "textures/entity/" + name + ".png");
	}

	@Override
	public void onInitializeClient() {
		int[] codes = { GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_N };
		for (int i = 0; i < 6; i++) {
			CAST[i] = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mapha.skill" + (i + 1), InputUtil.Type.KEYSYM, codes[i], CAT));
		}
		CYCLE_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mapha.cycle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, CAT));
		OPEN_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mapha.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, CAT));

		// renderer quái
		EntityRendererRegistry.register(MaphaEntities.GOBLIN, ctx -> new MaphaBipedRenderer<GoblinEntity>(ctx, tex("goblin"), 0.8f, 0.4f));
		EntityRendererRegistry.register(MaphaEntities.ORC, ctx -> new MaphaBipedRenderer<OrcEntity>(ctx, tex("orc"), 1.3f, 0.9f));
		EntityRendererRegistry.<SlimeEntity>register(MaphaEntities.SLIME, ctx -> new MaphaSlimeRenderer(ctx, tex("slime")));
		EntityRendererRegistry.<WolfEntity>register(MaphaEntities.WOLF, ctx -> new MaphaWolfRenderer(ctx, tex("wolf_thunder"), 1.0f));
		EntityRendererRegistry.<WolfEntity>register(MaphaEntities.WOLF_KING, ctx -> new MaphaWolfRenderer(ctx, tex("wolf_king"), 2.1f));
		// ---- v3 ----
		EntityRendererRegistry.register(MaphaEntities.POISON_SNAKE, ctx -> new MaphaSnakeRenderer<vn.mapha.entity.PoisonSnakeEntity>(ctx, tex("poison_snake"), 2.2f));
		EntityRendererRegistry.register(MaphaEntities.FIRE_PYTHON, ctx -> new MaphaSnakeRenderer<vn.mapha.entity.FirePythonEntity>(ctx, tex("fire_python"), 5.0f));
		EntityRendererRegistry.register(MaphaEntities.SUCCUBUS, ctx -> new MaphaBipedRenderer<vn.mapha.entity.SuccubusEntity>(ctx, tex("succubus"), 1.0f, 0.5f));
		EntityRendererRegistry.register(MaphaEntities.SUCCUBUS_KING, ctx -> new MaphaBipedRenderer<vn.mapha.entity.SuccubusKingEntity>(ctx, tex("succubus_king"), 1.45f, 0.8f));
		EntityRendererRegistry.register(MaphaEntities.MYSTERIOUS_MAN, ctx -> new MaphaBipedRenderer<vn.mapha.entity.MysteriousManEntity>(ctx, tex("mysterious_man"), 1.1f, 0.5f));
		EntityRendererRegistry.register(MaphaEntities.END_EYE, ctx -> new MaphaCubeRenderer<vn.mapha.entity.EndEyeEntity>(ctx, tex("end_eye"), 6.0f));

		ClientPlayNetworking.registerGlobalReceiver(SyncPayload.ID, (payload, context) -> ClientMagic.apply(payload));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientMagic.reset());
		HudRenderCallback.EVENT.register(MaphaHud::render);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null) return;
			ClientMagic.tick();
			for (int i = 0; i < CAST.length; i++) {
				while (CAST[i].wasPressed()) {
					if (ClientMagic.hasMagic && client.currentScreen == null) ClientPlayNetworking.send(new CastPayload(i));
				}
			}
			while (CYCLE_KEY.wasPressed()) {
				if (ClientMagic.hasMagic) ClientPlayNetworking.send(new CyclePayload());
			}
			while (OPEN_KEY.wasPressed()) {
				if (client.currentScreen == null) client.setScreen(new MagicScreen());
			}
			// click chuột để bắn Lôi cầu
			boolean attack = client.options.attackKey.isPressed();
			if (attack && !prevAttack && ClientMagic.orbs > 0 && client.currentScreen == null) {
				ClientPlayNetworking.send(new CastPayload(100));
			}
			prevAttack = attack;
		});
	}
}

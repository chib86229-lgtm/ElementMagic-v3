package vn.mapha.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SlimeEntityRenderer;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.util.Identifier;

/** Slime với texture riêng. */
public class MaphaSlimeRenderer extends SlimeEntityRenderer {
	private final Identifier texture;

	public MaphaSlimeRenderer(EntityRendererFactory.Context ctx, Identifier texture) {
		super(ctx);
		this.texture = texture;
	}

	@Override
	public Identifier getTexture(SlimeEntity entity) {
		return texture;
	}
}

package vn.mapha.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.WolfEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.Identifier;

/** Sói Lôi / Sói Vương: dùng mô hình sói vanilla với texture riêng. */
public class MaphaWolfRenderer extends WolfEntityRenderer {
	private final Identifier texture;
	private final float scale;

	public MaphaWolfRenderer(EntityRendererFactory.Context ctx, Identifier texture, float scale) {
		super(ctx);
		this.texture = texture;
		this.scale = scale;
	}

	@Override
	public Identifier getTexture(WolfEntity wolf) {
		return texture;
	}

	@Override
	protected void scale(WolfEntity wolf, MatrixStack matrices, float amount) {
		matrices.scale(scale, scale, scale);
	}
}

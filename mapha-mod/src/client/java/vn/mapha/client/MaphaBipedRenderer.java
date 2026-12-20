package vn.mapha.client;

import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

/** Renderer dáng người (goblin, orc) dùng khung zombie nhưng texture và kích thước riêng. */
public class MaphaBipedRenderer<T extends MobEntity> extends BipedEntityRenderer<T, BipedEntityModel<T>> {
	private final Identifier texture;
	private final float scale;

	public MaphaBipedRenderer(EntityRendererFactory.Context ctx, Identifier texture, float scale, float shadow) {
		super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.ZOMBIE)), shadow);
		this.texture = texture;
		this.scale = scale;
	}

	@Override
	public Identifier getTexture(T entity) {
		return texture;
	}

	@Override
	protected void scale(T entity, MatrixStack matrices, float amount) {
		matrices.scale(scale, scale, scale);
	}
}

package vn.mapha.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.SilverfishEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

/** Rắn độc / Trăn lửa: dùng khung silverfish phóng to với texture riêng. */
public class MaphaSnakeRenderer<T extends MobEntity> extends MobEntityRenderer<T, SilverfishEntityModel<T>> {
	private final Identifier texture;
	private final float scale;

	public MaphaSnakeRenderer(EntityRendererFactory.Context ctx, Identifier texture, float scale) {
		super(ctx, new SilverfishEntityModel<>(ctx.getPart(EntityModelLayers.SILVERFISH)), 0.4f * scale);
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

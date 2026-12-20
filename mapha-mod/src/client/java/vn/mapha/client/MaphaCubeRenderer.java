package vn.mapha.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.SlimeEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

/** Khối END một mắt: khung khối của slime phóng to với texture riêng. */
public class MaphaCubeRenderer<T extends MobEntity> extends MobEntityRenderer<T, SlimeEntityModel<T>> {
	private final Identifier texture;
	private final float scale;

	public MaphaCubeRenderer(EntityRendererFactory.Context ctx, Identifier texture, float scale) {
		super(ctx, new SlimeEntityModel<>(ctx.getPart(EntityModelLayers.SLIME)), 0.25f * scale);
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

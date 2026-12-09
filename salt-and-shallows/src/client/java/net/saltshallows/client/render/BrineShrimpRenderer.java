package net.saltshallows.client.render;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.saltshallows.ShallowsMod;
import net.saltshallows.client.ShallowsClient;
import net.saltshallows.client.model.BrineShrimpModel;
import net.saltshallows.entity.BrineShrimpEntity;

public class BrineShrimpRenderer extends MobEntityRenderer<BrineShrimpEntity, LivingEntityRenderState, BrineShrimpModel> {
	private static final Identifier TEXTURE = ShallowsMod.id("textures/entity/brine_shrimp.png");

	public BrineShrimpRenderer(EntityRendererFactory.Context context) {
		super(context, new BrineShrimpModel(context.getPart(ShallowsClient.BRINE_SHRIMP)), 0.15F);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTexture(LivingEntityRenderState state) {
		return TEXTURE;
	}

	@Override
	protected void setupTransforms(LivingEntityRenderState state, MatrixStack matrices, float bodyYaw, float baseHeight) {
		super.setupTransforms(state, matrices, bodyYaw, baseHeight);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(6.0F * MathHelper.sin(0.7F * state.age)));
		if (!state.touchingWater) {
			matrices.translate(0.05F, 0.05F, 0.0F);
			matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0F));
		}
	}
}

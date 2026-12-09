package net.saltshallows.client.render;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.saltshallows.ShallowsMod;
import net.saltshallows.client.ShallowsClient;
import net.saltshallows.client.model.FlamingoModel;
import net.saltshallows.entity.FlamingoEntity;

public class FlamingoRenderer extends MobEntityRenderer<FlamingoEntity, FlamingoRenderState, FlamingoModel> {
	private static final Identifier PINK = ShallowsMod.id("textures/entity/flamingo/flamingo.png");
	private static final Identifier PALE = ShallowsMod.id("textures/entity/flamingo/flamingo_pale.png");

	public FlamingoRenderer(EntityRendererFactory.Context context) {
		super(context, new FlamingoModel(context.getPart(ShallowsClient.FLAMINGO)), 0.4F);
	}

	@Override
	public FlamingoRenderState createRenderState() {
		return new FlamingoRenderState();
	}

	@Override
	public void updateRenderState(FlamingoEntity entity, FlamingoRenderState state, float tickDelta) {
		super.updateRenderState(entity, state, tickDelta);
		state.pink = entity.isPink();
		state.resting = !entity.isBaby() && entity.restingTicks > 40 && !entity.isTouchingWater();
		float flap = MathHelper.lerp(tickDelta, entity.lastFlapProgress, entity.flapProgress);
		float deviation = MathHelper.lerp(tickDelta, entity.lastWingDeviation, entity.wingDeviation);
		state.flapAngle = (MathHelper.sin(flap) + 1.0F) * deviation;
	}

	@Override
	public Identifier getTexture(FlamingoRenderState state) {
		return state.pink ? PINK : PALE;
	}

	@Override
	protected void scale(FlamingoRenderState state, MatrixStack matrices) {
		if (state.baby) {
			matrices.scale(0.5F, 0.5F, 0.5F);
		}
	}
}

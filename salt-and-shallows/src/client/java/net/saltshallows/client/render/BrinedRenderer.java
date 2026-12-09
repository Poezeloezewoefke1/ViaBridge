package net.saltshallows.client.render;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ZombieBaseEntityRenderer;
import net.minecraft.client.render.entity.model.EquipmentModelData;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.ZombieEntityModel;
import net.minecraft.util.Identifier;
import net.saltshallows.ShallowsMod;
import net.saltshallows.entity.BrinedEntity;

/** Uses the vanilla zombie model; a crusted, salt-white texture while dormant. */
public class BrinedRenderer extends ZombieBaseEntityRenderer<BrinedEntity, BrinedRenderState, ZombieEntityModel<BrinedRenderState>> {
	private static final Identifier AWAKE = ShallowsMod.id("textures/entity/brined/brined.png");
	private static final Identifier DORMANT = ShallowsMod.id("textures/entity/brined/brined_dormant.png");

	public BrinedRenderer(EntityRendererFactory.Context ctx) {
		super(ctx,
			new ZombieEntityModel<>(ctx.getPart(EntityModelLayers.ZOMBIE)),
			new ZombieEntityModel<>(ctx.getPart(EntityModelLayers.ZOMBIE_BABY)),
			EquipmentModelData.mapToEntityModel(EntityModelLayers.ZOMBIE_EQUIPMENT, ctx.getEntityModels(), ZombieEntityModel::new),
			EquipmentModelData.mapToEntityModel(EntityModelLayers.ZOMBIE_BABY_EQUIPMENT, ctx.getEntityModels(), ZombieEntityModel::new));
	}

	@Override
	public BrinedRenderState createRenderState() {
		return new BrinedRenderState();
	}

	@Override
	public void updateRenderState(BrinedEntity entity, BrinedRenderState state, float tickDelta) {
		super.updateRenderState(entity, state, tickDelta);
		state.dormant = entity.isDormant();
		state.waking = entity.isWaking();
		if (state.dormant) {
			// a statue: frozen limbs, head bowed
			state.limbSwingAmplitude = 0.0F;
			state.limbSwingAnimationProgress = 0.0F;
			state.pitch = 25.0F;
			state.relativeHeadYaw = 0.0F;
			state.attacking = false;
		}
	}

	@Override
	protected boolean isShaking(BrinedRenderState state) {
		return super.isShaking(state) || state.waking;
	}

	@Override
	public Identifier getTexture(BrinedRenderState state) {
		return state.dormant ? DORMANT : AWAKE;
	}
}

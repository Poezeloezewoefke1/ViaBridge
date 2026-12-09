package net.saltshallows.client.model;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.math.MathHelper;

/** A tiny segmented shrimp with a flicking tail fan and paddling legs. */
public class BrineShrimpModel extends EntityModel<LivingEntityRenderState> {
	private final ModelPart tail;
	private final ModelPart legs;

	public BrineShrimpModel(ModelPart root) {
		super(root);
		this.tail = root.getChild("tail");
		this.legs = root.getChild("legs");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();
		root.addChild("body", ModelPartBuilder.create()
				.uv(0, 0).cuboid(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 5.0F)
				.uv(10, 7).cuboid(-1.0F, -1.0F, -5.0F, 2.0F, 0.0F, 2.0F),
			ModelTransform.origin(0.0F, 22.5F, 0.0F));
		ModelPartData tail = root.addChild("tail", ModelPartBuilder.create()
				.uv(0, 7).cuboid(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 3.0F),
			ModelTransform.origin(0.0F, 22.5F, 2.0F));
		tail.addChild("fan", ModelPartBuilder.create()
				.uv(14, 0).cuboid(-1.5F, 0.0F, 0.0F, 3.0F, 0.0F, 2.0F),
			ModelTransform.origin(0.0F, 0.0F, 3.0F));
		root.addChild("legs", ModelPartBuilder.create()
				.uv(14, 2).cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 0.0F, 4.0F),
			ModelTransform.origin(0.0F, 23.5F, 0.0F));
		return TexturedModelData.of(data, 32, 16);
	}

	@Override
	public void setAngles(LivingEntityRenderState state) {
		super.setAngles(state);
		float speed = state.touchingWater ? 1.0F : 1.8F;
		this.tail.pitch = 0.35F * MathHelper.sin(state.age * 0.9F * speed);
		this.legs.yaw = 0.25F * MathHelper.sin(state.age * 1.6F);
	}
}

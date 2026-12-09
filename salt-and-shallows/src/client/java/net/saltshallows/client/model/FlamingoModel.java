package net.saltshallows.client.model;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.util.math.MathHelper;
import net.saltshallows.client.render.FlamingoRenderState;

/** Long legs, S-necked head, folding wings. Rests on one leg when standing still. */
public class FlamingoModel extends EntityModel<FlamingoRenderState> {
	private final ModelPart neck;
	private final ModelPart head;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftLeg;
	private final ModelPart leftShin;
	private final ModelPart rightLeg;
	private final ModelPart rightShin;

	public FlamingoModel(ModelPart root) {
		super(root);
		this.neck = root.getChild("neck");
		this.head = this.neck.getChild("head");
		this.leftWing = root.getChild("left_wing");
		this.rightWing = root.getChild("right_wing");
		this.leftLeg = root.getChild("left_leg");
		this.leftShin = this.leftLeg.getChild("shin");
		this.rightLeg = root.getChild("right_leg");
		this.rightShin = this.rightLeg.getChild("shin");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();
		root.addChild("body", ModelPartBuilder.create()
				.uv(0, 0).cuboid(-3.0F, -3.0F, -5.0F, 6.0F, 5.0F, 10.0F)
				.uv(32, 0).cuboid(-2.0F, -2.5F, 5.0F, 4.0F, 2.0F, 2.0F),
			ModelTransform.origin(0.0F, 11.0F, 0.0F));
		ModelPartData neck = root.addChild("neck", ModelPartBuilder.create()
				.uv(0, 15).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F),
			ModelTransform.of(0.0F, 9.0F, -4.0F, 0.15F, 0.0F, 0.0F));
		ModelPartData head = neck.addChild("head", ModelPartBuilder.create()
				.uv(8, 15).cuboid(-1.5F, -3.0F, -3.0F, 3.0F, 3.0F, 4.0F),
			ModelTransform.origin(0.0F, -8.0F, 0.0F));
		head.addChild("beak", ModelPartBuilder.create()
				.uv(22, 15).cuboid(-1.0F, 0.0F, -3.0F, 2.0F, 2.0F, 3.0F, new Dilation(-0.1F)),
			ModelTransform.of(0.0F, -2.0F, -3.0F, 0.7F, 0.0F, 0.0F));
		root.addChild("left_wing", ModelPartBuilder.create()
				.uv(32, 4).cuboid(0.0F, 0.0F, 0.0F, 1.0F, 4.0F, 8.0F),
			ModelTransform.origin(3.0F, 8.5F, -3.0F));
		root.addChild("right_wing", ModelPartBuilder.create()
				.uv(32, 4).mirrored().cuboid(-1.0F, 0.0F, 0.0F, 1.0F, 4.0F, 8.0F),
			ModelTransform.origin(-3.0F, 8.5F, -3.0F));
		addLeg(root, "left_leg", 1.5F);
		addLeg(root, "right_leg", -1.5F);
		return TexturedModelData.of(data, 64, 32);
	}

	private static void addLeg(ModelPartData root, String name, float x) {
		ModelPartData leg = root.addChild(name, ModelPartBuilder.create()
				.uv(50, 0).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F),
			ModelTransform.origin(x, 13.0F, 1.0F));
		leg.addChild("shin", ModelPartBuilder.create()
				.uv(54, 0).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F)
				.uv(50, 7).cuboid(-1.0F, 4.0F, -2.0F, 2.0F, 1.0F, 3.0F),
			ModelTransform.origin(0.0F, 6.0F, 0.0F));
	}

	@Override
	public void setAngles(FlamingoRenderState state) {
		super.setAngles(state);
		this.neck.yaw = state.relativeHeadYaw * MathHelper.RADIANS_PER_DEGREE * 0.6F;
		this.head.pitch = state.pitch * MathHelper.RADIANS_PER_DEGREE;
		this.head.yaw = state.relativeHeadYaw * MathHelper.RADIANS_PER_DEGREE * 0.4F;

		float swing = state.limbSwingAnimationProgress * 0.6662F;
		float amp = state.limbSwingAmplitude;
		this.leftLeg.pitch = MathHelper.cos(swing) * 1.2F * amp;
		this.rightLeg.pitch = MathHelper.cos(swing + MathHelper.PI) * 1.2F * amp;
		this.leftShin.pitch = Math.max(0.0F, -MathHelper.sin(swing) * 0.8F * amp);
		this.rightShin.pitch = Math.max(0.0F, MathHelper.sin(swing) * 0.8F * amp);

		if (state.resting) {
			// tuck the left leg up under the body and sink the neck a little
			this.leftLeg.pitch = -0.35F;
			this.leftShin.pitch = 2.6F;
			this.neck.pitch += 0.25F;
			this.head.pitch -= 0.25F;
		}

		this.leftWing.roll = -state.flapAngle;
		this.rightWing.roll = state.flapAngle;
	}
}

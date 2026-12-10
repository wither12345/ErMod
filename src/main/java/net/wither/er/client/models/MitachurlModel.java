package net.wither.er.client.models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.wither.er.entity.mitachul.AbstractMitachurl;
import org.jetbrains.annotations.NotNull;

public class MitachurlModel<T extends AbstractMitachurl> extends HumanoidModel<T> {
	private static final float ROT_135 = (float) Math.toRadians(135);
	private static final float ROT_100 = (float) Math.toRadians(100);
	private static final float ROT_90 = (float) Math.toRadians(90);
	private static final float ROT_75 = (float) Math.toRadians(75);
	private static final float ROT_60 = (float) Math.toRadians(60);
	private static final float ROT_45 = (float) Math.toRadians(45);
	private static final float ROT_30 = (float) Math.toRadians(30);
	private static final float ROT_15 = (float) Math.toRadians(15);

	private final ModelPart root;
	private final ModelPart hornL;
	private final ModelPart hornR;

	public MitachurlModel(ModelPart root) {
		super(root);
		this.root = root;
		this.hornL = this.hat.getChild("hornL");
		this.hornR = this.hat.getChild("hornR");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 48).addBox(-9.0F, -2.0F, -6.0F, 18.0F, 12.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(0, 71).addBox(-4.5F, 10.0F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.5F))
		.texOffs(1, 82).addBox(-4.5F, 16.0F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, -7.0F, 0.0F));

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -14.0F, -4.5F, 12.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -7.0F, -2.0F));

		PartDefinition cube_r1 = head.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -5.0F, -1.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -14.0F, -1.0F, 0.0F, 0.0F, -0.2618F));

		PartDefinition cube_r2 = head.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -5.0F, -1.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, -14.0F, -1.0F, 0.0F, 0.0F, 0.2618F));

		PartDefinition hat = partdefinition.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 24).addBox(-6.0F, -14.0F, -4.5F, 12.0F, 12.0F, 12.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, -7.0F, 0.0F));

		PartDefinition hornL = hat.addOrReplaceChild("hornL", CubeListBuilder.create(), PartPose.offset(0.0F, -1.0F, 0.0F));

		PartDefinition cube_r3 = hornL.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(33, 72).addBox(0.0F, -5.0F, -1.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.5F, -14.0F, -8.5F, 0.0F, 0.0F, 0.2618F));

		PartDefinition cube_r4 = hornL.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(31, 71).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -11.0F, -6.0F, 0.7854F, 0.0F, 0.5236F));

		PartDefinition hornR = hat.addOrReplaceChild("hornR", CubeListBuilder.create(), PartPose.offset(-6.0F, -1.0F, 0.0F));

		PartDefinition cube_r5 = hornR.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(33, 72).addBox(0.0F, -5.0F, -1.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, -14.0F, -8.5F, 0.0F, 0.0F, -0.2618F));

		PartDefinition cube_r6 = hornR.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(31, 71).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -11.0F, -6.0F, 0.7854F, 0.0F, -0.5236F));

		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(60, 21).addBox(-13.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -7.0F, 0.0F));

		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(60, 58).addBox(9.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -7.0F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(48, 0).addBox(-3.5F, -3.0F, -3.0F, 6.0F, 16.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 11.0F, 0.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(70, 0).mirror().addBox(-3.5F, -3.0F, -3.0F, 6.0F, 16.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, 11.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
		this.rightArm.x = 0;
		this.leftArm.x = 0;
		float t = ageInTicks - entity.startTick;
		switch (entity.getAction()) {
			case DOUBLE_SLASH -> {
				animationCheck(entity, ageInTicks, entity.getAction());
				animateDoubleSlash(t);
			}
			case GRAB_SLIME -> {
				animationCheck(entity, ageInTicks, entity.getAction());
				animateGrabSlime(t);
			}
			case ENCHANT -> {
				animationCheck(entity, ageInTicks, entity.getAction());
				animateEnchant(t);
			}
			case THROW_SLIME -> {
				animationCheck(entity, ageInTicks, entity.getAction());
				animateThrowSlime(t);
			}
			case SPIN -> {
				animationCheck(entity, ageInTicks, entity.getAction());
				animateSpin(t);
			}
			case NORMAL -> {
				animationCheck(entity, ageInTicks, entity.getAction());
				this.rightArm.yRot = 0;
				this.leftArm.yRot = 0;
				// 持斧待机：主手举起大斧的预备姿势
				if (entity.getMainHandItem().isEmpty()) {
					this.rightArm.xRot = 0;
					this.leftArm.xRot = 0;
				} else {
					this.rightArm.xRot = -ROT_60;
					this.rightArm.yRot = -ROT_30;
					this.leftArm.xRot = -ROT_60;
					this.leftArm.yRot = ROT_15;
				}
				this.root.yRot = 0;
			}
		}
		this.hat.copyFrom(this.head);
	}

	/** 二连劈：蹲身举斧蓄力 → 高高跃起横向横扫 → 下落时收斧高举过头 → 落地前猛力下劈。 */
	private void animateDoubleSlash(float t) {
		if (t < 8) {
			// 前摇：双手高举大斧过顶（右手靠近斧头、左手下握柄尾），身体后仰蓄力
			float s = Math.min(1, t / 8);
			this.rightArm.xRot = lerp(0, -ROT_135, s);
			this.leftArm.xRot = lerp(0, -ROT_100, s);
			this.rightArm.yRot = -ROT_15 * s;
			this.leftArm.yRot = ROT_15 * s;
			this.body.xRot = ROT_15 * s;
		} else if (t < 14) {
			// 第一段（空中横砍）：上升途中双手从高举转为平托，斧刃朝侧面横向劈扫
			float s = (t - 8) / 6;
			this.rightArm.xRot = lerp(-ROT_135, -ROT_30, s);
			this.rightArm.yRot = lerp(ROT_15, -ROT_90, s);
			this.leftArm.xRot = lerp(-ROT_100, -ROT_30, s);
			this.leftArm.yRot = lerp(-ROT_15, ROT_45, s);
			this.body.xRot = -ROT_15 * s;
		} else if (t < 20) {
			// 下落：收斧高举过头，身体后仰，为落地前的重劈蓄足势能
			float s = (t - 14) / 6;
			this.rightArm.xRot = lerp(-ROT_30, -ROT_135, s);
			this.rightArm.yRot = lerp(-ROT_90, -ROT_15, s);
			this.leftArm.xRot = lerp(-ROT_30, -ROT_100, s);
			this.leftArm.yRot = lerp(ROT_45, ROT_15, s);
			this.body.xRot = lerp(-ROT_15, ROT_30, s);
		} else {
			// 第二段：高举的斧头随下坠的身躯向地面猛劈
			float s = (t - 20) / 12;
			this.rightArm.xRot = lerp(-ROT_135, ROT_45, s);
			this.rightArm.yRot = lerp(-ROT_15, ROT_15, s);
			this.leftArm.xRot = lerp(-ROT_100, ROT_30, s);
			this.leftArm.yRot = lerp(ROT_15, 0, s);
			this.body.xRot = lerp(ROT_30, -ROT_45, s);
		}
		this.rightArm.zRot = 0;
		this.leftArm.zRot = 0;
		this.root.yRot = 0;
	}

	/** 获取史莱姆：俯身，右手稳住大斧架在身侧，左手伸向身下抓取火史莱姆（史莱姆渲染在左手）。 */
	private void animateGrabSlime(float t) {
		float s = Math.min(1, t / 12);
		this.body.xRot = ROT_30 * s;
		// 右手保持握斧姿态，仅随俯身微微下沉
		this.rightArm.xRot = -ROT_45;
		this.rightArm.yRot = -ROT_30;
		// 左手向身下探出抓取
		this.leftArm.xRot = lerp(-ROT_30, ROT_75, s);
		this.leftArm.yRot = 0;
		this.rightArm.zRot = 0;
		this.leftArm.zRot = 0;
		// 抓取刚出手的一瞬左掌握紧
		if (t >= 8) {
			this.leftArm.zRot = -ROT_15 * (1 - (t - 8) / 4);
		}
		this.root.yRot = 0;
	}

	/** 附魔：双手托起大斧（左掌承托史莱姆，右手抓握斧柄），向斧刃灌注火元素。 */
	private void animateEnchant(float t) {
		float s = Math.min(1, t / 12);
		this.rightArm.xRot = lerp(-ROT_30, -ROT_135, s);
		this.leftArm.xRot = lerp(-ROT_15, -ROT_90, s);
		this.rightArm.yRot = -ROT_15 * s;
		this.leftArm.yRot = ROT_45 * s;
		this.rightArm.zRot = 0;
		this.leftArm.zRot = 0;
		this.body.xRot = -ROT_15 * s;
		this.body.zRot = 0;
		this.root.yRot = 0;
	}

	/** 掷出史莱姆：左手向后引臂再顺势前抛，右手始终握稳大斧架在身侧。 */
	private void animateThrowSlime(float t) {
		if (t < 6) {
			// 引臂蓄力：左臂带着史莱姆向后上方拉起
			float s = t / 6;
			this.leftArm.xRot = lerp(-ROT_60, -ROT_135, s);
			this.body.xRot = ROT_15 * s;
		} else {
			// 抛出：左臂随势前送，身体前压带动
			float s = (t - 6) / 6;
			this.leftArm.xRot = lerp(-ROT_135, ROT_45, s);
			this.body.xRot = ROT_15 - ROT_30 * Math.min(1, s);
		}
		this.rightArm.xRot = -ROT_45;
		this.rightArm.yRot = -ROT_30;
		this.leftArm.yRot = 0;
		this.rightArm.zRot = 0;
		this.leftArm.zRot = 0;
		this.root.yRot = 0;
	}

	/** 旋转攻击：双手横持大斧，整身原地旋转以斧刃横扫周身。 */
	private void animateSpin(float t) {
		float s = Math.min(1, t / 18);
		this.root.yRot = (float) (t * Math.PI * 0.22);
		// 双手横持：双臂向前平托、roll 让斧身横向，双肘微微张开，随腰身旋转形成横扫
		this.rightArm.xRot = -ROT_75;
		this.leftArm.xRot = -ROT_75;
		this.rightArm.yRot = -ROT_30;
		this.leftArm.yRot = ROT_30;
		this.rightArm.zRot = -ROT_90;
		this.leftArm.zRot = ROT_90;
		this.body.xRot = -ROT_15 * s;
	}

	private static float lerp(float a, float b, float s) {
		return a + (b - a) * Mth.clamp(s, 0.0F, 1.0F);
	}

	private static void animationCheck(AbstractMitachurl mitachurl, float ageInTicks, AbstractMitachurl.Action action) {
		if (mitachurl.startTick == 0 || mitachurl.lastAction != action) {
			mitachurl.startTick = ageInTicks;
			mitachurl.lastAction = action;
		}
	}

	@Override
	public void translateToHand(@NotNull HumanoidArm humanoidArm, @NotNull PoseStack poseStack) {
		this.root.translateAndRotate(poseStack);
		super.translateToHand(humanoidArm, poseStack);
		poseStack.translate(humanoidArm == HumanoidArm.LEFT ? 0.7 : -0.7, 1, -0.5);
	}

	@Override
	public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}
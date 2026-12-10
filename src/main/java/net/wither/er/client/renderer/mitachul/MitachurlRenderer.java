package net.wither.er.client.renderer.mitachul;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.er.ErMod;
import net.mcreator.er.client.model.ModelSlime;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.wither.er.client.model.MitachurlModel;
import net.wither.er.entity.mitachul.AbstractMitachurl;
import net.wither.er.entity.slimes.PyroSlime;
import org.jetbrains.annotations.NotNull;

/**
 * 丘丘王渲染器基类。
 *
 * <p>持有 {@link ModelSlime} 火史莱姆模型：获取史莱姆技能在「抓取／附魔」阶段会把
 * 火史莱姆渲染在右手掌中，进入投掷阶段后手已空空（此时史莱姆本体作为实体飞向目标）。
 */
public abstract class MitachurlRenderer<P extends AbstractMitachurl> extends HumanoidMobRenderer<P, MitachurlModel<P>> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "mitachurl"), "main");

    /** 火史莱姆模型（手中被抓住的史莱姆）。 */
    protected final ModelSlime<PyroSlime> slimeModel;

    public MitachurlRenderer(EntityRendererProvider.Context context) {
        super(context, new MitachurlModel<>(context.bakeLayer(LAYER_LOCATION)), 0.5F);
        this.slimeModel = new ModelSlime<>(context.bakeLayer(ModelSlime.LAYER_LOCATION));
        this.addLayer(new SlimeInHandLayer<>(this, this.slimeModel));
    }

    /** 手中史莱姆渲染层：仅「抓取史莱姆」与「附魔」动作期间显示。 */
    private static class SlimeInHandLayer<P extends AbstractMitachurl> extends RenderLayer<P, MitachurlModel<P>> {
        private static final ResourceLocation TEXTURE = ResourceLocation.parse("er:textures/entities/pyro_slime.png");

        private final ModelSlime<PyroSlime> slimeModel;

        private SlimeInHandLayer(MitachurlRenderer<P> renderer, ModelSlime<PyroSlime> slimeModel) {
            super(renderer);
            this.slimeModel = slimeModel;
        }

        @Override
        public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int light, @NotNull P entity,
                           float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            AbstractMitachurl.Action action = entity.getAction();
            if (action != AbstractMitachurl.Action.GRAB_SLIME && action != AbstractMitachurl.Action.ENCHANT) {
                return;
            }
            poseStack.pushPose();
            // 对齐到右手掌，史莱姆模型本体为 10x8x10（底边 y=24），换算后抬高到手心上方
            this.getParentModel().translateToHand(HumanoidArm.LEFT, poseStack);
            //poseStack.scale(0.32F, 0.32F, 0.32F);
            VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
            this.slimeModel.renderToBuffer(poseStack, vertexConsumer, light, LivingEntityRenderer.getOverlayCoords(entity, 0), 0xffffffff);
            poseStack.popPose();
        }
    }
}
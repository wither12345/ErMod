package net.wither.er.client.renderer.mitachul;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.er.client.model.ModelSlime;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.wither.er.entity.mitachul.MitachurlThrownSlime;
import org.jetbrains.annotations.NotNull;

public class MitachurlThrownSlimeRenderer extends EntityRenderer<MitachurlThrownSlime> {

	private static final ResourceLocation NORMAL_TEXTURE = new ResourceLocation("er", "textures/entities/pyro_slime.png");
	private static final ResourceLocation IGNITED_TEXTURE = new ResourceLocation("er", "textures/entities/pyro_slime_ignited.png");

	private final ModelPart slimeModel;

	public MitachurlThrownSlimeRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.slimeModel = context.bakeLayer(ModelSlime.LAYER_LOCATION);
	}

	@Override
	public void render(@NotNull MitachurlThrownSlime projectile, float yaw, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int light) {
		super.render(projectile, yaw, partialTicks, poseStack, bufferSource, light);
		poseStack.pushPose();
		VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutout(NORMAL_TEXTURE));
		this.slimeModel.render(poseStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY);
		if (!projectile.isExtinguished()) {
			VertexConsumer ignitedConsumer = bufferSource.getBuffer(RenderType.eyes(IGNITED_TEXTURE));
			this.slimeModel.render(poseStack, ignitedConsumer, light, OverlayTexture.NO_OVERLAY);
		}
		poseStack.popPose();
	}

	@Override
	public @NotNull ResourceLocation getTextureLocation(@NotNull MitachurlThrownSlime projectile) {
		return projectile.isExtinguished() ? NORMAL_TEXTURE : IGNITED_TEXTURE;
	}
}
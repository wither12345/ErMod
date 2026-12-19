package net.wither.er.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.er.ERClientConfig;
import net.mcreator.er.EntityHurtEvent;
import net.mcreator.er.ErMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.wither.er.elements.Element;
import net.wither.er.elements.IAuraContainerOwner;
import net.wither.er.entity.IErEntity;
import net.wither.er.shield.ErShield;
import net.wither.er.shield.RenderShield;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.List;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = {Dist.CLIENT})
public class ErRenderers {
	private static final TagKey<EntityType<?>> BYPASSES_LEVEL_DISPLAY = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "bypasses_level_display"));

	@SubscribeEvent
	public static void onEntityRender(RenderLivingEvent.Pre<? extends LivingEntity, ? extends EntityModel<?>> event) {
		LivingEntity entity = event.getEntity();
		PoseStack poseStack = event.getPoseStack();
		MultiBufferSource bufferSource = event.getMultiBufferSource();
		LivingEntityRenderer<? extends LivingEntity, ? extends EntityModel<?>> renderer = event.getRenderer();
		int light = event.getPackedLight();
		renderShield(entity, poseStack, bufferSource, light);
		renderLevel(entity, poseStack, bufferSource, renderer, light, event.getPartialTick());
		if(entity instanceof IAuraContainerOwner auraOwner)
			renderElements(auraOwner.er$getElements(), entity,poseStack,bufferSource,light);
	}

	private static void renderShield(LivingEntity entity, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
		if (entity instanceof IErEntity enti) {
			List<ErShield> shields = enti.er$getShields();
			for (ErShield shield : shields) {
				if (shield instanceof RenderShield rend) {
					poseStack.pushPose();
					poseStack.translate(0f, entity.getBbHeight() * 0, 0f);
					float scale = (float) Math.sqrt(Math.pow(entity.getBbHeight(), 2) * 2 + Math.pow(entity.getBbWidth(), 2));
					final Quaternionf cameraOrientation = Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation();

					poseStack.scale(scale, scale, scale);
					poseStack.rotateAround(cameraOrientation, 0, 0.25f, 0);
					PoseStack.Pose posestack$pose = poseStack.last();
					VertexConsumer vertexconsumer = bufferSource.getBuffer(rend.getRender());
					vertex(vertexconsumer, posestack$pose, light, 0.0F, 0, 0, 1);
					vertex(vertexconsumer, posestack$pose, light, 1.0F, 0, 1, 1);
					vertex(vertexconsumer, posestack$pose, light, 1.0F, 1, 1, 0);
					vertex(vertexconsumer, posestack$pose, light, 0.0F, 1, 0, 0);
					poseStack.popPose();
				}
			}
		}
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose p_324420_, int p_253829_, float p_253995_, int p_254031_, int p_253641_, int p_254243_) {
		consumer.addVertex(p_324420_, p_253995_ - 0.5F, (float) p_254031_ - 0.25F, 0.0F).setColor(-1).setUv((float) p_253641_, (float) p_254243_).setOverlay(OverlayTexture.NO_OVERLAY).setLight(p_253829_).setNormal(p_324420_, 0.0F, 1.0F, 0.0F);
	}

	private static void renderLevel(Entity entity, PoseStack posestack, MultiBufferSource bufferSource, LivingEntityRenderer<? extends LivingEntity, ? extends EntityModel<?>> renderer, int packedLight, float partialTick) {
		if(entity.getType().is(BYPASSES_LEVEL_DISPLAY))
			return;

		Vec3 vec3 = entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getViewYRot(partialTick));
		if (vec3 != null) {
			boolean flag = !entity.isDiscrete();
			posestack.pushPose();
			posestack.translate(vec3.x, vec3.y + 0.7, vec3.z);
			final Quaternionf cameraOrientation = Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation();
			posestack.mulPose(cameraOrientation);
			posestack.scale(0.025F, -0.025F, 0.025F);
			Matrix4f matrix4f = posestack.last().pose();
			float f = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
			int j = (int) (f * 255.0F) << 24;
			Component level = Component.literal(ERClientConfig.LEVEL_DISPLAY.get().replaceFirst("<lv>" , Integer.toString(EntityHurtEvent.getEntityLevel(entity))));
			Font font = renderer.getFont();
			float f1 = (float) (-font.width(level) / 2);
			font.drawInBatch(level, f1, 0, 553648127, false, matrix4f, bufferSource, flag ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, j, packedLight);
			if (flag) {
				font.drawInBatch(level, f1, 0, -1, false, matrix4f, bufferSource, Font.DisplayMode.NORMAL, 0, packedLight);
			}
			posestack.popPose();
		}
	}

	private static void renderElements(int elements ,Entity entity, PoseStack poseStack, MultiBufferSource bufferSource , int packedLight){
		int count = 0 ;
		int id = 1 ;

		for(int i = 0 ; i < Element.RenderId.values().length ; i ++){
			int value = (elements >> (i << 1)) & 3 ;
			if(value == 1 || value == 2){
				count ++ ;
			}
		}


		poseStack.pushPose();
		poseStack.translate(0, entity.getBbHeight() + 1, 0);
		poseStack.rotateAround(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation(), 0, 0, 0);

		int index = 0 ;
		for(Element.RenderId renderId : Element.RenderId.values()){
			int value = (elements & (3 << (index << 1))) >> (index << 1);
			if(value == 1 || value == 2){
				renderElement(renderId.getLocation(),value == 1 , poseStack ,bufferSource ,packedLight ,id ,count);
				id ++ ;
			}
			index ++ ;
		}
		poseStack.popPose();
	}

	private static void renderElement(ResourceLocation texture , boolean gauge , PoseStack poseStack, MultiBufferSource bufferSource , int packedLight , int id , int total){
		Minecraft.getInstance().getTextureManager().bindForSetup(texture);
		VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutout(texture));

		poseStack.pushPose();
		poseStack.scale(0.4F, 0.4F, 0.4F);
		poseStack.translate(id - (total + 1)/2f, 0, 0);

		Matrix4f matrix = poseStack.last().pose();

		float alpha = 1.0f;
		if (gauge) {
			float time = Minecraft.getInstance().level.getGameTime() % 1000 / 1000f;
			alpha = 0.6f + 0.2f * Mth.sin(time * (float)Math.PI * 2);
		}

		int color = (int)(alpha * 255) * (0x010101);

		vertexConsumer.addVertex(matrix, -0.5f, -0.5f, 0)
				.setColor(color)
				.setUv(0,1)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(packedLight)
				.setNormal(poseStack.last(), 0, 1, 0);

		vertexConsumer.addVertex(matrix, 0.5f, -0.5f, 0)
				.setColor(color)
				.setUv(1,1)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(packedLight)
				.setNormal(poseStack.last(), 0, 1, 0);

		vertexConsumer.addVertex(matrix, 0.5f, 0.5f, 0)
				.setColor(color)
				.setUv(1,0)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(packedLight)
				.setNormal(poseStack.last(), 0, 1, 0);

		vertexConsumer.addVertex(matrix, -0.5f, 0.5f, 0)
				.setColor(color)
				.setUv(0,0)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(packedLight)
				.setNormal(poseStack.last(), 0, 1, 0);
		poseStack.popPose();
	}
}
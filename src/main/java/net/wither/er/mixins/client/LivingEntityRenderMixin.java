package net.wither.er.mixins.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.wither.er.elements.Element;
import net.wither.er.elements.IAuraContainerOwner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRenderMixin {
    @Unique private static final ResourceLocation ER$LAYER_TEXTURE = new ResourceLocation("minecraft:textures/block/frosted_ice_0.png");

    @WrapOperation(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V"))
    public void render(EntityModel<?> instance, PoseStack stack, VertexConsumer vertexConsumer, int i, int j, float v, float v1, float v2, float v3, Operation<Void> original, LivingEntity livingEntity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer){
        original.call(instance, stack, vertexConsumer, i, j, v, v1, v2, v3);
        if((((IAuraContainerOwner) livingEntity).er$getElements() & (3 << (Element.RenderId.FROZEN.ordinal() << 1))) > 0){
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(ER$LAYER_TEXTURE));
            instance.renderToBuffer(stack, consumer, i, j, v, v1, v2, v3);
        }
    }
}

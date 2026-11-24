package net.wither.er.client.renderer.treasurehoarders;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.NotNull;

public class ThrownKnifeRenderer<T extends Entity & ItemSupplier> extends EntityRenderer<T> {
    private final ItemRenderer itemRenderer;

    public ThrownKnifeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    public void render(T entity, float rot, float dt, @NotNull PoseStack stack, @NotNull MultiBufferSource source, int l) {
        if (entity.tickCount >= 2 || !(this.entityRenderDispatcher.camera.getEntity().distanceToSqr(entity) < (double)12.25F)) {
            stack.pushPose();
            stack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(dt, entity.yRotO, entity.getYRot()) - 90.0F));
            stack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(dt, entity.xRotO, entity.getXRot())));
            stack.translate(-0.2, 0, 0);
            stack.mulPose(Axis.ZP.rotationDegrees(-45f));

            this.itemRenderer.renderStatic(entity.getItem(), ItemDisplayContext.GROUND, l, OverlayTexture.NO_OVERLAY, stack, source, entity.level(), entity.getId());
            stack.popPose();
            super.render(entity, rot, dt, stack, source, l);
        }

    }

    @SuppressWarnings("deprecation")
    public @NotNull ResourceLocation getTextureLocation(@NotNull T entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

package net.wither.er.client.renderer.mitachul;

import net.mcreator.er.ErMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.wither.er.entity.mitachul.BlazingAxeMitachurl;
import org.jetbrains.annotations.NotNull;

public class PyroAxeMitachurlRenderer extends MitachurlRenderer<BlazingAxeMitachurl> {

    private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "textures/entities/pyro_axe_mitachurl.png");

    public PyroAxeMitachurlRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull BlazingAxeMitachurl blazingAxeMitachurl) {
        return LOCATION;
    }
}
package net.wither.er.client.renderer.treasurehoarders;

import net.mcreator.er.ErMod;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.wither.er.client.models.TreasureHoardersModel;
import net.wither.er.entity.treasurehoarders.TreasureHoardersScout;
import org.jetbrains.annotations.NotNull;

public class TreasureHoardersScoutRenderer<T extends TreasureHoardersScout> extends HumanoidMobRenderer<T, TreasureHoardersModel<T>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "textures/entities/treasure_hoarders_scout.png");

    public TreasureHoardersScoutRenderer(EntityRendererProvider.Context context) {
        super(context, new TreasureHoardersModel<>(context.bakeLayer(ModelLayers.DROWNED)), 0.5f);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull TreasureHoardersScout treasureHoardersScout) {
        return TEXTURE;
    }
}

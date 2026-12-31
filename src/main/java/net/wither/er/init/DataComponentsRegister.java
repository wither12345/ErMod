package net.wither.er.init;

import com.mojang.serialization.Codec;
import net.mcreator.er.ErMod;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.wither.er.elements.AuraContainer;
import net.wither.er.item.Vision;
import net.wither.er.item.data.DelusionData;
import net.wither.er.item.data.ErFoodData;
import net.wither.er.item.data.FortunaData;
import net.wither.er.item.data.NREData;
import net.wither.er.item.data.artifactdata.ArtifactData;
import net.wither.er.item.data.artifactdata.MainAffix;
import net.wither.er.item.data.artifactdata.MinorAffix;
import net.wither.er.item.data.weapon.ForgeBlueprintData;
import net.wither.er.item.data.weapon.WeaponAttributeData;
import net.wither.er.item.data.weapon.WeaponLevelData;
import net.wither.er.item.data.weapon.WeaponRefinement;


public class DataComponentsRegister {
    public static final DeferredRegister.DataComponents REGISTRAR = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE,ErMod.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WeaponLevelData>> WEAPON_LEVEL = REGISTRAR.registerComponentType(
            "weapon_level",
            builder -> builder
                    .persistent(WeaponLevelData.CODEC)
                    .networkSynchronized(WeaponLevelData.STREAM_CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WeaponAttributeData>> WEAPON_ATTR = REGISTRAR.registerComponentType(
            "weapon_attr",
            builder -> builder
                    .persistent(WeaponAttributeData.BASIC_CODEC)
                    .networkSynchronized(WeaponAttributeData.UNIT_STREAM_CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WeaponRefinement>> WEAPON_REFINEMENT = REGISTRAR.registerComponentType(
            "weapon_refinement",
            builder -> builder
                    .persistent(WeaponRefinement.BASIC_CODEC)
                    .networkSynchronized(WeaponRefinement.STREAM_CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ForgeBlueprintData>> FORGE_BLUEPRINT = REGISTRAR.registerComponentType(
            "forge_blueprint",
            builder -> builder
                    .persistent(ForgeBlueprintData.CODEC)
                    .networkSynchronized(ForgeBlueprintData.STREAM_CODEC)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ArtifactData>> ARTIFACT = REGISTRAR.registerComponentType(
            "artifact",
            builder -> builder
                    .persistent(ArtifactData.CODEC)
                    .networkSynchronized(ArtifactData.STREAM_CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MainAffix>> ARTIFACT_MAIN = REGISTRAR.registerComponentType(
            "artifact_main",
            builder -> builder
                    .persistent(MainAffix.CODEC)
                    .networkSynchronized(MainAffix.STREAM_CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MinorAffix>> ARTIFACT_MINOR = REGISTRAR.registerComponentType(
            "artifact_minor",
            builder -> builder
                    .persistent(MinorAffix.CODEC)
                    .networkSynchronized(MinorAffix.STREAM_CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Vision.Frame>> VISION_FRAME = REGISTRAR.registerComponentType(
            "vision_frame",
            builder -> builder
                    .persistent(Vision.FRAME_CODEC)
                    .networkSynchronized(Vision.FRAME_STREAM_CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DelusionData>> DELUSION = REGISTRAR.registerComponentType(
            "delusion",
            builder -> builder
                    .persistent(DelusionData.CODEC)
                    .networkSynchronized(DelusionData.STREAM_CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> MORA_BAG = REGISTRAR.registerComponentType(
            "mora_bag",
            builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ErFoodData>> ER_FOOD = REGISTRAR.registerComponentType(
            "food",
            builder -> builder
                    .persistent(ErFoodData.CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<NREData>> NRE = REGISTRAR.registerComponentType(
            "nre",
            builder -> builder
                    .persistent(NREData.CODEC)
                    .networkSynchronized(NREData.STREAM_CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FortunaData>> FORTUNA = REGISTRAR.registerComponentType(
            "fortuna",
            builder -> builder
                    .persistent(FortunaData.CODEC)
                    .networkSynchronized(FortunaData.STREAM_CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AuraContainer>> AURA_CONTAINER = REGISTRAR.registerComponentType(
            "aura_container",
            builder -> builder
                    .persistent(AuraContainer.CODEC)
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> AURA_ELEMENTS = REGISTRAR.registerComponentType(
            "aura_elements",
            builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT)
    );
}
package net.wither.er.init;

import net.mcreator.er.init.ErModEntities;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.wither.er.entity.reaction.BloomEntity;
import net.wither.er.entity.hypostasiscube.HypostasisCube;
import net.wither.er.entity.mitachul.AbstractMitachurl;
import net.wither.er.entity.samachurl.HydroSamachurl;
import net.wither.er.entity.slimes.AnemoSlime;
import net.wither.er.entity.slimes.ElementalSlime;
import net.wither.er.entity.treasurehoarders.TreasureHoarder;
import net.wither.er.entity.whopperflower.Whopperflower;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class RegisterAttributes {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ErModEntities.BLOOM_ENTITY.get(), BloomEntity.createAttributes().build());
        event.put(ErModEntities.ELECTRO_SLIME.get(),  ElementalSlime.createAttributes().build());
        event.put(ErModEntities.GEO_SLIME.get(),  ElementalSlime.createAttributes().build());
        event.put(ErModEntities.PYRO_SLIME.get(),  ElementalSlime.createAttributes().build());
        event.put(ErModEntities.HYDRO_SLIME.get(),  ElementalSlime.createAttributes().build());
        event.put(ErModEntities.CRYO_SLIME.get(),  ElementalSlime.createAttributes().build());
        event.put(ErModEntities.DENDRO_SLIME.get(),  ElementalSlime.createAttributes().build());
        event.put(ErModEntities.ANEMO_SLIME.get(),  AnemoSlime.createAttributes().build());
        event.put(ErModEntities.PYRO_WHOPPERFLOWER.get(), Whopperflower.createAttributes().build());
        event.put(ErModEntities.CRYO_WHOPPERFLOWER.get(), Whopperflower.createAttributes().build());
        event.put(ErModEntities.ELECTRO_HYPOSTASIS_CUBE.get(), HypostasisCube.createAttributes().build());
        event.put(ErModEntities.ELECTRO_CUBE_CRYSTAL.get(), HypostasisCube.createAttributes().build());
        event.put(ErModEntities.HYDRO_SAMACHURL.get(),  HydroSamachurl.createAttributes().build());
        event.put(ErModEntities.TREASURE_HOARDERS_SCOUT.get(),  TreasureHoarder.createAttributes().build());
        event.put(ErModEntities.BLAZING_AXE_MITACHURL.get(), AbstractMitachurl.createAttributes().build());

    }
}
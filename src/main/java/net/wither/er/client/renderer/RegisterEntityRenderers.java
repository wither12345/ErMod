package net.wither.er.client.renderer;

import net.mcreator.er.init.ErModBlockEntities;
import net.mcreator.er.init.ErModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.wither.er.client.renderer.block.LinkMechanismBaseRenderer;
import net.wither.er.client.renderer.block.StorageDeviceRenderer;
import net.wither.er.client.renderer.hypostasiscube.ElectroCubeCrystalRenderer;
import net.wither.er.client.renderer.hypostasiscube.ElectroCubeProjectileRenderer;
import net.wither.er.client.renderer.hypostasiscube.ElectroHypostasisCubeRenderer;
import net.wither.er.client.renderer.mitachul.MitachurlThrownSlimeRenderer;
import net.wither.er.client.renderer.mitachul.PyroAxeMitachurlRenderer;
import net.wither.er.client.renderer.samachurl.FlowEntityRenderer;
import net.wither.er.client.renderer.samachurl.HydroSamachurlRenderer;
import net.wither.er.client.renderer.samachurl.RainCloudRenderer;
import net.wither.er.client.renderer.slime.*;
import net.wither.er.client.renderer.treasurehoarders.ThrownKnifeRenderer;
import net.wither.er.client.renderer.treasurehoarders.TreasureHoardersScoutRenderer;
import net.wither.er.client.renderer.whopperflower.*;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class RegisterEntityRenderers {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ErModEntities.ARC.get(), ArcRenderer::new);
        event.registerEntityRenderer(ErModEntities.HYPERBLOOM.get(), HyperbloomRenderer::new);
        event.registerEntityRenderer(ErModEntities.BLOOM_ENTITY.get(), BloomEntityRenderer::new);
        event.registerEntityRenderer(ErModEntities.ELECTRO_SLIME.get(), ElectroSlimeRenderer::new);
        event.registerEntityRenderer(ErModEntities.GEO_SLIME.get(), GeoSlimeRenderer::new);
        event.registerEntityRenderer(ErModEntities.PYRO_SLIME.get(), PyroSlimeRenderer::new);
        event.registerEntityRenderer(ErModEntities.HYDRO_SLIME.get(), HydroSlimeRenderer::new);
        event.registerEntityRenderer(ErModEntities.CRYO_SLIME.get(), CryoSlimeRenderer::new);
        event.registerEntityRenderer(ErModEntities.DENDRO_SLIME.get(), DendroSlimeRenderer::new);
        event.registerEntityRenderer(ErModEntities.ANEMO_SLIME.get(), AnemoSlimeRenderer::new);
        event.registerEntityRenderer(ErModEntities.ENERGY_ORB.get(), EnergyOrbRenderer::new);
        event.registerEntityRenderer(ErModEntities.LUNAR_CLOUD.get(), LunarChargedCloudRenderer::new);
        event.registerEntityRenderer(ErModEntities.LUNAR_CRYSTALLIZE.get(), LunarCrystallizeRenderer::new);
        event.registerEntityRenderer(ErModEntities.LUNAR_CRYSTALLIZE_PROJECTILE.get(), LunarCrystallizeProjectileRenderer::new);
        event.registerEntityRenderer(ErModEntities.PYRO_WHOPPERFLOWER.get(), PyroWhopperflowerRenderer::new);
        event.registerEntityRenderer(ErModEntities.PYRO_FLOWER_BALL.get(), PyroWhopperflowerBallRenderer::new);
        event.registerEntityRenderer(ErModEntities.PYRO_HOMING_ROB.get(), PyroHomingRobRenderer::new);
        event.registerEntityRenderer(ErModEntities.CRYO_WHOPPERFLOWER.get(), CryoWhopperflowerRenderer::new);
        event.registerEntityRenderer(ErModEntities.CRYO_SPIKE.get(), CryoSpikeRenderer::new);
        event.registerEntityRenderer(ErModEntities.CRYO_WHOPPERFLOWER_PROJECTILE.get(), CryoWhopperflowerProjectileRenderer::new);
        event.registerEntityRenderer(ErModEntities.LINK_MECHANISM_TELPHER.get(), LinkMechanismTelpherRenderer::new);
        event.registerEntityRenderer(ErModEntities.HEAL_ORB.get(), HealOrbRenderer::new);
        event.registerEntityRenderer(ErModEntities.SPEED_ORB.get(), SpeedOrbRenderer::new);
        event.registerEntityRenderer(ErModEntities.ENERGY_BUFF_ORB.get(), EnergyBuffOrbRenderer::new);
        event.registerEntityRenderer(ErModEntities.ELECTRO_HYPOSTASIS_CUBE.get(), ElectroHypostasisCubeRenderer::new);
        event.registerEntityRenderer(ErModEntities.ELECTRO_CUBE_PROJECTILE.get(), ElectroCubeProjectileRenderer::new);
        event.registerEntityRenderer(ErModEntities.ELECTRO_CUBE_CRYSTAL.get(), ElectroCubeCrystalRenderer::new);
        event.registerEntityRenderer(ErModEntities.HYDRO_SAMACHURL.get(), HydroSamachurlRenderer::new);
        event.registerEntityRenderer(ErModEntities.RAIN_CLOUD.get(), RainCloudRenderer::new);
        event.registerEntityRenderer(ErModEntities.FLOW_ENTITY.get(), FlowEntityRenderer::new);
        event.registerEntityRenderer(ErModEntities.TREASURE_HOARDERS_SCOUT.get(), TreasureHoardersScoutRenderer::new);
        event.registerEntityRenderer(ErModEntities.THROWN_KNIFE.get(), ThrownKnifeRenderer::new);
        event.registerEntityRenderer(ErModEntities.BLAZING_AXE_MITACHURL.get(), PyroAxeMitachurlRenderer::new);
        event.registerEntityRenderer(ErModEntities.MITACHURL_THROWN_SLIME.get(), MitachurlThrownSlimeRenderer::new);



        event.registerBlockEntityRenderer(ErModBlockEntities.LINK_MECHANISM_ENTITY.get(), LinkMechanismBaseRenderer::new);
        event.registerBlockEntityRenderer(ErModBlockEntities.STORAGE_DEVICE.get(), StorageDeviceRenderer::new);
    }
}
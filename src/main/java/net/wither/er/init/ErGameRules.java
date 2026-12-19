package net.wither.er.init;

import net.mcreator.er.ErMod;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.PacketDistributor;
import net.wither.er.network.ErSyncGameRule;

@Mod.EventBusSubscriber(modid = ErMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ErGameRules {
    public static GameRules.Key<GameRules.IntegerValue> LEVEL_SCALING;
    public static GameRules.Key<GameRules.BooleanValue> STAMINA_CONSUMABLE;
    public static GameRules.Key<GameRules.BooleanValue> RUNNING_STAMINA_CONSUMABLE;

    @SubscribeEvent
    public static void registerGameRules(FMLCommonSetupEvent event) {
        LEVEL_SCALING = GameRules.register("levelScaling", GameRules.Category.MOBS, GameRules.IntegerValue.create(32));
        STAMINA_CONSUMABLE = GameRules.register("staminaConsumable", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true, (server, value) -> {
            ErMod.PACKET_HANDLER.send(PacketDistributor.ALL.noArg(), new ErSyncGameRule(value.get() ? 0b1100 : 0b0100));
            ErSyncGameRule.update(value.get() ? 0b1100 : 0b0100);
        }));
        RUNNING_STAMINA_CONSUMABLE = GameRules.register("runningStaminaConsumable", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true, (server, value) -> {
            ErMod.PACKET_HANDLER.send(PacketDistributor.ALL.noArg(), new ErSyncGameRule(value.get() ? 0b0011 : 0b0001));
            ErSyncGameRule.update(value.get() ? 0b0011 : 0b0001);
        }));
    }
}
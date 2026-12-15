package net.wither.er.init;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.wither.er.network.ErSyncGameRule;

@EventBusSubscriber
public class ErGameRules {
    public static GameRules.Key<GameRules.IntegerValue> LEVEL_SCALING;
    public static GameRules.Key<GameRules.BooleanValue> STAMINA_CONSUMABLE;
    public static GameRules.Key<GameRules.BooleanValue> RUNNING_STAMINA_CONSUMABLE;

    @SubscribeEvent
    public static void registerGameRules(FMLCommonSetupEvent event) {
        LEVEL_SCALING = GameRules.register("level_scaling", GameRules.Category.MOBS, GameRules.IntegerValue.create(32));
        STAMINA_CONSUMABLE = GameRules.register("staminaConsumable", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true, (server, value) -> {
            for(ServerPlayer serverplayer : server.getPlayerList().getPlayers()) {
                serverplayer.connection.send(new ErSyncGameRule(value.get() ? 0b1100 : 0b0100));
            }
            ErSyncGameRule.update(value.get() ? 0b1100 : 0b0100);
        }));
        RUNNING_STAMINA_CONSUMABLE = GameRules.register("runningStaminaConsumable", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true, (server, value) -> {
            for(ServerPlayer serverplayer : server.getPlayerList().getPlayers()) {
                serverplayer.connection.send(new ErSyncGameRule(value.get() ? 0b0011 : 0b0001));
            }
            ErSyncGameRule.update(value.get() ? 0b0011 : 0b0001);
        }));

    }
}

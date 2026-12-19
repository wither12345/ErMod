package net.wither.er.network;

import net.mcreator.er.ErMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = ErMod.MODID)
public class VariableHandlers {
    private static final int SYNC_DELAY_TICKS = 10;
    private static final Map<ServerPlayer, Integer> PENDING_SYNC = new HashMap<>();

    public static void scheduleSync(ServerPlayer player) {
        PENDING_SYNC.put(player, SYNC_DELAY_TICKS);
    }

    @SubscribeEvent
    public static void onPlayerLoggedInSyncPlayerVariables(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) scheduleSync(player);
    }

    @SubscribeEvent
    public static void onPlayerRespawnedSyncPlayerVariables(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) scheduleSync(player);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimensionSyncPlayerVariables(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) scheduleSync(player);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (PENDING_SYNC.isEmpty()) return;
        PENDING_SYNC.entrySet().removeIf(entry -> {
            int remaining = entry.getValue() - 1;
            if (remaining > 0) {
                entry.setValue(remaining);
                return false;
            }
            ServerPlayer player = entry.getKey();
            if (player.isAlive() && !player.hasDisconnected())
                syncVariables(player);
            return true;
        });
    }

    private static void syncVariables(ServerPlayer player) {
        player.getCapability(ErItemVariables.PLAYER_VARIABLES).ifPresent(capability -> capability.syncToClient(player));
        player.getCapability(ErCombatVariables.PLAYER_VARIABLES).ifPresent(capability -> capability.syncPlayerVariables(player));
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        event.getOriginal().revive();
        event.getOriginal().getCapability(ErItemVariables.PLAYER_VARIABLES).ifPresent(original -> {
            event.getEntity().getCapability(ErItemVariables.PLAYER_VARIABLES).ifPresent(clone -> {
                clone.Stella_Fortuna = original.Stella_Fortuna;
                clone.Vision = original.Vision;
            });
        });
    }
}
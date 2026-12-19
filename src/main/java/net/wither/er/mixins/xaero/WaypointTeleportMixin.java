package net.wither.er.mixins.xaero;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.network.PacketDistributor;
import net.wither.er.network.LeyLineLeapData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.waypoint.WaypointTeleport;
import xaero.hud.minimap.world.MinimapWorld;

@Pseudo
@Mixin(WaypointTeleport.class)
public class WaypointTeleportMixin {

    @SuppressWarnings("ConstantConditions")
    @Inject(method = "teleportToWaypoint(Lxaero/common/minimap/waypoints/Waypoint;Lxaero/hud/minimap/world/MinimapWorld;Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At(value = "INVOKE", target = "Lxaero/hud/minimap/world/container/MinimapWorldContainer;getRoot()Lxaero/hud/minimap/world/container/MinimapWorldRootContainer;"), cancellable = true)
    public void teleportToWaypoint(Waypoint waypoint, MinimapWorld world, Screen screen, boolean respectHiddenCoords, CallbackInfo ci) {
        int x = waypoint.getX(), y = waypoint.getY(), z = waypoint.getZ();
        if (Minecraft.getInstance().player.getPermissionLevel() < 1) {
            PacketDistributor.sendToServer(new LeyLineLeapData(x, y, z));
            ci.cancel();
        }

    }
}

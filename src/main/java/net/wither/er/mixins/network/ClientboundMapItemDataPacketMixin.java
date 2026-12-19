package net.wither.er.mixins.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.wither.er.item.data.IMapItemSavedData;
import net.wither.er.item.data.MapWaypoint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(ClientboundMapItemDataPacket.class)
public class ClientboundMapItemDataPacketMixin implements IMapItemSavedData {
    @Unique
    private final ArrayList<MapWaypoint> er$wayPoints = new ArrayList<>();

    @Override
    public List<MapWaypoint> er$getWayPoints() {
        return er$wayPoints;
    }

    @Override
    public void er$addWayPoint(MapWaypoint waypoint) {
        er$wayPoints.add(waypoint);
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void er$writeWayPoints(FriendlyByteBuf buffer, CallbackInfo ci) {
        buffer.writeVarInt(er$wayPoints.size());
        for (MapWaypoint waypoint : er$wayPoints) {
            buffer.writeBoolean(waypoint.isStatue());
            buffer.writeBlockPos(waypoint.pos());
        }
    }

    @Inject(method = "<init>(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At("TAIL"))
    private void er$readWayPoints(FriendlyByteBuf buffer, CallbackInfo ci) {
        int size = buffer.readVarInt();
        for (int i = 0; i < size; i++) {
            boolean isStatue = buffer.readBoolean();
            BlockPos pos = buffer.readBlockPos();
            er$wayPoints.add(new MapWaypoint(isStatue, pos));
        }
    }

    @Inject(method = "applyToMap", at = @At("TAIL"))
    private void er$applyWayPoints(MapItemSavedData mapData, CallbackInfo ci) {
        IMapItemSavedData target = (IMapItemSavedData) mapData;
        target.er$getWayPoints().clear();
        for (MapWaypoint waypoint : er$wayPoints) {
            target.er$addWayPoint(waypoint);
        }
    }
}
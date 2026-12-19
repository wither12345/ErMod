package net.wither.er.mixins.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.wither.er.item.data.IMapItemSavedData;
import net.wither.er.item.data.MapWaypoint;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(ClientboundMapItemDataPacket.class)
public class ClientboundMapItemDataPacketMixin implements IMapItemSavedData {
    @Mutable @Shadow @Final
    public static StreamCodec<RegistryFriendlyByteBuf, ClientboundMapItemDataPacket> STREAM_CODEC;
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

    @Inject(
            method = "<clinit>",
            at = @At("TAIL")
    )
    private static void er$redirectStreamCodec(CallbackInfo ci) {
        StreamCodec<RegistryFriendlyByteBuf, ClientboundMapItemDataPacket> original = STREAM_CODEC;
        STREAM_CODEC = new StreamCodec<>() {
            @Override
            public @NotNull ClientboundMapItemDataPacket decode(@NotNull RegistryFriendlyByteBuf buf) {
                ClientboundMapItemDataPacket packet = original.decode(buf);
                List<MapWaypoint> waypoints = ((IMapItemSavedData) (Object) packet).er$getWayPoints();
                int size = buf.readVarInt();
                for (int i = 0; i < size; i++) {
                    waypoints.add(new MapWaypoint(buf.readBoolean(), buf.readBlockPos()));
                }
                return packet;
            }

            @Override
            public void encode(@NotNull RegistryFriendlyByteBuf buf, @NotNull ClientboundMapItemDataPacket packet) {
                original.encode(buf, packet);
                List<MapWaypoint> waypoints = ((IMapItemSavedData) (Object) packet).er$getWayPoints();
                buf.writeVarInt(waypoints.size());
                for (MapWaypoint waypoint : waypoints) {
                    buf.writeBoolean(waypoint.isStatue());
                    buf.writeBlockPos(waypoint.pos());
                }
            }
        };
    }

    @Inject(method = "applyToMap", at = @At("TAIL"))
    private void er$applyWayPoints(MapItemSavedData mapData, CallbackInfo ci) {
        IMapItemSavedData target = (IMapItemSavedData) mapData;
        target.er$getWayPoints().clear();
        target.er$getWayPoints().addAll(er$wayPoints);
    }
}
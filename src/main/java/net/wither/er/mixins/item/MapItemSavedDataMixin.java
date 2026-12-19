package net.wither.er.mixins.item;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.wither.er.item.data.IMapItemSavedData;
import net.wither.er.item.data.MapWaypoint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(MapItemSavedData.class)
public abstract class MapItemSavedDataMixin implements IMapItemSavedData {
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

    @Inject(method = "load", at = @At("RETURN"))
    private static void loadWayPoints(CompoundTag compoundTag, HolderLookup.Provider provider, CallbackInfoReturnable<MapItemSavedData> cir) {
        MapItemSavedData mapitemsaveddata = cir.getReturnValue();
        if (compoundTag.contains("waypoints", ListTag.TAG_LIST)) {
            ListTag listtag = compoundTag.getList("waypoints", ListTag.TAG_COMPOUND);
            listtag.forEach(tag -> {
                ((IMapItemSavedData)mapitemsaveddata).er$addWayPoint(MapWaypoint.load((CompoundTag) tag));
            });
        }
    }

    @Inject(method = "save", at = @At("TAIL"))
    private void saveWayPoints(CompoundTag compoundTag, HolderLookup.Provider provider, CallbackInfoReturnable<CompoundTag> cir) {
        ListTag listtag = new ListTag();
        for (MapWaypoint waypoint : er$wayPoints) {
            listtag.add(waypoint.save());
        }
        compoundTag.put("waypoints", listtag);
    }

    @Inject(method = "getUpdatePacket", at = @At("RETURN"))
    private void attachWayPoints(MapId mapId, Player player, CallbackInfoReturnable<Packet<?>> cir) {
        Packet<?> packet = cir.getReturnValue();
        if (packet instanceof IMapItemSavedData target && !er$wayPoints.isEmpty()) {
            for (MapWaypoint waypoint : er$wayPoints) {
                target.er$addWayPoint(waypoint);
            }
        }
    }
}
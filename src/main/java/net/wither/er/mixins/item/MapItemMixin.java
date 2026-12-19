package net.wither.er.mixins.item;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.mcreator.er.init.ErModBlocks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.wither.er.item.data.IMapItemSavedData;
import net.wither.er.item.data.MapWaypoint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Iterator;

@Mixin(MapItem.class)
public class MapItemMixin {
    @WrapOperation(method = "inventoryTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/MapItem;update(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;)V"))
    private void inventoryTick(MapItem instance, Level level, Entity entity, MapItemSavedData savedData, Operation<Void> original) {
        original.call(instance, level, entity, savedData);
        Iterator<MapWaypoint> iterator = ((IMapItemSavedData) savedData).er$getWayPoints().iterator();
        while(iterator.hasNext()) {
            MapWaypoint mapWaypoint = iterator.next();
            BlockState state = level.getBlockState(mapWaypoint.pos());
            if(state.is(ErModBlocks.TELEPORT_WAYPOINT.get()) || state.is(ErModBlocks.STATUEOF_THE_SEVEN_CORE.get()))
                continue;
            iterator.remove();
            savedData.setDirty();
        }

    }
}

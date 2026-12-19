package net.mcreator.er.item;

import net.mcreator.er.init.ErModBlocks;
import net.mcreator.er.init.ErModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.network.PacketDistributor;
import net.wither.er.item.data.IMapItemSavedData;
import net.wither.er.item.data.MapWaypoint;
import net.wither.er.network.LeyLineWaypointActivated;
import net.wither.er.world.inventory.LeyLineMapGuiMenu;
import org.jetbrains.annotations.NotNull;

public class LeyLineMapItem extends MapItem {
	public LeyLineMapItem() {
		super(new Item.Properties().component(DataComponents.MAP_COLOR, MapItemColor.DEFAULT).component(DataComponents.MAP_DECORATIONS, MapDecorations.EMPTY));
	}

	private static MapId createNewSavedData(Level p_151121_, int p_151122_, int p_151123_, int p_151124_, boolean p_151125_, boolean p_151126_, ResourceKey<Level> p_151127_) {
		MapItemSavedData mapitemsaveddata = MapItemSavedData.createFresh((double) p_151122_, (double) p_151123_, (byte) p_151124_, p_151125_, p_151126_, p_151127_);
		MapId mapid = p_151121_.getFreeMapId();
		p_151121_.setMapData(mapid, mapitemsaveddata);
		return mapid;
	}

	public static ItemStack create(Level p_42887_, int p_42888_, int p_42889_, byte p_42890_, boolean p_42891_, boolean p_42892_) {
		ItemStack itemstack = new ItemStack(ErModItems.LEY_LINE_MAP.get());
		MapId mapid = createNewSavedData(p_42887_, p_42888_, p_42889_, p_42890_, p_42891_, p_42892_, p_42887_.dimension());
		itemstack.set(DataComponents.MAP_ID, mapid);
		return itemstack;
	}

	@Override
	public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
		super.useOn(context);
		BlockPos locate = context.getClickedPos();
		if (context.getLevel().getBlockState(locate).getBlock() == ErModBlocks.TELEPORT_WAYPOINT.get())
			putWaypoint(context.getItemInHand(), context.getLevel(), locate, false, context.getPlayer());
		return InteractionResult.SUCCESS;
	}

	@Override
	public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
		ItemStack itemstack = player.getItemInHand(hand);
		MapItemSavedData mapData = MapItem.getSavedData(itemstack, level);
		if (player instanceof ServerPlayer serverPlayer && mapData != null && mapData.dimension == level.dimension()) {
            serverPlayer.openMenu(new MenuProvider() {
				@Override
				public @NotNull Component getDisplayName() {
					return Component.literal("LeyLineMapGui");
				}

				@Override
				public boolean shouldTriggerClientSideContainerClosingOnOpen() {
					return false;
				}

				@Override
				public AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory, @NotNull Player player) {
					return new LeyLineMapGuiMenu(id, inventory);
				}
			});
			return InteractionResultHolder.consume(itemstack);
		}
		return InteractionResultHolder.fail(itemstack);
	}

	private static MapItemSavedData getMapData(ItemStack map, Level level) {
		MapId mapid = map.get(DataComponents.MAP_ID);
		return getSavedData(mapid, level);
	}

	public static void putWaypoint(ItemStack map, Level level, BlockPos pos, boolean type, Player player) {
		//0 teleport 1 statue
		if (map.getItem() instanceof LeyLineMapItem) {
			MapItemSavedData data = getMapData(map, level);
			if (data.dimension != level.dimension())
				return;
			int range = 64 << data.scale;
			if (pos.getX() <= data.centerX - range || pos.getX() >= data.centerX + range || pos.getZ() <= data.centerZ - range || pos.getZ() >= data.centerZ + range)
				return;
			((IMapItemSavedData)data).er$addWayPoint(new MapWaypoint(type, pos));
			if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer)
				PacketDistributor.sendToPlayer(serverPlayer, new LeyLineWaypointActivated(pos, type ? 2 : 1));
		}
	}
}
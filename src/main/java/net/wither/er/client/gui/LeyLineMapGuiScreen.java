package net.wither.er.client.gui;

import net.mcreator.er.item.LeyLineMapItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.network.PacketDistributor;
import net.wither.er.item.data.IMapItemSavedData;
import net.wither.er.item.data.MapWaypoint;
import net.wither.er.network.LeyLineLeapData;
import net.wither.er.world.inventory.LeyLineMapGuiMenu;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class LeyLineMapGuiScreen extends AbstractContainerScreen<LeyLineMapGuiMenu> {
    private final Level world;
	private final ItemStack mapItem;

	public LeyLineMapGuiScreen(LeyLineMapGuiMenu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.mapItem = container.mapItem;
		this.imageWidth = 176;
		this.imageHeight = 166;
	}

	private static final ResourceLocation texture = ResourceLocation.parse("er:textures/screens/ley_line_map_gui.png");
	private static final ResourceLocation STATUE = ResourceLocation.parse("er:textures/screens/map_statue_of_the_seven.png");
	private static final ResourceLocation WAYPOINT = ResourceLocation.parse("er:textures/screens/map_teleport_waypoint.png");
	private static final ResourceLocation STATUE_HOLD = ResourceLocation.parse("er:textures/screens/map_statue_of_the_seven_hold.png");
	private static final ResourceLocation WAYPOINT_HOLD = ResourceLocation.parse("er:textures/screens/map_teleport_waypoint_hold.png");

	@Override
	public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		this.renderBackground(guiGraphics, mouseX, mouseY, partialTicks);
		super.render(guiGraphics, mouseX, mouseY, partialTicks);
		this.renderTooltip(guiGraphics, mouseX, mouseY);
	}

	@Override
	@SuppressWarnings("ConstantConditions")
	protected void renderBg(@NotNull GuiGraphics guiGraphics, float partialTicks, int gx, int gy) {
        if (mapItem.getItem() instanceof LeyLineMapItem) {
			MapId mapid = mapItem.get(DataComponents.MAP_ID);
			MapItemSavedData mapitemsaveddata;
			if (mapid != null) {
				mapitemsaveddata = MapItem.getSavedData(mapid, this.minecraft.level);
			} else {
				mapitemsaveddata = null;
			}
			this.renderMap(guiGraphics, mapid, mapitemsaveddata, this.leftPos, this.topPos);
		}
	}

	@Override
	@SuppressWarnings("ConstantConditions")
	public boolean keyPressed(int key, int b, int c) {
		if (key == 256) {
			this.minecraft.player.closeContainer();
			return true;
		}
		return super.keyPressed(key, b, c);
	}

	@Override
	@SuppressWarnings("ConstantConditions")
	protected void renderLabels(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
	}

	@Override
	public void init() {
		super.init();
		CompoundTag tag = mapItem.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
		MapItemSavedData data = MapItem.getSavedData(mapItem, world);
		if(data == null) return;
		for (MapWaypoint waypoint : ((IMapItemSavedData)data).er$getWayPoints()) {
			int scale = 1 << data.scale;
			int posX = (waypoint.pos().getX() - tag.getInt("centerX")) * 3 / 2;
			int posZ = (waypoint.pos().getZ() - tag.getInt("centerZ")) * 3 / 2;
			ResourceLocation normalLocation = waypoint.isStatue() ? STATUE : WAYPOINT;
			ResourceLocation holdLocation = waypoint.isStatue() ? STATUE_HOLD : WAYPOINT_HOLD;
			ImageButton button = new ImageButton(this.leftPos + posX / scale + 88, this.topPos + posZ / scale + 84, 16, 16,
					new WidgetSprites(normalLocation, holdLocation), e -> {
						PacketDistributor.sendToServer(new LeyLineLeapData(waypoint.pos()));
					}) {
				@Override
				public void renderWidget(GuiGraphics guiGraphics, int x, int y, float partialTicks) {
					guiGraphics.pose().pushPose();
					guiGraphics.pose().translate(0.0F, 0.0F, 1.0F);
					guiGraphics.blit(sprites.get(isActive(), isHoveredOrFocused()), getX(), getY(), 0, 0, width, height, width, height);
					guiGraphics.pose().popPose();
				}
			};
			this.addRenderableWidget(button);
		}
	}

	@SuppressWarnings("ConstantConditions")
	private void renderMap(GuiGraphics graphics, @Nullable MapId id, @Nullable MapItemSavedData data, int x, int y) {
		if (id != null && data != null) {
			graphics.pose().pushPose();
			graphics.pose().translate((float) x, (float) y, 1.0F);
			graphics.pose().scale(1.5f, 1.5f, 1.0F);
			this.minecraft.gameRenderer.getMapRenderer().render(graphics.pose(), graphics.bufferSource(), id, data, true, 15728880);
			//graphics.flush();
			graphics.pose().popPose();
		}
	}
}
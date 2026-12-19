package net.wither.er.client.gui;

import net.mcreator.er.ErMod;
import net.mcreator.er.item.LeyLineMapItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.wither.er.item.data.IMapItemSavedData;
import net.wither.er.item.data.MapWaypoint;
import net.wither.er.network.LeyLineLeapData;
import net.wither.er.world.inventory.LeyLineMapGuiMenu;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class LeyLineMapGuiScreen extends AbstractContainerScreen<LeyLineMapGuiMenu> {
	private final Level world;
	private final ItemStack mapItem;
    private static final ResourceLocation STATUE = new ResourceLocation("er:textures/screens/map_statue_of_the_seven.png");
	private static final ResourceLocation WAYPOINT = new ResourceLocation("er:textures/screens/map_teleport_waypoint.png");

	public LeyLineMapGuiScreen(LeyLineMapGuiMenu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.mapItem = container.mapItem;
		this.imageWidth = 176;
		this.imageHeight = 166;
    }

    @Override
	public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		this.renderBackground(guiGraphics);
		super.render(guiGraphics, mouseX, mouseY, partialTicks);
		//this.renderTooltip(guiGraphics, mouseX, mouseY);
	}

	@Override
	@SuppressWarnings("ConstantConditions")
	protected void renderBg(@NotNull GuiGraphics guiGraphics, float partialTicks, int gx, int gy) {
		if (mapItem.getItem() instanceof LeyLineMapItem) {
			Integer mapid = MapItem.getMapId(mapItem);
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
	protected void renderLabels(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
	}

	@Override
	public void init() {
		super.init();
		CompoundTag tag = mapItem.getOrCreateTag();
		MapItemSavedData data = MapItem.getSavedData(mapItem, world);
		if(data == null) return;
		for (MapWaypoint waypoint : ((IMapItemSavedData)data).er$getWayPoints()) {
			int scale = 1 << data.scale;
			int posX = (waypoint.pos().getX() - tag.getInt("centerX")) * 3 / 2;
			int posZ = (waypoint.pos().getZ() - tag.getInt("centerZ")) * 3 / 2;
			ResourceLocation normalLocation = waypoint.isStatue() ? STATUE : WAYPOINT;
			WaypointButton button  = new WaypointButton(this.leftPos + posX / scale + 88, this.topPos + posZ / scale + 84, 0, 0, 16, normalLocation, 16, 32, e -> {
				ErMod.PACKET_HANDLER.sendToServer(new LeyLineLeapData(waypoint.pos()));
			});
			this.addRenderableWidget(button);
		}
	}

	private void renderMap(GuiGraphics graphics, int id, @Nullable MapItemSavedData data, int x, int y) {
		if (data != null) {
			graphics.pose().pushPose();
			graphics.pose().translate((float) x, (float) y, 1.0F);
			graphics.pose().scale(1.5f, 1.5f, 1.0F);
            if (this.minecraft != null) {
                this.minecraft.gameRenderer.getMapRenderer().render(graphics.pose(), graphics.bufferSource(), id, data, true, 15728880);
				//graphics.bufferSource().endBatch();
			}
			graphics.pose().popPose();
		}
	}

	private static class WaypointButton extends ImageButton {
		public WaypointButton(int x, int y, int u, int v, int vDiff, ResourceLocation texture, int texW, int texH, OnPress onPress) {
			super(x, y, 16, 16, u, v, vDiff, texture, texW, texH, onPress);
		}

		@Override
		public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
			int v = this.yTexStart + (this.isHoveredOrFocused() ? this.yDiffTex : 0);
			guiGraphics.blit(this.resourceLocation, this.getX(), this.getY(), 100, this.xTexStart, v, this.width, this.height, this.textureWidth, this.textureHeight);
		}
	}
}
package net.wither.er.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.network.PacketDistributor;
import net.wither.er.entity.outcrop.OutcropWave;
import net.wither.er.network.PreviewBlossomData;
import net.wither.er.network.StartBlossom;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class PreviewBlossomMenuScreen extends Screen {

    public static final int VISIBLE_ROWS = 4;
    public static final int SLOTS_PER_ROW = 9;
    public static final int SLOT_SIZE = 18;
    public static final int TOP_PADDING = 10;
    public static final int ROW_SPACING = 30;
    public static final int ITEM_COL_X = 16;

    private static final int TEXTURE_WIDTH = 195;
    private static final int TEXTURE_HEIGHT = 136;

    private static final ResourceLocation BACKGROUND = ResourceLocation.parse("er:textures/screens/preview_blossom.png");
    private static final ResourceLocation SLOT_BACKGROUND = ResourceLocation.parse("er:textures/screens/slot.png");

    private final List<OutcropWave> waves;
    private final List<List<ItemStack>> rowsData = new ArrayList<>();
    private final List<List<List<FormattedCharSequence>>> rowTooltips = new ArrayList<>();
    private final int boundEntityId;
    private int scrollRow = 0;
    private int leftPos;
    private int topPos;
    private Button startButton;

    public PreviewBlossomMenuScreen(int boundEntityId, List<OutcropWave> waves) {
        super(Component.empty());
        this.boundEntityId = boundEntityId;
        this.waves = new ArrayList<>(waves);
        rebuildRows();
    }

    public int getBoundEntityId() {
        return boundEntityId;
    }

    public void updateContent(List<OutcropWave> newWaves) {
        this.waves.clear();
        this.waves.addAll(newWaves);
        this.scrollRow = 0;
        rebuildRows();
    }

    public static void handlePreviewPacket(PreviewBlossomData data) {
        Minecraft minecraft = Minecraft.getInstance();
        Player localPlayer = minecraft.player;
        if (localPlayer == null)
            return;
        if (localPlayer.getId() == data.triggerPlayerId()) {
            minecraft.setScreen(new PreviewBlossomMenuScreen(data.entityId(), data.waves()));
        } else {
            Screen currentScreen = minecraft.screen;
            if (currentScreen instanceof PreviewBlossomMenuScreen blossomScreen && blossomScreen.getBoundEntityId() == data.entityId()) {
                blossomScreen.updateContent(data.waves());
            }
        }
    }

    private void rebuildRows() {
        rowsData.clear();
        rowTooltips.clear();
        for (OutcropWave wave : waves) {
            List<ItemStack> row = new ArrayList<>();
            List<List<FormattedCharSequence>> tooltips = new ArrayList<>();

            for (OutcropWave.EntityWithModifier pool : wave.pools()) {
                SpawnEggItem egg = SpawnEggItem.byId(pool.type());
                List<FormattedCharSequence> sequences = new ArrayList<>();
                if (egg != null) {
                    row.add(new ItemStack(egg, pool.count()));
                    sequences.add(Component.translatable(pool.type().getDescriptionId()).getVisualOrderText());
                    CompoundTag tag = pool.tag();
                    if(tag.contains("HandItems"))
                        putListItems(tag.getList("HandItems", 10), sequences);
                    if(tag.contains("ArmorItems"))
                        putListItems(tag.getList("ArmorItems", 10), sequences);
                    if(pool.type() == EntityType.CREEPER)
                        putCreeperInfo(tag, sequences);
                }
                tooltips.add(sequences);
            }
            rowsData.add(row);
            rowTooltips.add(tooltips);
        }
        int max = Math.max(0, rowsData.size() - VISIBLE_ROWS);
        if (scrollRow > max) {
            scrollRow = max;
        }
    }

    public static void putListItems(ListTag listTag, List<FormattedCharSequence> sequences){
        listTag.forEach(tag -> {
            if(!(tag instanceof CompoundTag compoundTag) || !(compoundTag.contains("id"))) return;
            BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(compoundTag.getString("id"))).ifPresent(item ->
                    sequences.add(Component.literal("-").append(Component.translatable(item.getDescriptionId())).getVisualOrderText()));
        });
    }

    public static void putCreeperInfo(CompoundTag tag, List<FormattedCharSequence> sequences){
        if(tag.contains("powered") && tag.getBoolean("powered"))
            sequences.add(Component.literal("-")
                    .append(Component.translatable("er.lore.creeper_powered"))
                    .withStyle(ChatFormatting.AQUA)
                    .getVisualOrderText());
        if(tag.contains("ExplosionRadius"))
            sequences.add(Component.literal("-")
                    .append(Component.translatable("er.lore.creeper_radius", tag.getInt("ExplosionRadius")))
                    .withStyle(ChatFormatting.DARK_RED)
                    .getVisualOrderText());
        if(tag.contains("Fuse"))
            sequences.add(Component.literal("-")
                    .append(Component.translatable("er.lore.creeper_fuse", tag.getInt("Fuse") / 20f))
                    .withStyle(ChatFormatting.DARK_RED)
                    .getVisualOrderText());
        if(tag.contains("explosionCount"))
            sequences.add(Component.literal("-")
                    .append(Component.translatable("er.lore.creeper_explosion_count", tag.getInt("explosionCount")))
                    .withStyle(ChatFormatting.DARK_RED)
                    .getVisualOrderText());
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = (this.width - TEXTURE_WIDTH) / 2;
        this.topPos = (this.height - TEXTURE_HEIGHT) / 2;
        int buttonWidth = Math.max(80, this.font.width(Component.translatable("er.lore.start")) + 16);
        this.startButton = this.addRenderableWidget(Button.builder(Component.translatable("er.lore.start"), button -> {
            PacketDistributor.sendToServer(new StartBlossom(this.boundEntityId));
            this.onClose();
        }).bounds(this.width / 2 - buttonWidth / 2, this.topPos + TEXTURE_HEIGHT + 8, buttonWidth, 20).build());
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTicks);
        this.renderContent(guiGraphics);
        if (this.startButton != null) {
            this.startButton.render(guiGraphics, mouseX, mouseY, partialTicks);
        }
        List<FormattedCharSequence> tooltip = getHoveredTooltip(mouseX, mouseY);
        if (tooltip != null) {
            guiGraphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
        }
    }

    private List<FormattedCharSequence> getHoveredTooltip(int mouseX, int mouseY) {
        for (int r = 0; r < VISIBLE_ROWS; r++) {
            int rowIndex = scrollRow + r;
            if (rowIndex >= rowTooltips.size()) {
                break;
            }
            int y = topPos + TOP_PADDING + r * ROW_SPACING;
            List<List<FormattedCharSequence>> tooltips = rowTooltips.get(rowIndex);

            for (int c = 0; c < tooltips.size() && c < SLOTS_PER_ROW; c++) {
                int x = leftPos + ITEM_COL_X + c * SLOT_SIZE;
                if (mouseX >= x && mouseX < x + SLOT_SIZE && mouseY >= y && mouseY < y + SLOT_SIZE) {
                    return tooltips.get(c);
                }
            }
        }
        return null;
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTicks);
        guiGraphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, TEXTURE_WIDTH, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    private void renderContent(GuiGraphics guiGraphics) {
        for (int r = 0; r < VISIBLE_ROWS; r++) {
            int rowIndex = scrollRow + r;
            if (rowIndex >= rowsData.size()) {
                break;
            }
            int y = topPos + TOP_PADDING + r * ROW_SPACING;

            List<ItemStack> row = rowsData.get(rowIndex);
            for (int c = 0; c < row.size() && c < SLOTS_PER_ROW; c++) {
                int x = leftPos + ITEM_COL_X + c * SLOT_SIZE;
                ItemStack item = row.get(c);
                if(item.isEmpty()) break;
                guiGraphics.blit(SLOT_BACKGROUND, x, y, 0, 0, SLOT_SIZE, SLOT_SIZE, SLOT_SIZE, SLOT_SIZE);
                guiGraphics.renderItem(item, x + 1, y + 1);
                guiGraphics.renderItemDecorations(this.font, item, x + 1, y + 1);
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int max = Math.max(0, rowsData.size() - VISIBLE_ROWS);
        if (max > 0) {
            this.scrollRow = Math.clamp(this.scrollRow - (int) Math.signum(verticalAmount), 0, max);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }
}
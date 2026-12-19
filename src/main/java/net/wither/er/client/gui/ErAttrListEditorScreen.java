package net.wither.er.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ErAttrListEditorScreen extends Screen {
	private final Screen parent;
	private final List<String> initial;
	private final Consumer<List<String>> onSave;
	private MultiLineEditBox editor;
	private Button saveButton;
	private int boxX;
	private int boxY;
	private int boxW;

	public ErAttrListEditorScreen(Screen parent, Component title, List<String> initial, Consumer<List<String>> onSave) {
		super(title);
		this.parent = parent;
		this.initial = initial;
		this.onSave = onSave;
	}

	@Override
	protected void init() {
		this.clearWidgets();
		boxW = Math.min(340, this.width - 24);
		boxX = (this.width - boxW) / 2;
		boxY = 50;
		int footerY = this.height - 28;
		int boxH = Math.max(60, footerY - 8 - boxY);
		editor = new MultiLineEditBox(this.font, boxX, boxY, boxW, boxH,
				Component.translatable("er.config.list.placeholder"), this.title);
		editor.setCharacterLimit(4096);
		editor.setValue(String.join("\n", initial));
		addRenderableWidget(editor);
		int buttonW = Math.min(100, (this.width - 20) / 2 - 4);
		saveButton = Button.builder(Component.translatable("er.config.save"), b -> save())
				.bounds(this.width / 2 - buttonW - 2, footerY, buttonW, 20).build();
		addRenderableWidget(saveButton);
		addRenderableWidget(Button.builder(Component.translatable("er.config.cancel"), b -> this.minecraft.setScreen(parent))
				.bounds(this.width / 2 + 2, footerY, buttonW, 20).build());
		editor.setValueListener(value -> updateSaveState());
		updateSaveState();
	}

	private List<String> parseEntries() {
		List<String> result = new ArrayList<>();
		for (String line : editor.getValue().split("\\R")) {
			String entry = line.trim();
			if (!entry.isEmpty()) {
				result.add(entry);
			}
		}
		return result;
	}

	private void updateSaveState() {
		saveButton.active = !parseEntries().isEmpty();
	}

	private void save() {
		List<String> result = parseEntries();
		if (result.isEmpty()) {
			return;
		}
		onSave.accept(result);
		this.minecraft.setScreen(parent);
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(guiGraphics);
		super.render(guiGraphics, mouseX, mouseY, partialTick);
		guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFF);
		guiGraphics.drawString(this.font, Component.translatable("er.config.list.hint1"), boxX, 26, 0xE6C15A);
		guiGraphics.drawString(this.font, Component.translatable("er.config.list.hint2"), boxX, 36, 0xA0A0A0);
	}

	@Override
	public void onClose() {
		if (this.minecraft != null) {
			this.minecraft.setScreen(parent);
		}
	}
}

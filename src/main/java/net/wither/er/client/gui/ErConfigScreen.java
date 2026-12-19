package net.wither.er.client.gui;

import com.electronwill.nightconfig.core.file.FileConfig;
import net.mcreator.er.ERClientConfig;
import net.mcreator.er.ERConfig;
import net.mcreator.er.ErMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ErConfigScreen extends Screen {
	private static final int ROW_H = 22;

	private final Screen parent;
	private final boolean serverEditable;
	private final Node root = new Node(null, null, false);
	private final List<Option> allOptions = new ArrayList<>();
	private final List<Row> rows = new ArrayList<>();

	private Node current;
	private List<FormattedCharSequence> noticeLines = List.of();
	private int scroll;

	private Button backButton;
	private int margin;
	private int contentTop;
	private int contentBottom;
	private int labelX;
	private int rowControlX;
	private int rowControlW;
	private int footerY;

	public ErConfigScreen(Screen parent) {
		super(Component.translatable("er.config.title"));
		this.parent = parent;
		this.serverEditable = isServerEditable();
		buildTree();
		this.current = root;
	}

	private static boolean isServerEditable() {
		if (!ERConfig.SPEC.isLoaded()) {
			return false;
		}
		for (ModConfig config : ConfigTracker.INSTANCE.configSets().get(ModConfig.Type.SERVER)) {
			if (ErMod.MODID.equals(config.getModId())) {
				return config.getConfigData() instanceof FileConfig;
			}
		}
		return false;
	}

	private void buildTree() {
		boolean clientEditable = ERClientConfig.SPEC.isLoaded();
		boolean server = serverEditable;

		List<Option> clientOptions = new ArrayList<>();
		add(clientOptions, Component.translatable("er.config.opt.display_level"), Kind.STRING,
				ERClientConfig.SPEC, ERClientConfig.LEVEL_DISPLAY, 0, 0, clientEditable);
		add(clientOptions, Component.translatable("er.config.opt.player_health_bar"), Kind.ENUM,
				ERClientConfig.SPEC, ERClientConfig.PLAYER_HEALTH, 0, 0, clientEditable);
		add(clientOptions, Component.translatable("er.config.opt.display_damage"), Kind.BOOL,
				ERClientConfig.SPEC, ERClientConfig.DAMAGE_DISPLAY, 0, 0, clientEditable);
		add(clientOptions, Component.translatable("er.config.opt.display_reaction"), Kind.BOOL,
				ERClientConfig.SPEC, ERClientConfig.REACTION_DISPLAY, 0, 0, clientEditable);
		add(clientOptions, Component.translatable("er.config.opt.damage_size"), Kind.DOUBLE,
				ERClientConfig.SPEC, ERClientConfig.DAMAGE_SCALE, 0.1, 10, clientEditable);
		add(clientOptions, Component.translatable("er.config.opt.critical_size"), Kind.DOUBLE,
				ERClientConfig.SPEC, ERClientConfig.CRITICAL_SCALE, 0.1, 10, clientEditable);
		add(clientOptions, Component.translatable("er.config.opt.reaction_size"), Kind.DOUBLE,
				ERClientConfig.SPEC, ERClientConfig.REACTION_SCALE, 0.1, 10, clientEditable);
		add(clientOptions, Component.translatable("er.config.opt.shade_layer"), Kind.INT,
				ERClientConfig.SPEC, ERClientConfig.DAMAGE_SHADE, 1, 1024, clientEditable);

		List<Option> serverOptions = new ArrayList<>();
		add(serverOptions, Component.translatable("er.config.opt.max_refinement"), Kind.INT,
				ERConfig.SPEC, ERConfig.MAX_REFINEMENT, 0, 1000, server);
		add(serverOptions, Component.translatable("er.config.opt.armor_rule_modify"), Kind.BOOL,
				ERConfig.SPEC, ERConfig.ARMOR_RULE_MODIFY, 0, 0, server);
		add(serverOptions, Component.translatable("er.config.opt.attack_animation"), Kind.BOOL,
				ERConfig.SPEC, ERConfig.ATTACK_ANIMATION, 0, 0, server);
		addScaling(serverOptions, "er.config.opt.dmg_scaling", server, List.of(
				ERConfig.COMMON_DMG_SCALING, ERConfig.UNCOMMON_DMG_SCALING, ERConfig.RARE_DMG_SCALING,
				ERConfig.EPIC_DMG_SCALING, ERConfig.LEGENDARY_DMG_SCALING, ERConfig.MYTHIC_DMG_SCALING));
		addScaling(serverOptions, "er.config.opt.hp_scaling", server, List.of(
				ERConfig.COMMON_HP_SCALING, ERConfig.UNCOMMON_HP_SCALING, ERConfig.RARE_HP_SCALING,
				ERConfig.EPIC_HP_SCALING, ERConfig.LEGENDARY_HP_SCALING, ERConfig.MYTHIC_HP_SCALING));
		addScaling(serverOptions, "er.config.opt.other_scaling", server, List.of(
				ERConfig.COMMON_OTHER_SCALING, ERConfig.UNCOMMON_OTHER_SCALING, ERConfig.RARE_OTHER_SCALING,
				ERConfig.EPIC_OTHER_SCALING, ERConfig.LEGENDARY_OTHER_SCALING, ERConfig.MYTHIC_OTHER_SCALING));
		add(serverOptions, Component.translatable("er.config.opt.flower_main"), Kind.STRING_LIST,
				ERConfig.SPEC, ERConfig.FLOWER_OF_LIFE_MAIN_ATTR, 0, 0, server);
		add(serverOptions, Component.translatable("er.config.opt.plume_main"), Kind.STRING_LIST,
				ERConfig.SPEC, ERConfig.PLUME_OF_DEATH_ATTR, 0, 0, server);
		add(serverOptions, Component.translatable("er.config.opt.sands_main"), Kind.STRING_LIST,
				ERConfig.SPEC, ERConfig.SANDS_OF_EON_ATTR, 0, 0, server);
		add(serverOptions, Component.translatable("er.config.opt.goblet_main"), Kind.STRING_LIST,
				ERConfig.SPEC, ERConfig.GOBLET_OF_EONOTHEM_ATTR, 0, 0, server);
		add(serverOptions, Component.translatable("er.config.opt.circlet_main"), Kind.STRING_LIST,
				ERConfig.SPEC, ERConfig.CIRCLET_OF_LOGOS_ATTR, 0, 0, server);
		add(serverOptions, Component.translatable("er.config.opt.minor_attr"), Kind.STRING_LIST,
				ERConfig.SPEC, ERConfig.MINOR_ATTR, 0, 0, server);

		Node clientRoot = new Node(Component.translatable("er.config.folder.client"), "client", false);
		Node serverRoot = new Node(Component.translatable("er.config.folder.server"), "server", true);
		root.addChild(clientRoot);
		root.addChild(serverRoot);
		insertOptions(clientRoot, clientOptions);
		insertOptions(serverRoot, serverOptions);
		allOptions.addAll(clientOptions);
		allOptions.addAll(serverOptions);
	}

	private void addScaling(List<Option> list, String labelKey, boolean editable, List<ForgeConfigSpec.ConfigValue<?>> values) {
		for (int i = 0; i < values.size(); i++) {
			add(list, Component.translatable(labelKey, i + 1), Kind.DOUBLE,
					ERConfig.SPEC, values.get(i), 0, 100, editable);
		}
	}

	private void add(List<Option> list, Component label, Kind kind, ForgeConfigSpec spec,
			ForgeConfigSpec.ConfigValue<?> value, double min, double max, boolean editable) {
		list.add(new Option(kind, label, spec, value, min, max, editable));
	}

	private static void insertOptions(Node base, List<Option> options) {
		for (Option option : options) {
			List<String> path = option.value.getPath();
			Node parent = base;
			for (int i = 0; i < path.size() - 1; i++) {
				String segment = path.get(i);
				Node folder = parent.findFolder(segment);
				if (folder == null) {
					String pathKey = parent.pathKey + "." + segment;
					folder = new Node(folderTitle(pathKey, segment), pathKey, base.serverSide);
					folder.segment = segment;
					parent.addChild(folder);
				}
				parent = folder;
			}
			Node leaf = new Node(option.label, null, base.serverSide);
			leaf.option = option;
			parent.addChild(leaf);
		}
	}

	private static Component folderTitle(String pathKey, String fallback) {
		String key = "er.config.folder." + pathKey;
		return I18n.exists(key) ? Component.translatable(key) : Component.literal(fallback);
	}

	@Override
	protected void init() {
		this.clearWidgets();
		this.rows.clear();

		margin = 12;
		contentTop = 38;
		footerY = this.height - 26;
		contentBottom = footerY - 4;
		labelX = margin;
		rowControlW = Math.min(140, Math.max(80, this.width / 3));
		rowControlX = this.width - margin - rowControlW;

		backButton = Button.builder(Component.translatable("er.config.back"),
				b -> this.minecraft.execute(this::goBack))
				.bounds(margin, footerY, 64, 20).build();
		addRenderableWidget(backButton);

		int buttonW = Math.min(100, (this.width - 100) / 2 - 4);
		addRenderableWidget(Button.builder(Component.translatable("er.config.save"), b -> saveAndClose())
				.bounds(this.width / 2 - buttonW - 2, footerY, buttonW, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("er.config.cancel"), b -> this.minecraft.setScreen(parent))
				.bounds(this.width / 2 + 2, footerY, buttonW, 20).build());

		updateNotice();
		rebuildRows();
		updateBackState();
	}

	private void updateBackState() {
		if (backButton != null) {
			backButton.active = current.parent != null;
		}
	}

	private void navigateTo(Node node) {
		if (node == null || node == current || node.option != null) {
			return;
		}
		current = node;
		scroll = 0;
		this.setFocused(null);
		updateNotice();
		rebuildRows();
		updateBackState();
	}

	private void goBack() {
		if (current.parent != null) {
			navigateTo(current.parent);
		}
	}

	private void updateNotice() {
		noticeLines = List.of();
		if (!current.serverSide || serverEditable) {
			return;
		}
		Component notice = Component.translatable(ERConfig.SPEC.isLoaded()
				? "er.config.notice.remote" : "er.config.notice.title");
		noticeLines = this.font.split(notice, this.width - margin * 2 - 8);
	}

	private void rebuildRows() {
		for (Row row : rows) {
			if (row.widget != null) {
				removeWidget(row.widget);
			}
		}
		rows.clear();
		for (Node child : current.children) {
			Row row = new Row(child);
			row.widget = createRowWidget(child);
			addRenderableWidget(row.widget);
			rows.add(row);
		}
		updateLayout();
	}

	private AbstractWidget createRowWidget(Node node) {
		if (node.option == null) {
			return new FolderButton(margin, 0, this.width - margin * 2, 20, node.title,
					b -> this.minecraft.execute(() -> navigateTo(node)));
		}
		return createWidget(node.option);
	}

	private AbstractWidget createWidget(Option option) {
		int x = rowControlX;
		int w = rowControlW;
		switch (option.kind) {
			case BOOL -> {
				return Button.builder(onOff((Boolean) option.draft), b -> {
					boolean next = !(Boolean) option.draft;
					option.draft = next;
					b.setMessage(onOff(next));
				}).bounds(x, 0, w, 20).build();
			}
			case ENUM -> {
				return Button.builder(enumLabel(option.draft), b -> {
					option.draft = nextEnum(option.draft);
					b.setMessage(enumLabel(option.draft));
				}).bounds(x, 0, w, 20).build();
			}
			case INT, DOUBLE -> {
				EditBox box = new EditBox(this.font, x, 0, w, 20, Component.empty());
				box.setMaxLength(option.kind == Kind.INT ? 9 : 16);
				box.setFilter(text -> option.kind == Kind.INT ? text.matches("-?\\d*") : text.matches("-?\\d*\\.?\\d*"));
				box.setTextColorUneditable(0xA0A0A0);
				box.setValue((String) option.draft);
				box.setResponder(text -> option.draft = text);
				return box;
			}
			case STRING -> {
				EditBox box = new EditBox(this.font, x, 0, w, 20, Component.empty());
				box.setMaxLength(128);
				box.setTextColorUneditable(0xA0A0A0);
				box.setValue((String) option.draft);
				box.setResponder(text -> option.draft = text);
				return box;
			}
			case STRING_LIST -> {
				return Button.builder(listButtonLabel(option), b -> openListEditor(option))
						.bounds(x, 0, w, 20).build();
			}
			default -> throw new IllegalStateException("Unknown option kind: " + option.kind);
		}
	}

	private static Component onOff(boolean value) {
		return Component.translatable(value ? "options.on" : "options.off");
	}

	private static Component enumLabel(Object value) {
		if (value instanceof ERClientConfig.HealthBarEnum healthBar) {
			return Component.translatable(healthBar == ERClientConfig.HealthBarEnum.VANILLA
					? "er.config.health.vanilla" : "er.config.health.bar");
		}
		return Component.literal(String.valueOf(value));
	}

	private static Object nextEnum(Object current) {
		if (current instanceof Enum<?> enumValue) {
			Object[] constants = enumValue.getDeclaringClass().getEnumConstants();
			if (constants != null && constants.length > 0) {
				return constants[(enumValue.ordinal() + 1) % constants.length];
			}
		}
		return current;
	}

	private static Component listButtonLabel(Option option) {
		int count = option.draft instanceof List<?> list ? list.size() : 0;
		return Component.translatable("er.config.edit_list", count);
	}

	@SuppressWarnings("unchecked")
	private void openListEditor(Option option) {
		if (!option.editable) {
			return;
		}
		List<String> current = new ArrayList<>((List<String>) option.draft);
		this.minecraft.setScreen(new ErAttrListEditorScreen(this, option.label, current,
				result -> option.draft = new ArrayList<>(result)));
	}

	private int listTop() {
		return contentTop + (noticeLines.isEmpty() ? 0 : noticeLines.size() * 10 + 4);
	}

	private int maxScroll() {
		int viewHeight = Math.max(0, contentBottom - listTop());
		return Math.max(0, rows.size() * ROW_H + 4 - viewHeight);
	}

	private void updateLayout() {
		scroll = Mth.clamp(scroll, 0, maxScroll());
		int top = listTop();
		for (int i = 0; i < rows.size(); i++) {
			Row row = rows.get(i);
			int y = top + 2 + i * ROW_H - scroll;
			boolean visible = y >= top && y + ROW_H <= contentBottom;
			row.y = y;
			row.visible = visible;
			AbstractWidget widget = row.widget;
			widget.setY(y + 1);
			widget.visible = visible;
			boolean editable = row.node.option == null || row.node.option.editable;
			if (widget instanceof EditBox box) {
				box.setEditable(visible && editable);
			}
			widget.active = visible && editable;
			if (!visible && this.getFocused() == widget) {
				this.setFocused(null);
			}
		}
	}

	private void saveAndClose() {
		for (Option option : allOptions) {
			if (option.editable) {
				option.commit();
			}
		}
		if (ERClientConfig.SPEC.isLoaded()) {
			ERClientConfig.SPEC.save();
		}
		if (serverEditable) {
			ERConfig.SPEC.save();
		}
		if (this.minecraft != null) {
			this.minecraft.setScreen(parent);
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
		if (mouseX >= margin && mouseX <= this.width - margin && mouseY >= listTop() && mouseY <= contentBottom) {
			int next = Mth.clamp(scroll - (int) Math.round(delta * ROW_H * 2), 0, maxScroll());
			if (next != scroll) {
				scroll = next;
				updateLayout();
				return true;
			}
		}
		return super.mouseScrolled(mouseX, mouseY, delta);
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(guiGraphics);
		super.render(guiGraphics, mouseX, mouseY, partialTick);
		guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 8, 0xFFFFFF);
		drawBreadcrumb(guiGraphics);

		int noticeY = contentTop;
		for (FormattedCharSequence line : noticeLines) {
			guiGraphics.drawString(this.font, line, margin, noticeY, 0xE6C15A);
			noticeY += 10;
		}

		int top = listTop();
		int labelMaxWidth = Math.max(10, rowControlX - labelX - 8);
		for (Row row : rows) {
			if (!row.visible || row.node.option == null) {
				continue;
			}
			Component label = row.node.title;
			if (this.font.width(label) > labelMaxWidth) {
				FormattedText cut = this.font.substrByWidth(label, labelMaxWidth - 6);
				guiGraphics.drawString(this.font, cut.getString() + "...", labelX, row.y + 6, 0xE0E0E0);
			} else {
				guiGraphics.drawString(this.font, label, labelX, row.y + 6, 0xE0E0E0);
			}
		}

		drawScrollbar(guiGraphics, top);

		if (mouseX >= labelX && mouseX < rowControlX - 4 && mouseY >= top && mouseY <= contentBottom) {
			int index = (mouseY - top - 2 + scroll) / ROW_H;
			if (index >= 0 && index < rows.size()) {
				Row row = rows.get(index);
				if (row.visible && row.node.option != null) {
					String comment = row.node.option.comment;
					if (comment != null && !comment.isBlank()) {
						guiGraphics.renderTooltip(this.font, Component.literal(comment), mouseX, mouseY);
					}
				}
			}
		}
	}

	private void drawBreadcrumb(GuiGraphics guiGraphics) {
		List<Node> chain = new ArrayList<>();
		for (Node node = current; node != null && node != root; node = node.parent) {
			chain.add(node);
		}
		if (chain.isEmpty()) {
			return;
		}
		Collections.reverse(chain);
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < chain.size(); i++) {
			if (i > 0) {
				builder.append(" > ");
			}
			builder.append(chain.get(i).title.getString());
		}
		int maxWidth = this.width - margin * 2;
		FormattedText text = Component.literal(builder.toString());
		if (this.font.width(text) > maxWidth) {
			text = this.font.substrByWidth(text, maxWidth);
		}
		guiGraphics.drawString(this.font, text.getString(), margin, 24, 0xB8D8F0);
	}

	private void drawScrollbar(GuiGraphics guiGraphics, int top) {
		int max = maxScroll();
		if (max <= 0) {
			return;
		}
		int height = contentBottom - top;
		int trackX = this.width - 7;
		guiGraphics.fill(trackX, top, trackX + 4, contentBottom, 0x66000000);
		int thumbHeight = Math.max(12, height * height / (height + max));
		int thumbY = top + (height - thumbHeight) * scroll / max;
		guiGraphics.fill(trackX, thumbY, trackX + 4, thumbY + thumbHeight, 0xFFB0B0B0);
	}

	@Override
	public void onClose() {
		if (current.parent != null) {
			navigateTo(current.parent);
			return;
		}
		if (this.minecraft != null) {
			this.minecraft.setScreen(parent);
		}
	}

	private enum Kind {
		BOOL,
		ENUM,
		INT,
		DOUBLE,
		STRING,
		STRING_LIST
	}

	private static final class Node {
		final Component title;
		final String pathKey;
		final boolean serverSide;
		final List<Node> children = new ArrayList<>();
		Node parent;
		String segment;
		Option option;

		Node(Component title, String pathKey, boolean serverSide) {
			this.title = title;
			this.pathKey = pathKey;
			this.serverSide = serverSide;
		}

		void addChild(Node child) {
			child.parent = this;
			children.add(child);
		}

		Node findFolder(String segment) {
			for (Node child : children) {
				if (child.option == null && segment.equals(child.segment)) {
					return child;
				}
			}
			return null;
		}
	}

	private static final class Option {
		final Kind kind;
		final Component label;
		final String comment;
		final ForgeConfigSpec spec;
		final ForgeConfigSpec.ConfigValue<?> value;
		final double min;
		final double max;
		final boolean editable;
		Object draft;

		Option(Kind kind, Component label, ForgeConfigSpec spec, ForgeConfigSpec.ConfigValue<?> value,
				double min, double max, boolean editable) {
			this.kind = kind;
			this.label = label;
			this.spec = spec;
			this.value = value;
			this.min = min;
			this.max = max;
			this.editable = editable;
			this.comment = findComment(spec, value);
			this.draft = initialDraft();
		}

		private static String findComment(ForgeConfigSpec spec, ForgeConfigSpec.ConfigValue<?> value) {
			try {
				Object raw = spec.getSpec().get(value.getPath());
				if (raw instanceof ForgeConfigSpec.ValueSpec valueSpec) {
					return valueSpec.getComment();
				}
			} catch (RuntimeException ignored) {
			}
			return null;
		}

		@SuppressWarnings("unchecked")
		private Object initialDraft() {
			Object raw = spec.isLoaded() ? value.get() : value.getDefault();
			return switch (kind) {
				case BOOL, ENUM -> raw;
				case INT -> String.valueOf(((Number) raw).intValue());
				case DOUBLE -> formatDouble(((Number) raw).doubleValue());
				case STRING -> (String) raw;
				case STRING_LIST -> new ArrayList<>((List<String>) raw);
			};
		}

		@SuppressWarnings({"unchecked", "rawtypes"})
		void commit() {
			switch (kind) {
				case BOOL -> ((ForgeConfigSpec.ConfigValue<Boolean>) value).set((Boolean) draft);
				case ENUM -> ((ForgeConfigSpec.EnumValue) value).set((Enum) draft);
				case INT -> {
					try {
						int parsed = Mth.clamp(Integer.parseInt(((String) draft).trim()), (int) min, (int) max);
						((ForgeConfigSpec.ConfigValue<Integer>) value).set(parsed);
						draft = String.valueOf(parsed);
					} catch (NumberFormatException ignored) {
					}
				}
				case DOUBLE -> {
					try {
						double parsed = Mth.clamp(Double.parseDouble(((String) draft).trim()), min, max);
						((ForgeConfigSpec.ConfigValue<Double>) value).set(parsed);
						draft = formatDouble(parsed);
					} catch (NumberFormatException ignored) {
					}
				}
				case STRING -> ((ForgeConfigSpec.ConfigValue<String>) value).set((String) draft);
				case STRING_LIST -> ((ForgeConfigSpec.ConfigValue<List<String>>) value)
						.set(new ArrayList<>((List<String>) draft));
			}
		}
	}

	private static String formatDouble(double value) {
		if (value == Math.rint(value) && Math.abs(value) < 1.0E12) {
			return String.valueOf((long) value);
		}
		return Double.toString(value);
	}

	private static final class Row {
		final Node node;
		AbstractWidget widget;
		int y;
		boolean visible;

		Row(Node node) {
			this.node = node;
		}
	}

	private class FolderButton extends Button {
		FolderButton(int x, int y, int width, int height, Component message, OnPress onPress) {
			super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
		}

		@Override
		protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
			int x = getX();
			int y = getY();
			int width = getWidth();
			int height = getHeight();
			boolean hovered = isHovered();
			guiGraphics.fill(x, y, x + width, y + height, hovered ? 0x55FFFFFF : 0x33000000);
			if (hovered) {
				guiGraphics.fill(x, y, x + width, y + 1, 0x80FFFFFF);
				guiGraphics.fill(x, y + height - 1, x + width, y + height, 0x80FFFFFF);
			}
			int textY = y + (height - 8) / 2;
			Component title = getMessage();
			int maxTextWidth = Math.max(10, width - 24);
			if (ErConfigScreen.this.font.width(title) > maxTextWidth) {
				FormattedText cut = ErConfigScreen.this.font.substrByWidth(title, maxTextWidth - 6);
				guiGraphics.drawString(ErConfigScreen.this.font, cut.getString() + "...", x + 8, textY,
						hovered ? 0xFFFFFF : 0xE0E0E0);
			} else {
				guiGraphics.drawString(ErConfigScreen.this.font, title, x + 8, textY,
						hovered ? 0xFFFFFF : 0xE0E0E0);
			}
			guiGraphics.drawString(ErConfigScreen.this.font, ">", x + width - 12, textY, 0xE6C15A);
		}
	}
}

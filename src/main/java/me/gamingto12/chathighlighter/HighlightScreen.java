package me.gamingto12.chathighlighter;

import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

/** The in-game settings menu. */
public final class HighlightScreen extends Screen
{
	private static final int[] PRESETS = {
			0xFF5555,
			0xFFAA00,
			0xFFFF55,
			0x55FF55,
			0x55FFFF,
			0x5599FF,
			0xAA55FF,
			0xFF55FF
	};
	private static final int ROW_HEIGHT = 22;
	private static final int LIST_TOP = 112;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GRAY = 0xFFAAAAAA;
	private static final int MAX_COLOR_LENGTH = 256;

	private EditBox nameBox;
	private EditBox colorBox;
	private String name = "";
	private String hex = "FF5555";
	private HighlightStyle style = HighlightStyle.SOLID;
	private int page;

	public HighlightScreen()
	{
		super(Component.translatable("screen.chathighlighter.title"));
	}

	/** Called when the screen opens, when the window resizes, and by rebuildWidgets(). */
	@Override
	protected void init()
	{
		final int left = left();

		addInputs(left);
		addPresetButtons(left);
		addListButtons(left);
		addBottomButtons(left);
	}

	@Override
	public void extractRenderState(final @NonNull GuiGraphicsExtractor graphics, final int mouseX, final int mouseY,
                                   final float delta)
	{
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		final int left = left();
		final List<Integer> typed = Colors.parseColors(hex);

		graphics.centeredText(font, title, width / 2, 18, WHITE);

		if (typed != null)
		{
			for (int i = 0; i < 20; ++i)
			{
				final float position = i / 19F;
				final int color = Colors.colorAt(typed, position);

				graphics.fill(left + 222 + i, 40, left + 223 + i, 60, opaque(color));
			}
		}

		for (int i = 0; i < PRESETS.length; i++)
			graphics.fill(left + i * 38 + 4, 70, left + i * 38 + 30, 82, opaque(PRESETS[i]));

		drawList(graphics, left);
	}

	private void addInputs(final int left)
	{
		nameBox = new EditBox(font, left, 40, 110, 20, Component.translatable("screen.chathighlighter.name"));
		nameBox.setHint(Component.translatable("screen.chathighlighter.name"));
		nameBox.setMaxLength(32);
		nameBox.setValue(name);
		nameBox.setResponder(value -> name = value);
		addRenderableWidget(nameBox);

		colorBox = new EditBox(font, left + 116, 40, 100, 20, Component.translatable("screen.chathighlighter.color"));
		colorBox.setMaxLength(MAX_COLOR_LENGTH);
		colorBox.setValue(hex);
		colorBox.setResponder(value -> hex = value);
		addRenderableWidget(colorBox);

		addRenderableWidget(Button.builder(Component.literal(style.name()), button ->
				{
					style = HighlightStyle.values()[(style.ordinal() + 1) % HighlightStyle.values().length];

					button.setMessage(Component.literal(style.name()));
				}).bounds(left, 88, 100, 20).build());

		addRenderableWidget(Button.builder(Component.translatable("screen.chathighlighter.save"), button -> save())
				.bounds(left + 250, 40, 50, 20)
				.build());
	}

	/** The colored squares are drawn over these buttons in extractRenderState. */
	private void addPresetButtons(final int left)
	{
		for (int i = 0; i < PRESETS.length; i++)
		{
			final int color = PRESETS[i];

			addRenderableWidget(Button.builder(Component.empty(), button -> colorBox.setValue(toHex(color)))
					.bounds(left + i * 38, 66, 34, 20)
					.build());
		}
	}

	private void addListButtons(final int left)
	{
		final List<HighlightEntry> entries = HighlightConfig.entries();
		page = Math.clamp(page, 0, pageCount() - 1);
		final int first = page * rowsPerPage();

		for (int row = 0; row < rowsPerPage() && first + row < entries.size(); row++)
		{
			final HighlightEntry entry = entries.get(first + row);
			final int y = LIST_TOP + row * ROW_HEIGHT;

			addRenderableWidget(Button.builder(Component.translatable("screen.chathighlighter.edit"), button ->
			{
				name = entry.name();
				hex = toText(entry.colors());
				style = entry.style();
				rebuildWidgets();
			}).bounds(left + 196, y, 50, 20).build());

			addRenderableWidget(Button.builder(Component.translatable("screen.chathighlighter.remove"), button ->
			{
				HighlightConfig.remove(entry);
				rebuildWidgets();
			}).bounds(left + 250, y, 50, 20).build());
		}
	}

	private void addBottomButtons(final int left)
	{
		if (pageCount() > 1)
		{
			addRenderableWidget(Button.builder(Component.literal("<"), button -> changePage(-1))
					.bounds(left, height - 28, 20, 20)
					.build());
			addRenderableWidget(Button.builder(Component.literal(">"), button -> changePage(1))
					.bounds(left + 280, height - 28, 20, 20)
					.build());
		}

		addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
				.bounds(width / 2 - 75, height - 28, 150, 20)
				.build());
	}

	private void drawList(final GuiGraphicsExtractor graphics, final int left)
	{
		final List<HighlightEntry> entries = HighlightConfig.entries();

		if (entries.isEmpty())
			graphics.centeredText(font, Component.translatable("screen.chathighlighter.empty"), width / 2, LIST_TOP + 6, GRAY);

		final int first = page * rowsPerPage();

		for (int row = 0; row < rowsPerPage() && first + row < entries.size(); row++)
		{
			final HighlightEntry entry = entries.get(first + row);
			final int y = LIST_TOP + row * ROW_HEIGHT;

			for (int i = 0; i < 192; ++i)
			{
				final float position = i / 191F;
				final int color = Colors.colorAt(entry.colors(), position);
				graphics.fill(left + i, y, left + i + 1, y + 20, opaque(Colors.readable(color)));
			}

			graphics.text(font, entry.name(), left + 6, y + 6, WHITE);
		}
	}

	private void changePage(final int amount)
	{
		page += amount;
		rebuildWidgets();
	}

	private void save()
	{
		final List<Integer> colors = Colors.parseColors(hex);
		final String trimmed = name.trim();

		if (colors == null || trimmed.isEmpty())
			return;

		HighlightConfig.put(trimmed, colors, style);
		name = "";
		rebuildWidgets();
	}

	private int left()
	{
		return width / 2 - 150;
	}

	private int rowsPerPage()
	{
		return Math.max(1, (height - LIST_TOP - 36) / ROW_HEIGHT);
	}

	private int pageCount()
	{
		return Math.max(1, (HighlightConfig.entries().size() + rowsPerPage() - 1) / rowsPerPage());
	}

	private static Integer parseColor(final String text)
	{
		return text.matches("[0-9a-fA-F]{6}") ? Integer.parseInt(text, 16) : null;
	}

	private static String toHex(final int color)
	{
		return String.format("%06X", color);
	}

	private static String toText(final List<Integer> colors)
	{
		if (colors.size() == 1)
			return toHex(colors.getFirst());

		StringBuilder text = new StringBuilder("gradient");

		for (final int color : colors)
		{
			text.append(":#").append(toHex(color));
		}

		return text.toString();
	}

	private static int opaque(final int color)
	{
		return 0xFF000000 | color;
	}
}

package me.gamingto12.chathighlighter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

/** The highlight list, saved in config/chathighlighter.json. */
public final class HighlightConfig
{
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final List<HighlightEntry> ENTRIES = new ArrayList<>();

	private HighlightConfig() {}

	/** Returns a read-only view of the list. Use put and remove to change it. */
	public static List<HighlightEntry> entries()
	{
		return Collections.unmodifiableList(ENTRIES);
	}

	/** Adds a player, or changes their color if they are already listed. */
	public static void put(final String name, final List<Integer> color, final HighlightStyle style)
	{
		final HighlightEntry entry = new HighlightEntry(name, color, style);

		for (int i = 0; i < ENTRIES.size(); i++)
		{
			if (ENTRIES.get(i).name().equalsIgnoreCase(name))
			{
				ENTRIES.set(i, entry);
				save();
				return;
			}
		}

		ENTRIES.add(entry);
		save();
	}

	public static HighlightEntry find(final String name)
	{
		for (final HighlightEntry entry : ENTRIES)
		{
			if (entry.name().equalsIgnoreCase(name))
			{
				return entry;
			}
		}

		return null;
	}

	public static void remove(final HighlightEntry entry)
	{
		ENTRIES.remove(entry);
		save();
	}

	public static void load()
	{
		final Path file = file();

		if (!Files.exists(file))
			return;

		try
		{
			final Data data = GSON.fromJson(Files.readString(file), Data.class);
			ENTRIES.clear();

			if (data != null && data.entries != null)
			{
				for (final HighlightEntry entry : data.entries)
				{
					if (entry != null && entry.name() != null && !entry.name().isBlank())
						ENTRIES.add(entry);
				}
			}
		}
		catch (final IOException | RuntimeException e)
		{
			ChatHighlighter.LOGGER.error("Could not read {}", file, e);
		}
	}

	private static void save()
	{
		final Data data = new Data();
		data.entries = ENTRIES;

		try
		{
			Files.writeString(file(), GSON.toJson(data));
		}
		catch (final IOException e)
		{
			ChatHighlighter.LOGGER.error("Could not save the highlight list", e);
		}
	}

	private static Path file()
	{
		return FabricLoader.getInstance().getConfigDir().resolve(ChatHighlighter.MOD_ID + ".json");
	}

	/** The layout of the JSON file. Gson fills in the field, so it cannot be final. */
	private static final class Data
	{
		private List<HighlightEntry> entries = new ArrayList<>();
	}
}

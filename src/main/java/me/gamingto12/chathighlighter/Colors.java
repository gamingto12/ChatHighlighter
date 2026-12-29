package me.gamingto12.chathighlighter;

import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Keeps highlight colors dark enough for white chat text to be readable on them. */
public final class Colors
{
	/** Brightest a band may be, from 0 (black) to 1 (white). Lower means darker bands. */
	private static final double MAX_LUMINANCE = 0.2;
	private static final Map<String, Integer> NAMED = Map.ofEntries(
			Map.entry("red", 0xFF5555),
			Map.entry("gold", 0xFFAA00),
			Map.entry("yellow", 0xFFFF55),
			Map.entry("green", 0x55FF55),
			Map.entry("aqua", 0x55FFFF),
			Map.entry("blue",0x5599FF),
			Map.entry("purple", 0xAA55FF),
			Map.entry("pink", 0xFF55FF)
	);

	/** Returns true if white text would be hard to read on this color. */
	public static boolean isLight(final int color)
	{
		return luminance(color) > MAX_LUMINANCE;
	}

	/** Returns the color unchanged if it is dark enough, otherwise a darker shade of the same color. */
	public static int readable(final int color)
	{
		if (!isLight(color))
			return color;

		// Luminance works on "linear" light, so the factor has to be converted before use.
		final double factor = Math.pow(MAX_LUMINANCE / luminance(color), 1 / 2.2);
		final int red = (int) ((color >> 16 & 0xFF) * factor);
		final int green = (int) ((color >> 8 & 0xFF) * factor);
		final int blue = (int) ((color & 0xFF) * factor);

		return red << 16 | green << 8 | blue;
	}

	 public static Integer parse(final String input)
	 {
		 String text = input.trim().toLowerCase(Locale.ROOT);

		 if (text.startsWith("<") && text.endsWith(">"))
			 text = text.substring(1, text.length() -1);

		 if (NAMED.containsKey(text))
			 return NAMED.get(text);

		 if (text.startsWith("#"))
			 text = text.substring(1);

		 if (text.matches("[0-9a-fA-F]{6}"))
			 return Integer.parseInt(text, 16);

		 return null;
	 }

	 public static List<Integer> parseGradient(final String input)
	 {
		 String text = input.trim().toLowerCase(Locale.ROOT);

		 if (text.startsWith("<") && text.endsWith(">"))
			 text = text.substring(1, text.length() -1);

		 if (!text.startsWith("gradient:"))
			 return null;

		 text = text.substring("gradient:".length());
		 final List<Integer> colors = new ArrayList<>();
		 for (final String piece : text.split(":"))
		 {
			 final Integer color = parse(piece);

			 if (color == null)
				 return null;

			 colors.add(color);
		 }

		 if (colors.size() < 2)
			 return null;

		 return colors;
	 }

	 public static List<Integer> parseColors(final String input)
	 {
		 final List<Integer> gradient = parseGradient(input);

		 if (gradient != null)
			 return gradient;

		 final Integer color = parse(input);

		 if (color == null)
			 return null;

		 return List.of(color);
	 }

	public static int colorAt(final List<Integer> colors, final float position)
	{
		if (colors.size() == 1)
			return colors.getFirst();

		final float scaled = position * (colors.size() - 1);
		final int index = Math.min((int) scaled, colors.size() - 2);

		return ARGB.srgbLerp(scaled - index, colors.get(index), colors.get(index + 1));
	}

	/** How bright a color looks to the eye: green counts for far more than blue. */
	private static double luminance(final int color)
	{
		return 0.2126 * linear(color >> 16 & 0xFF)
				+ 0.7152 * linear(color >> 8 & 0xFF)
				+ 0.0722 * linear(color & 0xFF);
	}

	private static double linear(final int channel)
	{
		return Math.pow(channel / 255.0, 2.2);
	}
}

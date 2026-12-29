package me.gamingto12.chathighlighter;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Works out whether a chat message was sent by someone on the highlight list.
 *
 * <p>Servers with chat plugins often send chat as plain text with no sender attached, so the text
 * is read instead. Only the part before the message (the "header") is searched, so that somebody
 * merely mentioning a name is not highlighted.</p>
 *
 * <p>This class deliberately uses no Minecraft classes, so it can be tested by itself.</p>
 */
public final class SenderMatcher
{
	/** Single characters that can sit between a name and a message. "->" and " >" also count. */
	private static final String SEPARATORS = ":»›➤➜→";
	private static final int MAX_HEADER_LENGTH = 80;
	private static final Pattern FORMAT_CODES = Pattern.compile("§.");

	/** Vanilla chat: "&lt;Name&gt; message", possibly after a timestamp or tag. */
	private static final Pattern VANILLA = Pattern.compile("^(?:\\[[^\\]]*]\\s*)*<([^>]+)>");

	private SenderMatcher() {}

	/** Returns the matching entry, or null if the message is not from a listed player. */
	public static HighlightEntry find(final String message, final List<HighlightEntry> entries)
	{
		if (entries.isEmpty())
			return null;

		final String header = header(FORMAT_CODES.matcher(message).replaceAll(""));

		if (header == null)
			return null;

		HighlightEntry best = null;
		int bestPosition = Integer.MAX_VALUE;

		for (final HighlightEntry entry : entries)
		{
			// The name must stand alone: "Steve" must not match "Steve123".
			final Matcher matcher = Pattern.compile(
					"(?<![A-Za-z0-9_])" + Pattern.quote(entry.name()) + "(?![A-Za-z0-9_])",
					Pattern.CASE_INSENSITIVE).matcher(header);

			if (matcher.find() && matcher.start() < bestPosition)
			{
				best = entry;
				bestPosition = matcher.start();
			}
		}

		return best;
	}

	/** Returns the text before the message, or null if this does not look like a chat message. */
	private static String header(final String text)
	{
		final Matcher vanilla = VANILLA.matcher(text);

		if (vanilla.find())
			return vanilla.group(1);

		int depth = 0; // Inside [ ] or ( ), such as a "[12:30]" timestamp.

		for (int i = 0; i < text.length() && i <= MAX_HEADER_LENGTH; i++)
		{
			final char c = text.charAt(i);

			if (c == '[' || c == '(')
				depth++;
			else if ((c == ']' || c == ')') && depth > 0)
				depth--;
			else if (depth == 0 && isSeparator(text, i))
				return text.substring(0, i);
		}

		// No separator: join messages, server notices and so on.
		return null;
	}

	private static boolean isSeparator(final String text, final int i)
	{
		final char c = text.charAt(i);

		if (text.startsWith("->", i) || text.startsWith(" >", i))
			return true;

		// The colon in a time such as 12:30 is not a separator.
		final boolean clock = c == ':' && i > 0 && i + 1 < text.length()
				&& Character.isDigit(text.charAt(i - 1)) && Character.isDigit(text.charAt(i + 1));

		return SEPARATORS.indexOf(c) >= 0 && !clock;
	}
}

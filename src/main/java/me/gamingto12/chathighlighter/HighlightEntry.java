package me.gamingto12.chathighlighter;

import java.util.List;

/**
 * One highlighted player.
 *
 * @param name  the player's name or nickname
 * @param colors the highlight color, accepted as a MiniMessage tag or hexadecimal color
 */
public record HighlightEntry(String name, List<Integer> colors, HighlightStyle style)
{
    public HighlightEntry
    {
        if (style == null)
            style = HighlightStyle.SOLID;
    }
}

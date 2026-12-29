package me.gamingto12.chathighlighter.mixin;

import me.gamingto12.chathighlighter.*;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;

/**
 * A "mixin" adds code into one of Minecraft's own methods.
 *
 * <p>ChatComponent$1 is the unnamed class inside Minecraft's chat box that draws the text of each
 * visible line. This runs just before it does, and paints a colored band behind the text. It is the
 * part most likely to need changes when Minecraft updates.</p>
 */
@Mixin(targets = "net.minecraft.client.gui.components.ChatComponent$1")
public abstract class ChatLineMixin
{
	/** How see-through the band is, from 0 to 1. */
	@Unique
    private static final float OPACITY = 0.45F;

	/** Darkened colors are drawn a bit more solid so they still stand out. */
	@Unique
    private static final float DARKENED_OPACITY = 0.6F;

	// These three are Minecraft's own variables, so their names must match exactly.
	@Shadow
	@Final
	int val$chatBottom;

	@Shadow
	@Final
	int val$entryHeight;

	@Shadow
	@Final
	ChatComponent.ChatGraphicsAccess val$graphics;

	@Inject(method = "accept", at = @At("HEAD"))
	private void chathighlighter$drawHighlight(final GuiMessage.Line line, final int lineIndex, final float alpha,
			final CallbackInfo info)
	{
		if (!ChatHighlighter.enabled)
			return;

		final HighlightEntry entry = SenderMatcher.find(line.parent().content().getString(), HighlightConfig.entries());

		if (entry == null)
			return;

		final Minecraft minecraft = Minecraft.getInstance();
		final double scale = minecraft.options.chatScale().get();
		final int width = (int) Math.ceil(ChatComponent.getWidth(minecraft.options.chatWidth().get()) / scale);

		final int bottom = val$chatBottom - lineIndex * val$entryHeight;
		final int top = bottom - val$entryHeight;

		final float strength = Colors.isLight(entry.colors().getFirst()) ? DARKENED_OPACITY : OPACITY;
		float pulse = 1F;
		if (entry.style() == HighlightStyle.PULSE)
			pulse = 0.7F + 0.3F * (float) Math.sin(System.currentTimeMillis() / 300.0);

		final int opacity = (int) (alpha * strength * 255 * pulse);

		final boolean stripe = entry.style() == HighlightStyle.STRIPE;
		final int left = stripe ? -2 : -4;
		final int right = stripe ? 0 : width + 8;

		for (int x = left; x < right; x += 2)
		{
			final float position = (float) (x - left) / (right - left);
			final int color = Colors.colorAt(entry.colors(), position);

			val$graphics.fill(x, top, Math.min(x + 2, right), bottom, opacity << 24 | Colors.readable(color));
		}
	}
}

package me.gamingto12.chathighlighter;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Where the mod starts. */
public final class ChatHighlighter implements ClientModInitializer
{
	public static final String MOD_ID = "chathighlighter";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient()
	{
		HighlightConfig.load();
		HighlightCommands.register();

		final KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		final KeyMapping openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.chathighlighter.open_menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_H, category));

		ClientTickEvents.END_CLIENT_TICK.register(client ->
		{
			while (openMenu.consumeClick())
			{
				client.gui.setScreen(new HighlightScreen());
			}
		});
	}
}

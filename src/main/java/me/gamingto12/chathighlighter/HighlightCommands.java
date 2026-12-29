package me.gamingto12.chathighlighter;

import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;

import net.minecraft.network.chat.Component;

import java.util.List;

public final class HighlightCommands
{
    private HighlightCommands() {}

    public static void register()
    {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
        {
            // /highlight add <name> <color>
            dispatcher.register(ClientCommands.literal("highlight")
                    .then(ClientCommands.literal("add")
                            .then(ClientCommands.argument("name", StringArgumentType.word())
                                    .then(ClientCommands.argument("color", StringArgumentType.greedyString())
                                            .executes(context ->
                                            {
                                                final String name = StringArgumentType.getString(context, "name");
                                                final String color = StringArgumentType.getString(context, "color");

                                                final List<Integer> parsed = Colors.parseColors(color);

                                                if (parsed == null)
                                                {
                                                    context.getSource().sendError(Component.literal("Use a color name or hex code, like 'red' or 'FF0004'"));
                                                    return 0;
                                                }

                                                HighlightConfig.put(name, parsed);
                                                context.getSource().sendFeedback(Component.literal("Highlighting " + name));
                                                return 1;
                                            })))));
            dispatcher.register(ClientCommands.literal("highlight")
                    .then(ClientCommands.literal("remove")
                            .then(ClientCommands.argument("name", StringArgumentType.word())
                                    .executes(ctx ->
                                    {
                                        final String name = StringArgumentType.getString(ctx, "name");
                                        HighlightEntry found = null;

                                        for (final HighlightEntry entry : HighlightConfig.entries())
                                        {
                                            if (entry.name().equalsIgnoreCase(name))
                                            {
                                                found = entry;
                                                break;
                                            }
                                        }

                                        if (found == null)
                                        {
                                            ctx.getSource().sendError(Component.literal("Could not remove/find that entry"));
                                            return 0;
                                        }

                                        HighlightConfig.remove(found);
                                        ctx.getSource().sendFeedback(Component.literal("Removed " + found.name()));
                                        return 1;
                                    }))));
        });
    }
}
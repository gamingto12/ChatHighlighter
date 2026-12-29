package me.gamingto12.chathighlighter;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class HighlightCommands
{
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

                                                final HighlightEntry existing = HighlightConfig.find(name);
                                                HighlightStyle style = HighlightStyle.SOLID;

                                                if (existing != null)
                                                    style = existing.style();

                                                HighlightConfig.put(name, parsed, style);


                                                HighlightConfig.put(name, parsed, HighlightStyle.PULSE);
                                                context.getSource().sendFeedback(Component.literal("Highlighting " + name));
                                                return 1;
                                            })))));
            dispatcher.register(ClientCommands.literal("highlight")
                    .then(ClientCommands.literal("remove")
                            .then(ClientCommands.argument("name", StringArgumentType.word())
                                    .executes(ctx ->
                                    {
                                        final String name = StringArgumentType.getString(ctx, "name");
                                        final HighlightEntry found = HighlightConfig.find(name);

                                        if (found == null)
                                        {
                                            ctx.getSource().sendError(Component.literal("Could not remove/find that entry"));
                                            return 0;
                                        }

                                        HighlightConfig.remove(found);
                                        ctx.getSource().sendFeedback(Component.literal("Removed " + found.name()));
                                        return 1;
                                    }))));

            final RequiredArgumentBuilder<FabricClientCommandSource, String> nameArgument = ClientCommands.argument("name", StringArgumentType.word());

            for (final HighlightStyle style : HighlightStyle.values())
            {
                nameArgument.then(ClientCommands.literal(style.name().toLowerCase(Locale.ROOT))
                        .executes(context ->
                        {
                            final String name = StringArgumentType.getString(context, "name");
                            final HighlightEntry found = HighlightConfig.find(name);

                            if (found == null)
                            {
                                context.getSource().sendError(Component.literal("Could not find that entry"));
                                return 0;
                            }

                            HighlightConfig.put(found.name(), found.colors(), style);
                            context.getSource().sendFeedback(Component.literal("Updated entry"));
                            return 1;
                        }));
            }

            dispatcher.register(ClientCommands.literal("highlight")
                    .then(ClientCommands.literal("style").then(nameArgument)));
        });
    }
}
package me.gamingto12.chathighlighter.mixin;

import me.gamingto12.chathighlighter.HighlightEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import me.gamingto12.chathighlighter.ChatHighlighter;
import me.gamingto12.chathighlighter.HighlightConfig;
import me.gamingto12.chathighlighter.SenderMatcher;

@Mixin(ChatComponent.class)
public abstract class ChatSoundMixin
{
    @Unique
    private static final long COOLDOWN = 2000;

    @Unique
    private static long lastPlayed = 0;

    @Inject(method = "logChatMessage", at = @At("HEAD"))
    private void chathighlighter$playSound(final GuiMessage message, final CallbackInfo info)
    {
        if (!ChatHighlighter.enabled)
            return;

        final HighlightEntry entry = SenderMatcher.find(message.content().getString(), HighlightConfig.entries());

        if (entry == null)
            return;

        final long now = System.currentTimeMillis();

        if (now - lastPlayed < COOLDOWN)
            return;

        lastPlayed = now;

        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, 1.0F, 10));
    }
}
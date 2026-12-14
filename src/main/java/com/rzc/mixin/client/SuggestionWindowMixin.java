package com.rzc.mixin.client;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.suggestion.Suggestion;
import com.rzc.command.Messages;
import com.rzc.command.WordHelp;
import com.rzc.config.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.CommandSuggestor;
import net.minecraft.client.util.Rect2i;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Describes the highlighted tab completion of /rzc. Minecraft itself only does so on mouse hover, and only for
 * values, not for the words of a command.
 */
@Mixin(CommandSuggestor.SuggestionWindow.class)
public abstract class SuggestionWindowMixin {

    @Unique private static final int ROW_HEIGHT = 12;
    @Unique private static final int GAP = 2;
    @Unique private static final int BACKGROUND = 0xD0000000;
    @Unique private static final int TEXT_COLOR = 0xFFFFFFFF;

    @Shadow @Final private Rect2i area;
    @Shadow @Final private String typedText;
    @Shadow @Final private List<Suggestion> field_25709;
    @Shadow private int selection;

    /** Sits beside the bottom row of the list, on the line where the game shows command usage and errors. */
    @Inject(method = "render", at = @At("TAIL"))
    private void rzc$drawDescription(MatrixStack matrices, int mouseX, int mouseY, CallbackInfo ci) {
        if (!this.rzc$isOurs()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer textRenderer = client.textRenderer;
        Text description = rzc$describe(client, this.field_25709.get(this.selection));
        int left = this.area.getX() + this.area.getWidth() + GAP;
        int top = this.area.getY() + this.area.getHeight() - ROW_HEIGHT;
        int available = client.getWindow().getScaledWidth() - left - GAP * 2;
        int width = Math.min(textRenderer.getWidth(description), available);
        if (width <= 0) {
            return;
        }

        DrawableHelper.fill(matrices, left, top, left + width + GAP * 2, top + ROW_HEIGHT, BACKGROUND);
        textRenderer.drawWithShadow(matrices, textRenderer.trimToWidth(description, width), left + GAP, top + 2, TEXT_COLOR);
    }

    /** The description is already on screen, so the game's own hover tooltip would only cover it. */
    @Redirect(
        method = "render",
        at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/suggestion/Suggestion;getTooltip()Lcom/mojang/brigadier/Message;", remap = false)
    )
    private Message rzc$hideTooltip(Suggestion suggestion) {
        return this.rzc$isOurs() ? null : suggestion.getTooltip();
    }

    @Unique
    private boolean rzc$isOurs() {
        return WordHelp.isRzcCommand(this.typedText);
    }

    @Unique
    private Text rzc$describe(MinecraftClient client, Suggestion suggestion) {
        if (suggestion.getTooltip() != null) {
            return Texts.toText(suggestion.getTooltip());
        }
        // Only in singleplayer are this game's settings the ones the server uses.
        Config config = client.isIntegratedServerRunning() ? Config.get() : null;
        String typed = this.typedText.substring(0, suggestion.getRange().getStart());
        String description = WordHelp.describe(typed, suggestion.getText(), config);
        return Messages.text(description == null ? "" : description);
    }
}

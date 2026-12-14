package com.rzc.mixin.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.rzc.command.WordHelp;
import net.minecraft.client.gui.screen.CommandSuggestor;
import net.minecraft.server.command.CommandSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/** Keeps tab completion open on a fully typed word of /rzc, where the game would drop it. */
@Mixin(CommandSuggestor.class)
public abstract class CommandSuggestorMixin {

    /** Asks for everything that can go where the last word is, then narrows it down to what matches that word. */
    @Redirect(
        method = "refresh",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/brigadier/CommandDispatcher;getCompletionSuggestions(Lcom/mojang/brigadier/ParseResults;I)Ljava/util/concurrent/CompletableFuture;",
            remap = false
        )
    )
    private CompletableFuture<Suggestions> rzc$includeFullyTypedWord(
        CommandDispatcher<CommandSource> dispatcher, ParseResults<CommandSource> parse, int cursor) {
        String typed = parse.getReader().getString().substring(0, cursor);
        if (!WordHelp.isRzcCommand(typed)) {
            return dispatcher.getCompletionSuggestions(parse, cursor);
        }

        int wordStart = Math.max(typed.lastIndexOf(' '), typed.indexOf('/')) + 1;
        String word = typed.substring(wordStart);
        StringReader beforeWord = new StringReader(typed.substring(0, wordStart));
        beforeWord.skip();
        StringRange range = StringRange.between(wordStart, cursor);
        return dispatcher.getCompletionSuggestions(dispatcher.parse(beforeWord, parse.getContext().getSource()))
            .thenApply(all -> new Suggestions(range, all.getList().stream()
                .filter(suggestion -> suggestion.getText().regionMatches(true, 0, word, 0, word.length()))
                .map(suggestion -> new Suggestion(range, suggestion.getText(), suggestion.getTooltip()))
                .collect(Collectors.toList())));
    }
}

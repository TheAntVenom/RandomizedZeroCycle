package com.rzc.command;

import com.rzc.config.Config;
import com.rzc.config.Mode;
import com.rzc.dragon.FirstNode;
import com.rzc.dragon.Roll;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Builds every chat message the mod sends. */
public final class Messages {
    private Messages() {
    }

    public static MutableText text(String content, Formatting... formatting) {
        return new LiteralText(content).formatted(formatting);
    }

    public static MutableText prefix() {
        return text("[", Formatting.DARK_GRAY)
            .append(text("RZC", Formatting.DARK_AQUA, Formatting.BOLD))
            .append(text("] ", Formatting.DARK_GRAY));
    }

    /** [RZC] 28x, 85y, -29z (7/8) */
    public static Text spawn(FirstNode node) {
        return prefix().append(position(node)).append(roll(node));
    }

    /** [RZC] Vanilla - Node: 28x, 85y, -29z (7/8) - Spawned at 128y */
    public static Text death(FirstNode node) {
        return prefix()
            .append(text(node.mode.name(), Formatting.GREEN))
            .append(text(" - Node: ", Formatting.WHITE))
            .append(position(node))
            .append(roll(node))
            .append(text(" - Spawned at ", Formatting.WHITE))
            .append(text(node.spawnHeight + "y", Formatting.YELLOW));
    }

    private static Text position(FirstNode node) {
        return text(
            Mode.number(node.pos.x) + "x, " + Math.round(node.pos.y) + "y, " + Mode.number(node.pos.z) + "z",
            Formatting.GREEN
        );
    }

    private static Text roll(FirstNode node) {
        return node.roll == Roll.NONE ? text("") : text(" (" + node.roll.label + ")", Formatting.GRAY);
    }

    public static Text changed(Setting setting, Config config) {
        return prefix()
            .append(text(setting.label, Formatting.YELLOW))
            .append(text(" is now ", Formatting.GRAY))
            .append(text(setting.value(config), Formatting.GREEN));
    }

    /** One line showing a setting's value. Hovering explains it, and clicking starts typing the command for it. */
    public static MutableText setting(Setting setting, Config config) {
        String command = "/rzc " + setting.label + " ";
        MutableText line = text(setting.label, Formatting.YELLOW)
            .append(text(": ", Formatting.DARK_GRAY))
            .append(text(setting.value(config), Formatting.GREEN));
        return line.styled(style -> style
            .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command))
            .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, text(setting.description + "\nClick to change"))));
    }

    public static void broadcast(ServerWorld world, Text message) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            player.sendMessage(message, false);
        }
    }
}

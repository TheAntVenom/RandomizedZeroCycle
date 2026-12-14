package com.rzc.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.rzc.RandomizedZeroCycle;
import com.rzc.config.Config;
import com.rzc.config.MarkerColor;
import com.rzc.config.Mode;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.MutableText;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import static com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg;
import static com.mojang.brigadier.arguments.DoubleArgumentType.getDouble;
import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
import static com.rzc.command.Messages.prefix;
import static com.rzc.command.Messages.text;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/**
 * The /rzc command. Every setting works the same way: with no value it explains itself, with one it changes.
 * Words are described in tab completion by {@link WordHelp}, values by the suggestions here.
 */
public final class RzcCommand {
    private static final Config DEFAULTS = new Config();

    private RzcCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("rzc")
            .executes(context -> showOverview(context.getSource()))
            .then(literal("reload").executes(context -> reload(context.getSource())))
            .then(modeNode())
            .then(settingNode(Setting.SPAWN_HEIGHT)
                .then(argument("height", integer(0, Config.MAX_HEIGHT))
                    .suggests(values((source, config) -> options(
                        config.spawnHeight, "Current",
                        DEFAULTS.spawnHeight, "Vanilla")))
                    .executes(context -> change(context.getSource(), Setting.SPAWN_HEIGHT,
                        config -> config.spawnHeight = getInteger(context, "height")))))
            .then(settingNode(Setting.Y_OFFSET)
                .then(argument("blocks", integer(-Config.MAX_Y_OFFSET, Config.MAX_Y_OFFSET))
                    .suggests(values((source, config) -> options(
                        config.yOffset, "Current",
                        DEFAULTS.yOffset, "Vanilla",
                        -10, "10 blocks lower",
                        10, "10 blocks higher")))
                    .executes(context -> change(context.getSource(), Setting.Y_OFFSET,
                        config -> config.yOffset = getInteger(context, "blocks")))))
            .then(toggleNode(Setting.SPAWN_MSG, (config, on) -> config.spawnMsg = on))
            .then(toggleNode(Setting.DEATH_MSG, (config, on) -> config.deathMsg = on))
            .then(toggleNode(Setting.NODE_MARKER, (config, on) -> config.nodeMarker = on)
                .then(colorNode()))
        );
    }

    private static LiteralArgumentBuilder<ServerCommandSource> settingNode(Setting setting) {
        return literal(setting.label).executes(context -> explain(context.getSource(), setting));
    }

    private static LiteralArgumentBuilder<ServerCommandSource> toggleNode(Setting setting, BiConsumer<Config, Boolean> setter) {
        return settingNode(setting)
            .then(literal("on").executes(context -> change(context.getSource(), setting, config -> setter.accept(config, true))))
            .then(literal("off").executes(context -> change(context.getSource(), setting, config -> setter.accept(config, false))));
    }

    private static LiteralArgumentBuilder<ServerCommandSource> modeNode() {
        LiteralArgumentBuilder<ServerCommandSource> node = settingNode(Setting.MODE);
        for (Mode mode : Mode.values()) {
            LiteralArgumentBuilder<ServerCommandSource> modeNode = literal(mode.name())
                .executes(context -> change(context.getSource(), Setting.MODE, config -> config.mode = mode));
            if (mode == Mode.FullyRandom) {
                addRingArguments(modeNode);
            } else if (mode == Mode.ChooseXZ) {
                addPositionArguments(modeNode);
            }
            node.then(modeNode);
        }
        return node;
    }

    private static void addRingArguments(LiteralArgumentBuilder<ServerCommandSource> node) {
        node.then(argument("min", doubleArg(0.0, Config.MAX_DISTANCE))
            .suggests(values((source, config) -> options(
                Mode.number(config.randomRingMin), "Current closest distance",
                Mode.number(DEFAULTS.randomRingMin), "Default closest distance")))
            .then(argument("max", doubleArg(0.0, Config.MAX_DISTANCE))
                .suggests(values((source, config) -> options(
                    Mode.number(config.randomRingMax), "Current furthest distance",
                    Mode.number(DEFAULTS.randomRingMax), "Default furthest distance")))
                .executes(context -> {
                    double min = getDouble(context, "min");
                    double max = getDouble(context, "max");
                    if (min > max) {
                        context.getSource().sendError(text("The first distance can't be larger than the second."));
                        return 0;
                    }
                    return change(context.getSource(), Setting.MODE, config -> {
                        config.mode = Mode.FullyRandom;
                        config.randomRingMin = min;
                        config.randomRingMax = max;
                    });
                })));
    }

    private static void addPositionArguments(LiteralArgumentBuilder<ServerCommandSource> node) {
        node.then(argument("x", doubleArg(-Config.MAX_DISTANCE, Config.MAX_DISTANCE))
            .suggests(values((source, config) -> options(
                Mode.number(config.chooseX), "Current X",
                MathHelper.floor(source.getPosition().x), "Your X")))
            .then(argument("z", doubleArg(-Config.MAX_DISTANCE, Config.MAX_DISTANCE))
                .suggests(values((source, config) -> options(
                    Mode.number(config.chooseZ), "Current Z",
                    MathHelper.floor(source.getPosition().z), "Your Z")))
                .executes(context -> change(context.getSource(), Setting.MODE, config -> {
                    config.mode = Mode.ChooseXZ;
                    config.chooseX = getDouble(context, "x");
                    config.chooseZ = getDouble(context, "z");
                }))));
    }

    private static LiteralArgumentBuilder<ServerCommandSource> colorNode() {
        return literal("color")
            .executes(context -> explain(context.getSource(), Setting.NODE_MARKER))
            .then(argument("color", StringArgumentType.greedyString())
                .suggests((context, builder) -> {
                    MarkerColor.PRESETS.forEach((name, hex) -> {
                        if (name.startsWith(builder.getRemaining().toLowerCase())) {
                            MutableText label = text("#" + hex);
                            // Black would be unreadable on the dark background.
                            if (!name.equals("black")) {
                                label.styled(style -> style.withColor(TextColor.fromRgb(MarkerColor.toRgb(hex))));
                            }
                            builder.suggest(name, label);
                        }
                    });
                    return builder.buildFuture();
                })
                .executes(context -> {
                    String color = MarkerColor.parse(StringArgumentType.getString(context, "color"));
                    if (color == null) {
                        context.getSource().sendError(text("Use a color name, a hex code like FF8000, or three numbers from 0 to 255."));
                        return 0;
                    }
                    return change(context.getSource(), Setting.NODE_MARKER, config -> config.nodeMarkerColor = color);
                }));
    }

    private static int showOverview(ServerCommandSource source) {
        String version = FabricLoader.getInstance().getModContainer(RandomizedZeroCycle.MOD_ID)
            .map(mod -> mod.getMetadata().getVersion().getFriendlyString())
            .orElse("");
        source.sendFeedback(prefix().append(text("Randomized Zero Cycle " + version, Formatting.AQUA)), false);
        for (Setting setting : Setting.values()) {
            source.sendFeedback(text("  ").append(Messages.setting(setting, Config.get())), false);
        }
        source.sendFeedback(text("  Click a setting to change it, or hover for details.", Formatting.GRAY), false);
        return 1;
    }

    private static int explain(ServerCommandSource source, Setting setting) {
        source.sendFeedback(prefix().append(Messages.setting(setting, Config.get())), false);
        source.sendFeedback(text("  " + setting.description, Formatting.GRAY), false);
        return 1;
    }

    private static int change(ServerCommandSource source, Setting setting, Consumer<Config> change) {
        Config config = Config.get();
        change.accept(config);
        config.save();
        source.sendFeedback(Messages.changed(setting, config), false);
        return 1;
    }

    private static int reload(ServerCommandSource source) {
        if (!Config.load()) {
            source.sendError(text("The config file couldn't be read, so nothing changed. The game log says why."));
            return 0;
        }
        source.sendFeedback(prefix().append(text("Reloaded the config file.", Formatting.GREEN)), false);
        return 1;
    }

    /** Suggests a set of values, each with a short description. */
    private static SuggestionProvider<ServerCommandSource> values(
        BiFunction<ServerCommandSource, Config, Map<String, String>> options) {
        return (context, builder) -> {
            options.apply(context.getSource(), Config.get()).forEach((value, description) -> {
                if (value.startsWith(builder.getRemaining())) {
                    builder.suggest(value, text(description));
                }
            });
            return builder.buildFuture();
        };
    }

    /** Takes value, description, value, description... Values that coincide are merged into one. */
    private static Map<String, String> options(Object... valuesAndDescriptions) {
        Map<String, String> options = new LinkedHashMap<>();
        for (int i = 0; i < valuesAndDescriptions.length; i += 2) {
            options.merge(String.valueOf(valuesAndDescriptions[i]), (String) valuesAndDescriptions[i + 1], (a, b) -> a + ", " + b);
        }
        return options;
    }
}

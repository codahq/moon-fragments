package me.bendy.moonfragments.command;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import me.bendy.moonfragments.CommonConfig;
import me.bendy.moonfragments.Config;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.electronwill.nightconfig.core.UnmodifiableConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * {@code /moonfragments config}: lists every setting in {@code moonfragments-server.toml} and
 * {@code moonfragments-common.toml}.<br>
 * {@code /moonfragments config <setting>}: shows one setting, its default and range.<br>
 * {@code /moonfragments config <setting> <value|default>}: changes it and saves the file.
 *
 * <p>A setting is named by its key alone (e.g. {@code explosionPower}); the file's sections are not part of the
 * command, so every key must be unique across both files. The subcommands are built from the config specs, so new
 * options get them automatically. Server settings apply at once; common settings shape tags, so they apply after
 * {@code /reload}. Needs permission level 3 (admin).
 */
final class ConfigCommand {
    /** One option: its value, the spec that saves it, and whether it only applies after {@code /reload}. */
    private record Setting(ModConfigSpec spec, ModConfigSpec.ConfigValue<?> value, boolean needsReload,
            ArgumentType<?> argument, Class<?> type) {
        String name() {
            List<String> path = value.getPath();
            return path.get(path.size() - 1);
        }
    }

    static LiteralArgumentBuilder<CommandSourceStack> build() {
        List<Setting> settings = new ArrayList<>();
        collect(Config.SPEC, false, settings);
        collect(CommonConfig.SPEC, true, settings);

        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("config")
                .requires(Commands.hasPermission(Commands.LEVEL_ADMINS))
                .executes(ctx -> list(ctx.getSource(), settings));
        Set<String> names = new HashSet<>();
        for (Setting setting : settings) {
            if (!names.add(setting.name())) {
                throw new IllegalStateException("Two config settings share the name '" + setting.name()
                        + "'. Setting names must be unique across moonfragments-server.toml and moonfragments-common.toml.");
            }
            root.then(Commands.literal(setting.name())
                    .executes(ctx -> show(ctx.getSource(), setting))
                    .then(Commands.literal("default")
                            .executes(ctx -> set(ctx.getSource(), setting, setting.value().getDefault())))
                    .then(Commands.argument("value", setting.argument())
                            .executes(ctx -> set(ctx.getSource(), setting, ctx.getArgument("value", setting.type())))));
        }
        return root;
    }

    private static void collect(ModConfigSpec spec, boolean needsReload, List<Setting> out) {
        collect(spec, spec.getValues(), needsReload, out);
    }

    @SuppressWarnings("deprecation") // valueMap() is what ModConfigSpec itself walks
    private static void collect(ModConfigSpec spec, UnmodifiableConfig values, boolean needsReload, List<Setting> out) {
        for (Object entry : values.valueMap().values()) {
            if (entry instanceof UnmodifiableConfig inner) {
                collect(spec, inner, needsReload, out);
            } else if (entry instanceof ModConfigSpec.BooleanValue value) {
                out.add(new Setting(spec, value, needsReload, BoolArgumentType.bool(), Boolean.class));
            } else if (entry instanceof ModConfigSpec.IntValue value) {
                ModConfigSpec.Range<Integer> range = value.getSpec().getRange();
                out.add(new Setting(spec, value, needsReload,
                        IntegerArgumentType.integer(range.getMin(), range.getMax()), Integer.class));
            } else if (entry instanceof ModConfigSpec.DoubleValue value) {
                ModConfigSpec.Range<Double> range = value.getSpec().getRange();
                out.add(new Setting(spec, value, needsReload,
                        DoubleArgumentType.doubleArg(range.getMin(), range.getMax()), Double.class));
            }
            // Other value types (strings, lists, enums) have no option here yet; add a branch when one appears.
        }
    }

    private static int list(CommandSourceStack source, List<Setting> settings) {
        MutableComponent text = Component.translatable("commands.moonfragments.config.list");
        for (Setting setting : settings) {
            text.append("\n").append(line(setting));
        }
        source.sendSuccess(() -> text, false);
        return settings.size();
    }

    private static int show(CommandSourceStack source, Setting setting) {
        ModConfigSpec.ValueSpec spec = setting.value().getSpec();
        MutableComponent text = line(setting)
                .append(Component.translatable("commands.moonfragments.config.default", format(setting.value().getDefault()))
                        .withStyle(ChatFormatting.GRAY));
        Object min = null;
        Object max = null;
        if (setting.type() == Integer.class) {
            ModConfigSpec.Range<Integer> range = spec.getRange();
            min = range.getMin();
            max = range.getMax();
        } else if (setting.type() == Double.class) {
            ModConfigSpec.Range<Double> range = spec.getRange();
            min = range.getMin();
            max = range.getMax();
        }
        if (min != null) {
            text.append(Component.translatable("commands.moonfragments.config.range", format(min), format(max))
                    .withStyle(ChatFormatting.GRAY));
        }
        if (spec.getComment() != null) {
            text.append(Component.literal("\n" + spec.getComment()).withStyle(ChatFormatting.GRAY));
        }
        source.sendSuccess(() -> text, false);
        return 1;
    }

    @SuppressWarnings("unchecked")
    private static int set(CommandSourceStack source, Setting setting, Object value) {
        ((ModConfigSpec.ConfigValue<Object>) setting.value()).set(value);
        setting.spec().save();
        source.sendSuccess(() -> Component.translatable("commands.moonfragments.config.set", setting.name(), format(value)), true);
        if (setting.needsReload()) {
            source.sendSuccess(() -> Component.translatable("commands.moonfragments.config.reload_hint")
                    .withStyle(ChatFormatting.YELLOW), false);
        }
        return 1;
    }

    private static MutableComponent line(Setting setting) {
        return Component.literal(setting.name()).withStyle(ChatFormatting.AQUA)
                .append(Component.literal(" = ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(format(setting.value().get())).withStyle(ChatFormatting.WHITE));
    }

    private static String format(Object value) {
        return String.valueOf(value);
    }

    private ConfigCommand() {
    }
}

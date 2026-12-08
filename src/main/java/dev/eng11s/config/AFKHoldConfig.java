package dev.eng11s.config;

import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;

import java.nio.file.Path;
import java.util.Locale;

public class AFKHoldConfig {

    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("afkhold.json");

    public static final ConfigClassHandler<AFKHoldConfig> HANDLER = ConfigClassHandler.createBuilder(AFKHoldConfig.class)
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(CONFIG_PATH)
                    .build())
            .build();

    @SerialEntry
    public boolean muteWhenAfk = false;
    @SerialEntry
    public boolean kickOnDamageWhenAfk = false;
    @SerialEntry
    public boolean kickOnTotemPopWhenAfk = false;
    @SerialEntry
    public boolean autoclickerMode = false;
    @SerialEntry
    public int autoclickerDelay = 100;
    @SerialEntry
    public boolean autoEat = false;
    @SerialEntry
    public AutoEatMode autoEatMode = AutoEatMode.AUTOMATIC;
    @SerialEntry
    public int autoEatSlot = 1;
    @SerialEntry
    public int autoEatHunger = 16;

    public static AFKHoldConfig get() {
        return HANDLER.instance();
    }

    public static void load() {
        HANDLER.load();
    }

    public static void save() {
        HANDLER.save();
    }

    public static Screen createScreen(Screen parent) {
        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("afkhold.config.title"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("afkhold.config.category.general"))
                        .tooltip(Component.translatable("afkhold.config.category.general.tooltip"))
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("afkhold.config.group.general"))
                                .description(OptionDescription.of(Component.translatable("afkhold.config.group.general.description")))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("afkhold.config.general.mute_when_afk"))
                                        .description(OptionDescription.of(Component.translatable("afkhold.config.general.mute_when_afk.description")))
                                        .binding(
                                                false,
                                                () -> get().muteWhenAfk,
                                                newVal -> get().muteWhenAfk = newVal
                                        )
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("afkhold.config.general.kick_on_damage"))
                                        .description(OptionDescription.of(Component.translatable("afkhold.config.general.kick_on_damage.description")))
                                        .binding(
                                                false,
                                                () -> get().kickOnDamageWhenAfk,
                                                newVal -> get().kickOnDamageWhenAfk = newVal
                                        )
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("afkhold.config.general.kick_on_totem"))
                                        .description(OptionDescription.of(Component.translatable("afkhold.config.general.kick_on_totem.description")))
                                        .binding(
                                                false,
                                                () -> get().kickOnTotemPopWhenAfk,
                                                newVal -> get().kickOnTotemPopWhenAfk = newVal
                                        )
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("afkhold.config.group.autoclicker"))
                                .description(OptionDescription.of(Component.translatable("afkhold.config.group.autoclicker.description")))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("afkhold.config.autoclicker.autoclicker_mode"))
                                        .description(OptionDescription.of(Component.translatable("afkhold.config.autoclicker.autoclicker_mode.description")))
                                        .binding(
                                                false,
                                                () -> get().autoclickerMode,
                                                newVal -> get().autoclickerMode = newVal
                                        )
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .option(Option.<Integer>createBuilder()
                                        .name(Component.translatable("afkhold.config.autoclicker.autoclicker_delay"))
                                        .description(OptionDescription.of(Component.translatable("afkhold.config.autoclicker.autoclicker_delay.description")))
                                        .binding(
                                                100,
                                                () -> get().autoclickerDelay,
                                                newVal -> get().autoclickerDelay = newVal
                                        )
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                                .range(50, 10000)
                                                .step(10)
                                                .formatValue(val -> Component.literal(val + " ms")))
                                        .build())
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("afkhold.config.group.autoeat"))
                                .description(OptionDescription.of(Component.translatable("afkhold.config.group.autoeat.description")))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("afkhold.config.autoeat.enabled"))
                                        .description(OptionDescription.of(Component.translatable("afkhold.config.autoeat.enabled.description")))
                                        .binding(
                                                false,
                                                () -> get().autoEat,
                                                newVal -> get().autoEat = newVal
                                        )
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .option(Option.<AutoEatMode>createBuilder()
                                        .name(Component.translatable("afkhold.config.autoeat.mode"))
                                        .description(OptionDescription.of(Component.translatable("afkhold.config.autoeat.mode.description")))
                                        .binding(
                                                AutoEatMode.AUTOMATIC,
                                                () -> get().autoEatMode,
                                                newVal -> get().autoEatMode = newVal
                                        )
                                        .controller(opt -> EnumControllerBuilder.create(opt)
                                                .enumClass(AutoEatMode.class)
                                                .formatValue(mode -> Component.translatable("afkhold.config.autoeat.mode." + mode.name().toLowerCase(Locale.ROOT))))
                                        .build())
                                .option(Option.<Integer>createBuilder()
                                        .name(Component.translatable("afkhold.config.autoeat.slot"))
                                        .description(OptionDescription.of(Component.translatable("afkhold.config.autoeat.slot.description")))
                                        .binding(
                                                1,
                                                () -> get().autoEatSlot,
                                                newVal -> get().autoEatSlot = newVal
                                        )
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                                .range(1, 9)
                                                .step(1)
                                                .formatValue(val -> Component.translatable("afkhold.config.autoeat.slot.value", val)))
                                        .build())
                                .option(Option.<Integer>createBuilder()
                                        .name(Component.translatable("afkhold.config.autoeat.hunger"))
                                        .description(OptionDescription.of(Component.translatable("afkhold.config.autoeat.hunger.description")))
                                        .binding(
                                                16,
                                                () -> get().autoEatHunger,
                                                newVal -> get().autoEatHunger = newVal
                                        )
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                                .range(1, 19)
                                                .step(1)
                                                .formatValue(val -> Component.literal(val + " / 20")))
                                        .build())
                                .build())
                        .build())
                .save(AFKHoldConfig::save)
                .build()
                .generateScreen(parent);
    }
}

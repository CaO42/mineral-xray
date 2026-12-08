package com.mineralxray.mineralxray;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class MineralXRayConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue SCAN_RADIUS = BUILDER
            .comment("Radius (in blocks) around the player to scan for whitelisted ores while ore x-ray is enabled.")
            .defineInRange("scanRadius", 24, 4, 64);

    public static final ModConfigSpec.IntValue RESCAN_INTERVAL_TICKS = BUILDER
            .comment("How often (in client ticks) to rescan nearby ores while ore x-ray is enabled.")
            .defineInRange("rescanIntervalTicks", 20, 5, 200);

    public static final ModConfigSpec.BooleanValue TRANSPARENT_MODE_DEFAULT = BUILDER
            .comment("If true, transparent-terrain mode starts enabled when the game loads (still toggleable with its keybind).")
            .define("transparentModeDefault", false);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ORE_WHITELIST = BUILDER
            .comment(
                    "Mineral whitelist. Each entry is either a block id (minecraft:diamond_ore)",
                    "or a block tag prefixed with # (#c:ores, #minecraft:diamond_ores).",
                    "Tags are resolved at runtime; unknown ids/tags are ignored.",
                    "Entries listed in oreWhitelistDisabled are kept here but ignored until re-enabled."
            )
            .defineListAllowEmpty(
                    "oreWhitelist",
                    List.of(
                            "#c:ores",
                            "minecraft:coal_ore",
                            "minecraft:deepslate_coal_ore",
                            "minecraft:iron_ore",
                            "minecraft:deepslate_iron_ore",
                            "minecraft:copper_ore",
                            "minecraft:deepslate_copper_ore",
                            "minecraft:gold_ore",
                            "minecraft:deepslate_gold_ore",
                            "minecraft:redstone_ore",
                            "minecraft:deepslate_redstone_ore",
                            "minecraft:emerald_ore",
                            "minecraft:deepslate_emerald_ore",
                            "minecraft:lapis_ore",
                            "minecraft:deepslate_lapis_ore",
                            "minecraft:diamond_ore",
                            "minecraft:deepslate_diamond_ore",
                            "minecraft:nether_gold_ore",
                            "minecraft:nether_quartz_ore",
                            "minecraft:ancient_debris"
                    ),
                    () -> "",
                    obj -> obj instanceof String s && !s.isBlank()
            );

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ORE_WHITELIST_DISABLED = BUILDER
            .comment(
                    "Subset of oreWhitelist entries that are temporarily disabled.",
                    "They stay in oreWhitelist but are ignored by x-ray / transparent terrain until toggled back on.",
                    "Added in 1.2.0; empty by default (all whitelist entries enabled)."
            )
            .defineListAllowEmpty(
                    "oreWhitelistDisabled",
                    List.of(),
                    () -> "",
                    obj -> obj instanceof String s && !s.isBlank()
            );

    public static final ModConfigSpec SPEC = BUILDER.build();

    private MineralXRayConfig() {}
}

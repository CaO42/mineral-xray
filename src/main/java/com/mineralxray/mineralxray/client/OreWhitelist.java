package com.mineralxray.mineralxray.client;

import com.mineralxray.mineralxray.MineralXRayConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Set;

/**
 * Resolves enabled whitelist entries into a flat Block set for O(1) membership checks.
 * Tag entries are expanded at reload (and again when tags update).
 */
public final class OreWhitelist {
    private static final Set<Block> BLOCKS = new HashSet<>();
    private static final Set<String> DISABLED = new HashSet<>();
    private static boolean loaded = false;

    private OreWhitelist() {}

    public static synchronized void reload() {
        BLOCKS.clear();
        DISABLED.clear();
        for (String disabled : MineralXRayConfig.ORE_WHITELIST_DISABLED.get()) {
            if (disabled != null && !disabled.isBlank()) {
                DISABLED.add(disabled.trim());
            }
        }
        for (String entry : MineralXRayConfig.ORE_WHITELIST.get()) {
            if (entry == null || entry.isBlank()) {
                continue;
            }
            String trimmed = entry.trim();
            if (DISABLED.contains(trimmed)) {
                continue;
            }
            if (trimmed.startsWith("#")) {
                ResourceLocation id = ResourceLocation.tryParse(trimmed.substring(1));
                if (id != null) {
                    TagKey<Block> tag = TagKey.create(BuiltInRegistries.BLOCK.key(), id);
                    for (Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) {
                        BLOCKS.add(holder.value());
                    }
                }
            } else {
                ResourceLocation id = ResourceLocation.tryParse(trimmed);
                if (id != null && BuiltInRegistries.BLOCK.containsKey(id)) {
                    BLOCKS.add(BuiltInRegistries.BLOCK.get(id));
                }
            }
        }
        loaded = true;
    }

    public static boolean containsBlock(Block block) {
        if (!loaded) {
            reload();
        }
        return BLOCKS.contains(block);
    }

    public static boolean isWhitelisted(BlockState state) {
        return containsBlock(state.getBlock());
    }

    /** True if the section palette might include any enabled whitelist block. */
    public static boolean sectionMayContainOres(net.minecraft.world.level.chunk.LevelChunkSection section) {
        if (!loaded) {
            reload();
        }
        if (BLOCKS.isEmpty() || section.hasOnlyAir()) {
            return false;
        }
        return section.maybeHas(state -> !state.isAir() && BLOCKS.contains(state.getBlock()));
    }

    public static boolean isEntryDisabled(String entry) {
        if (!loaded) {
            reload();
        }
        return DISABLED.contains(entry);
    }

    public static int enabledBlockCount() {
        if (!loaded) {
            reload();
        }
        return BLOCKS.size();
    }
}

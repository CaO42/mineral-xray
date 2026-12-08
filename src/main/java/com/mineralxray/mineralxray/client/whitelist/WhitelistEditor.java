package com.mineralxray.mineralxray.client.whitelist;

import com.mineralxray.mineralxray.MineralXRay;
import com.mineralxray.mineralxray.MineralXRayConfig;
import com.mineralxray.mineralxray.client.OreWhitelist;
import com.mineralxray.mineralxray.client.OreXRayRenderer;
import com.mineralxray.mineralxray.client.XRayState;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Mutates the ore whitelist / disabled set live and persists them.
 */
public final class WhitelistEditor {
    /**
     * Number of SPEC.save() calls whose following ModConfigEvent.Reloading
     * should be treated as an echo (already applied in this class).
     */
    private static int pendingSelfSaveEchoes = 0;

    private WhitelistEditor() {}

    /** @return true if this reload was caused by {@link #apply} and should be ignored. */
    public static boolean consumeSelfSaveEcho() {
        if (pendingSelfSaveEchoes > 0) {
            pendingSelfSaveEchoes--;
            return true;
        }
        return false;
    }

    public static List<WhitelistEntry> entries() {
        Set<String> disabled = disabledSet();
        List<WhitelistEntry> out = new ArrayList<>();
        for (String id : MineralXRayConfig.ORE_WHITELIST.get()) {
            if (id == null || id.isBlank()) {
                continue;
            }
            String trimmed = id.trim();
            out.add(new WhitelistEntry(trimmed, !disabled.contains(trimmed)));
        }
        return out;
    }

    private static Set<String> disabledSet() {
        Set<String> disabled = new HashSet<>();
        for (String s : MineralXRayConfig.ORE_WHITELIST_DISABLED.get()) {
            if (s != null && !s.isBlank()) {
                disabled.add(s.trim());
            }
        }
        return disabled;
    }

    private static List<String> whitelistIds() {
        List<String> list = new ArrayList<>();
        for (String s : MineralXRayConfig.ORE_WHITELIST.get()) {
            if (s != null && !s.isBlank()) {
                list.add(s.trim());
            }
        }
        return list;
    }

    public static boolean addBlockId(String blockId) {
        if (blockId == null || blockId.isBlank()) {
            return false;
        }
        String id = blockId.trim();
        List<String> list = whitelistIds();
        if (list.stream().anyMatch(s -> s.equalsIgnoreCase(id))) {
            // Re-enable if it was disabled
            Set<String> disabled = disabledSet();
            if (disabled.remove(id)) {
                apply(list, disabled);
                return true;
            }
            return false;
        }
        list.add(id);
        apply(list, disabledSet());
        return true;
    }

    public static boolean addFromItemStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Block block = Block.byItem(stack.getItem());
        if (block == Blocks.AIR) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        if (key == null) {
            return false;
        }
        return addBlockId(key.toString());
    }

    public static boolean removeAt(int index) {
        List<String> list = whitelistIds();
        if (index < 0 || index >= list.size()) {
            return false;
        }
        String removed = list.remove(index);
        Set<String> disabled = disabledSet();
        disabled.remove(removed);
        apply(list, disabled);
        return true;
    }

    public static boolean toggleEnabledAt(int index) {
        List<String> list = whitelistIds();
        if (index < 0 || index >= list.size()) {
            return false;
        }
        String id = list.get(index);
        Set<String> disabled = disabledSet();
        if (disabled.contains(id)) {
            disabled.remove(id);
        } else {
            disabled.add(id);
        }
        apply(list, disabled);
        return true;
    }

    private static void apply(List<String> whitelist, Set<String> disabled) {
        // Keep disabled list only for ids that still exist in the whitelist
        Set<String> whitelistSet = new HashSet<>(whitelist);
        List<String> disabledList = disabled.stream().filter(whitelistSet::contains).sorted().toList();

        MineralXRayConfig.ORE_WHITELIST.set(List.copyOf(whitelist));
        MineralXRayConfig.ORE_WHITELIST_DISABLED.set(disabledList);
        pendingSelfSaveEchoes++;
        MineralXRayConfig.SPEC.save();
        OreWhitelist.reload();

        Minecraft mc = Minecraft.getInstance();
        // Rebuild the X overlay immediately so the mesh is never left empty for a frame.
        OreXRayRenderer.refreshAfterWhitelistChange(mc);
        // One chunk rebuild only (do not also request a deferred allChanged).
        if (XRayState.isTransparentTerrainEnabled() && mc.levelRenderer != null) {
            mc.levelRenderer.allChanged();
        }
        MineralXRay.LOGGER.info("Ore whitelist updated ({} entries, {} disabled)", whitelist.size(), disabledList.size());
    }
}

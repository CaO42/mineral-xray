package com.mineralxray.mineralxray.client.whitelist;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Resolves a display ItemStack for whitelist rows (block ids and tags).
 */
public final class WhitelistIcons {
    private WhitelistIcons() {}

    public static ItemStack iconFor(String entry) {
        if (entry == null || entry.isBlank()) {
            return ItemStack.EMPTY;
        }
        String trimmed = entry.trim();
        if (trimmed.startsWith("#")) {
            return iconForTag(trimmed.substring(1));
        }
        ResourceLocation id = ResourceLocation.tryParse(trimmed);
        if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) {
            return new ItemStack(Items.BARRIER);
        }
        Block block = BuiltInRegistries.BLOCK.get(id);
        ItemStack stack = new ItemStack(block.asItem());
        if (stack.isEmpty()) {
            return new ItemStack(Items.BARRIER);
        }
        return stack;
    }

    private static ItemStack iconForTag(String tagPath) {
        ResourceLocation id = ResourceLocation.tryParse(tagPath);
        if (id == null) {
            return new ItemStack(Items.NAME_TAG);
        }
        TagKey<Block> tag = TagKey.create(BuiltInRegistries.BLOCK.key(), id);
        for (Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) {
            Block block = holder.value();
            if (block != Blocks.AIR) {
                ItemStack stack = new ItemStack(block.asItem());
                if (!stack.isEmpty()) {
                    return stack;
                }
            }
        }
        return new ItemStack(Items.NAME_TAG);
    }
}

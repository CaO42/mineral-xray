package com.mineralxray.mineralxray.client.jei;

import com.mineralxray.mineralxray.client.whitelist.WhitelistEditor;
import com.mineralxray.mineralxray.client.whitelist.WhitelistPanel;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Optional;

/**
 * Accepts JEI ingredient drags onto the mineral whitelist panel.
 */
@SuppressWarnings({"rawtypes", "unchecked"})
public final class WhitelistGhostIngredientHandler implements IGhostIngredientHandler<AbstractContainerScreen> {

    @Override
    public <I> List<Target<I>> getTargetsTyped(
            AbstractContainerScreen gui,
            ITypedIngredient<I> ingredient,
            boolean doStart
    ) {
        if (!JeiCompat.shouldShowWhitelistPanel()) {
            return List.of();
        }
        Optional<ItemStack> stackOpt = ingredient.getItemStack();
        if (stackOpt.isEmpty()) {
            return List.of();
        }
        ItemStack stack = stackOpt.get();
        Block block = Block.byItem(stack.getItem());
        if (block == Blocks.AIR) {
            return List.of();
        }

        Rect2i area = WhitelistPanel.absoluteBounds(gui);
        return List.of(new Target<>() {
            @Override
            public Rect2i getArea() {
                return area;
            }

            @Override
            public void accept(I ghostIngredient) {
                if (ghostIngredient instanceof ItemStack itemStack) {
                    WhitelistEditor.addFromItemStack(itemStack);
                } else {
                    WhitelistEditor.addFromItemStack(stack);
                }
            }
        });
    }

    @Override
    public void onComplete() {
        // no-op
    }
}

package com.temog.unnamedanimalmod.common.item;

import com.temog.unnamedanimalmod.CapybaraTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Capybara equivalent of vanilla 1.20.5 Wolf Armor. Dyeing uses the vanilla
 * base + tintable-overlay system: implementing {@link DyeableLeatherItem}
 * (colour = "display.color" RGB NBT) makes the vanilla armor-dye crafting
 * recipe (with colour mixing) and {@code CauldronInteraction.DYED_ITEM}
 * washing apply automatically — no custom recipe code.
 */
public class CapybaraArmorItem extends Item implements DyeableLeatherItem {
    public static final int MAX_DURABILITY = 64;
    public static final int REPAIR_PER_USE = 8;

    public CapybaraArmorItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return isRepairMaterial(repair);
    }

    /**
     * Uses armadillo scutes when a backport/mod supplies the shared scute tag;
     * otherwise bricks are the standalone 1.20.1 fallback.
     */
    public static boolean isRepairMaterial(ItemStack stack) {
        boolean armadilloScutesAvailable = BuiltInRegistries.ITEM
                .getTag(CapybaraTags.ARMADILLO_SCUTES)
                .filter(scutes -> scutes.size() > 0)
                .isPresent();
        return armadilloScutesAvailable
                ? stack.is(CapybaraTags.ARMADILLO_SCUTES)
                : stack.is(Items.BRICK);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    // Forge IForgeItem extension; wolf armor is likewise not enchantable in survival.
    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }
}

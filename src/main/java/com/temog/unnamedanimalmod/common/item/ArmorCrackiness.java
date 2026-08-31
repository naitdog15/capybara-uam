package com.temog.unnamedanimalmod.common.item;

import net.minecraft.world.item.ItemStack;

/**
 * Wolf-armor crack stages, expressed as fractions of max durability so the
 * thresholds survive Unbreaking or durability changes: at 64 max these are the
 * verified vanilla break points of remaining durability 60 / 44 / 20.
 */
public enum ArmorCrackiness {
    NONE, LOW, MEDIUM, HIGH;

    public static ArmorCrackiness of(ItemStack stack) {
        if (!stack.isDamageableItem() || stack.getMaxDamage() <= 0) {
            return NONE;
        }
        float remaining = (stack.getMaxDamage() - stack.getDamageValue()) / (float) stack.getMaxDamage();
        if (remaining <= 0.3125f) return HIGH;
        if (remaining <= 0.6875f) return MEDIUM;
        if (remaining <= 0.9375f) return LOW;
        return NONE;
    }
}

package com.temog.unnamedanimalmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class CapybaraTags {
    public static final TagKey<Item> CAPYBARA_FOOD =
            ItemTags.create(CapybaraUAM.rl("capybara_food"));
    public static final TagKey<Item> ARMADILLO_SCUTES =
            ItemTags.create(CapybaraUAM.rl("armadillo_scutes"));
    public static final TagKey<Block> CAPYBARAS_SPAWN_ON =
            BlockTags.create(CapybaraUAM.rl("capybaras_spawn_on"));
    // 1.20.1 stand-in for vanilla 1.20.5's minecraft:bypasses_wolf_armor
    public static final TagKey<DamageType> BYPASSES_CAPYBARA_ARMOR =
            TagKey.create(Registries.DAMAGE_TYPE, CapybaraUAM.rl("bypasses_capybara_armor"));
}

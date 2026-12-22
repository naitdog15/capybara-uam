package com.temog.unnamedanimalmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class CapybaraTags {
    public static final TagKey<Item> CAPYBARA_FOOD =
            ItemTags.create(UAMCapybaras.rl("capybara_food"));
    // Heal/taming food is CAPYBARA_FOOD (melon); this is what feeding it can breed/grow (an alternative to the mud-bath route)
    public static final TagKey<Item> CAPYBARA_BREEDING_FOOD =
            ItemTags.create(UAMCapybaras.rl("capybara_breeding_food"));
    public static final TagKey<Item> ARMADILLO_SCUTES =
            ItemTags.create(UAMCapybaras.rl("armadillo_scutes"));
    public static final TagKey<Block> CAPYBARAS_SPAWN_ON =
            BlockTags.create(UAMCapybaras.rl("capybaras_spawn_on"));
    // Blocks a capybara will walk to and wallow in (mud baths); other mods can add their own mud
    public static final TagKey<Block> MUD_BATH_SPOTS =
            BlockTags.create(UAMCapybaras.rl("mud_bath_spots"));
    // Entity types that never snap onto a capybara, whatever their size
    public static final TagKey<EntityType<?>> CANNOT_RIDE_CAPYBARA =
            TagKey.create(Registries.ENTITY_TYPE, UAMCapybaras.rl("cannot_ride_capybara"));
    // Modded flyers the auto-detection (FlyingAnimal / flying move control / bat) misses:
    // they sit lower on the back and drop their flying pose while riding
    public static final TagKey<EntityType<?>> RESTS_ON_CAPYBARA_BACK =
            TagKey.create(Registries.ENTITY_TYPE, UAMCapybaras.rl("rests_on_capybara_back"));
    // Small mobs that may perch on an adult capybara's snout (size-gated; pups always may). Building Bridges adds
    // naturalist:duck so its ducklings perch; adult ducks are too big for the seat
    public static final TagKey<EntityType<?>> RESTS_ON_CAPYBARA_SNOUT =
            TagKey.create(Registries.ENTITY_TYPE, UAMCapybaras.rl("rests_on_capybara_snout"));
    // 1.20.1 stand-in for vanilla 1.20.5's minecraft:bypasses_wolf_armor
    public static final TagKey<DamageType> BYPASSES_CAPYBARA_ARMOR =
            TagKey.create(Registries.DAMAGE_TYPE, UAMCapybaras.rl("bypasses_capybara_armor"));
}

package com.temog.unnamedanimalmod.common;

import com.temog.unnamedanimalmod.CapybaraUAM;
import com.temog.unnamedanimalmod.common.item.CapybaraArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ItemRegistry {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CapybaraUAM.MOD_ID);

    public static final RegistryObject<Item> CAPYBARA_SPAWN_EGG = ITEMS.register(
            "capybara_spawn_egg",
            () -> new ForgeSpawnEggItem(EntityRegistry.CAPYBARA, 0x9e5d39, 0x412f24, new Item.Properties())
    );

    public static final RegistryObject<Item> CAPYBARA_ARMOR = ITEMS.register(
            "capybara_armor",
            () -> new CapybaraArmorItem(new Item.Properties().durability(CapybaraArmorItem.MAX_DURABILITY))
    );
}

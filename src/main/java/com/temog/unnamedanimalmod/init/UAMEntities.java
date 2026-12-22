package com.temog.unnamedanimalmod.init;

import com.temog.unnamedanimalmod.UAMCapybaras;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UAMEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, UAMCapybaras.MOD_ID);

    public static final RegistryObject<EntityType<Capybara>> CAPYBARA = create("capybara", EntityType.Builder.of(Capybara::new, MobCategory.CREATURE).sized(0.8f, 1.1f));

    private static <T extends Entity> RegistryObject<EntityType<T>> create(String name, EntityType.Builder<T> builder) {
        return ENTITIES.register(name, () -> builder.build(UAMCapybaras.MOD_ID + "." + name));
    }
}

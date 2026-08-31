package com.temog.unnamedanimalmod.common;

import com.temog.unnamedanimalmod.CapybaraUAM;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class EntityRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CapybaraUAM.MOD_ID);

    public static final RegistryObject<EntityType<Capybara>> CAPYBARA =
            ENTITY_TYPES.register("capybara", () ->
                    EntityType.Builder.of(Capybara::new, MobCategory.CREATURE)
                            .sized(0.8f, 1.1f)
                            .build("capybara")
            );
}

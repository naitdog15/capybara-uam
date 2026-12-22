package com.temog.unnamedanimalmod;

import com.temog.unnamedanimalmod.init.UAMEntities;
import com.temog.unnamedanimalmod.init.UAMItems;
import com.temog.unnamedanimalmod.init.UAMSounds;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(UAMCapybaras.MOD_ID)
public class UAMCapybaras {
    public static final String MOD_ID = "uam_capybaras";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public UAMCapybaras() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CapybaraConfig.Common.SPEC);

        UAMEntities.ENTITIES.register(bus);
        UAMSounds.SOUNDS.register(bus);
        UAMItems.ITEMS.register(bus);

        bus.addListener(this::onRegisterAttributes);
        bus.addListener(this::onBuildCreativeTab);
        bus.addListener(this::onCommonSetup);
    }

    public static ResourceLocation rl(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    private void onRegisterAttributes(EntityAttributeCreationEvent event) {
        event.put(UAMEntities.CAPYBARA.get(), Capybara.createAttributes().build());
    }

    private void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(UAMItems.CAPYBARA_SPAWN_EGG.get());
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(UAMItems.CAPYBARA_ARMOR.get());
        }
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> SpawnPlacements.register(
                UAMEntities.CAPYBARA.get(),
                SpawnPlacements.Type.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Capybara::checkCapybaraSpawnRules
        ));

        // enqueueWork makes this map mutation thread-safe against parallel mod setup.
        // DYED_ITEM is vanilla's DyeableLeatherItem wash handler (leather armor uses it).
        event.enqueueWork(() -> CauldronInteraction.WATER.put(
                UAMItems.CAPYBARA_ARMOR.get(), CauldronInteraction.DYED_ITEM));
    }
}

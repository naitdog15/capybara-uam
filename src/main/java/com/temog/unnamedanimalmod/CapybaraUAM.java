package com.temog.unnamedanimalmod;

import com.temog.unnamedanimalmod.common.EntityRegistry;
import com.temog.unnamedanimalmod.common.ItemRegistry;
import com.temog.unnamedanimalmod.common.SoundRegistry;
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

@Mod(CapybaraUAM.MOD_ID)
public class CapybaraUAM {
    public static final String MOD_ID = "capybara_uam";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public CapybaraUAM() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CapybaraConfig.Common.SPEC);

        EntityRegistry.ENTITY_TYPES.register(bus);
        SoundRegistry.SOUND_EVENTS.register(bus);
        ItemRegistry.ITEMS.register(bus);

        bus.addListener(this::onRegisterAttributes);
        bus.addListener(this::onBuildCreativeTab);
        bus.addListener(this::onCommonSetup);
    }

    public static ResourceLocation rl(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    private void onRegisterAttributes(EntityAttributeCreationEvent event) {
        event.put(EntityRegistry.CAPYBARA.get(), Capybara.createAttributes().build());
    }

    private void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ItemRegistry.CAPYBARA_SPAWN_EGG.get());
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ItemRegistry.CAPYBARA_ARMOR.get());
        }
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> SpawnPlacements.register(
                EntityRegistry.CAPYBARA.get(),
                SpawnPlacements.Type.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Capybara::checkCapybaraSpawnRules
        ));

        // enqueueWork makes this map mutation thread-safe against parallel mod setup.
        // DYED_ITEM is vanilla's DyeableLeatherItem wash handler (leather armor uses it).
        event.enqueueWork(() -> CauldronInteraction.WATER.put(
                ItemRegistry.CAPYBARA_ARMOR.get(), CauldronInteraction.DYED_ITEM));
    }
}

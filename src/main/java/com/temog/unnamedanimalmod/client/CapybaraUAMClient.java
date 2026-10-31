package com.temog.unnamedanimalmod.client;

import com.temog.unnamedanimalmod.CapybaraUAM;
import com.temog.unnamedanimalmod.client.model.CapybaraModel;
import com.temog.unnamedanimalmod.client.renderer.CapybaraRenderer;
import com.temog.unnamedanimalmod.common.EntityRegistry;
import com.temog.unnamedanimalmod.common.ItemRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@Mod.EventBusSubscriber(modid = CapybaraUAM.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CapybaraUAMClient {
    public static final ModelLayerLocation CAPYBARA = new ModelLayerLocation(CapybaraUAM.rl("capybara"), "main");
    public static final ModelLayerLocation CAPYBARA_ARMOR = new ModelLayerLocation(CapybaraUAM.rl("capybara"), "armor");
    public static final ModelLayerLocation CAPYBARA_MUD = new ModelLayerLocation(CapybaraUAM.rl("capybara"), "mud");
    public static final ModelLayerLocation CAPYBARA_PUP_MUD = new ModelLayerLocation(CapybaraUAM.rl("capybara"), "pup_mud");
    public static final ModelLayerLocation CAPYBARA_SADDLE = new ModelLayerLocation(CapybaraUAM.rl("capybara"), "saddle");
    public static final ModelLayerLocation CAPYBARA_PUP = new ModelLayerLocation(CapybaraUAM.rl("capybara"), "pup");

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(
                ItemRegistry.CAPYBARA_ARMOR.get(),
                CapybaraUAM.rl("dyed"),
                (stack, level, entity, seed) ->
                        ((DyeableLeatherItem) stack.getItem()).hasCustomColor(stack) ? 1.0f : 0.0f
        ));
    }

    @SubscribeEvent
    public static void registerEntityLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CAPYBARA, CapybaraModel::getLayerDefinition);
        event.registerLayerDefinition(CAPYBARA_ARMOR, CapybaraModel::getArmorLayerDefinition);
        event.registerLayerDefinition(CAPYBARA_SADDLE, CapybaraModel::getSaddleLayerDefinition);
        event.registerLayerDefinition(CAPYBARA_MUD, CapybaraModel::getMudLayerDefinition);
        event.registerLayerDefinition(CAPYBARA_PUP_MUD, CapybaraModel::getPupMudLayerDefinition);
        event.registerLayerDefinition(CAPYBARA_PUP, CapybaraModel::getPupLayerDefinition);
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        // The dyed model's layer 1 takes the custom colour. The base model has no
        // layer 1 at all, so undyed armour cannot render a white fallback overlay.
        event.register((stack, layer) -> {
            if (layer != 1) return -1;
            DyeableLeatherItem item = (DyeableLeatherItem) stack.getItem();
            return item.hasCustomColor(stack) ? item.getColor(stack) : -1;
        }, ItemRegistry.CAPYBARA_ARMOR.get());
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityRegistry.CAPYBARA.get(), CapybaraRenderer::new);
    }
}

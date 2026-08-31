package com.temog.unnamedanimalmod;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.apache.commons.lang3.tuple.Pair;

@Mod.EventBusSubscriber(modid = CapybaraUAM.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CapybaraConfig {
    public static int capybaraSpawnWeight;
    public static boolean capybaraAttractionGoal;

    @SubscribeEvent
    public static void configLoad(ModConfigEvent event) {
        try {
            if (event.getConfig().getSpec() == Common.SPEC) Common.reload();
        } catch (Throwable e) {
            CapybaraUAM.LOGGER.error("Something went wrong loading the Capybara UAM config, using previous or default values! {}", e.toString());
        }
    }

    public static class Common {
        public static final Common INSTANCE;
        public static final ForgeConfigSpec SPEC;

        static {
            Pair<Common, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(Common::new);
            INSTANCE = pair.getLeft();
            SPEC = pair.getRight();
        }

        public final ForgeConfigSpec.IntValue capybaraSpawnWeight;
        public final ForgeConfigSpec.BooleanValue capybaraAttractionGoal;

        Common(ForgeConfigSpec.Builder builder) {
            builder.push("Capybara");
            capybaraSpawnWeight = builder
                    .comment("Spawn weight of Capybaras")
                    .defineInRange("capybara_spawn_weight", 30, 1, 1000);
            capybaraAttractionGoal = builder
                    .comment("If other small animals will be attracted to and ride the Capybara")
                    .define("capybara_attraction_goal", true);
            builder.pop();
        }

        public static void reload() {
            CapybaraConfig.capybaraSpawnWeight = INSTANCE.capybaraSpawnWeight.get();
            CapybaraConfig.capybaraAttractionGoal = INSTANCE.capybaraAttractionGoal.get();
        }
    }
}

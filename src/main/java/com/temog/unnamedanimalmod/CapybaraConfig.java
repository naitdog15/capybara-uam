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
    public static int albinoSpawnChance = 20;
    public static double mobRidingSizeRatio = 0.85d;
    public static int mobDismountChance = 30;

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
        public final ForgeConfigSpec.IntValue albinoSpawnChance;
        public final ForgeConfigSpec.DoubleValue mobRidingSizeRatio;
        public final ForgeConfigSpec.IntValue mobDismountChance;

        Common(ForgeConfigSpec.Builder builder) {
            builder.push("Capybara");
            capybaraSpawnWeight = builder
                    .comment("Spawn weight of Capybaras")
                    .defineInRange("capybara_spawn_weight", 30, 1, 1000);
            capybaraAttractionGoal = builder
                    .comment("If other small mobs (vanilla and modded) will be attracted to and ride an adult Capybara")
                    .define("capybara_attraction_goal", true);
            mobRidingSizeRatio = builder
                    .comment("A mob may only ride an adult Capybara if its current width AND height are at most this fraction of the Capybara's (0.85 = at least 15% smaller). Measured on the live hitbox, so baby versions of bigger mobs qualify")
                    .defineInRange("mob_riding_size_ratio", 0.85d, 0.05d, 1.0d);
            mobDismountChance = builder
                    .comment("Once per second, while the Capybara is idle, a riding mob has a 1 in N chance to hop off (on top of a separate 1 in 10 roll on the Capybara). 0 = mobs never hop off on their own")
                    .defineInRange("mob_dismount_chance", 30, 0, 100000);
            albinoSpawnChance = builder
                    .comment("Chance of a naturally spawned Capybara being albino, as 1 in N (20 = 5%). Albinos roll in Mangrove Swamps if Vanilla Backport is loaded, otherwise in regular Swamps")
                    .defineInRange("albino_spawn_chance", 20, 1, 100000);
            builder.pop();
        }

        public static void reload() {
            CapybaraConfig.capybaraSpawnWeight = INSTANCE.capybaraSpawnWeight.get();
            CapybaraConfig.capybaraAttractionGoal = INSTANCE.capybaraAttractionGoal.get();
            CapybaraConfig.albinoSpawnChance = INSTANCE.albinoSpawnChance.get();
            CapybaraConfig.mobRidingSizeRatio = INSTANCE.mobRidingSizeRatio.get();
            CapybaraConfig.mobDismountChance = INSTANCE.mobDismountChance.get();
        }
    }
}

package com.temog.unnamedanimalmod;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.apache.commons.lang3.tuple.Pair;

@Mod.EventBusSubscriber(modid = UAMCapybaras.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CapybaraConfig {
    public static int capybaraSpawnWeight;
    public static boolean capybaraAttractionGoal;
    public static int albinoSpawnChance = 20;
    public static double mobRidingSizeRatio = 0.85d;
    public static int mobDismountChance = 30;
    public static boolean mudBaths = true;
    public static int mudBathChance = 400;
    public static int mudBathRange = 24;
    public static boolean mudBathLove = true;
    public static boolean snoozing = true;
    public static int snoozeChance = 1200;
    public static boolean pupPlay = true;
    public static boolean snoutRiding = true;
    public static int pupSnoutChance = 6000;
    public static int snoutPerchChance = 1200;

    @SubscribeEvent
    public static void configLoad(ModConfigEvent event) {
        try {
            if (event.getConfig().getSpec() == Common.SPEC) Common.reload();
        } catch (Throwable e) {
            UAMCapybaras.LOGGER.error("Something went wrong loading the UAM's Capybaras Reborn config, using previous or default values! {}", e.toString());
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
        public final ForgeConfigSpec.BooleanValue mudBaths;
        public final ForgeConfigSpec.IntValue mudBathChance;
        public final ForgeConfigSpec.IntValue mudBathRange;
        public final ForgeConfigSpec.BooleanValue mudBathLove;
        public final ForgeConfigSpec.BooleanValue snoozing;
        public final ForgeConfigSpec.IntValue snoozeChance;
        public final ForgeConfigSpec.BooleanValue pupPlay;
        public final ForgeConfigSpec.BooleanValue snoutRiding;
        public final ForgeConfigSpec.IntValue pupSnoutChance;
        public final ForgeConfigSpec.IntValue snoutPerchChance;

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
            mudBaths = builder
                    .comment("If Capybaras deliberately walk to mud (tag uam_capybaras:mud_bath_spots) and take mud baths, getting covered in mud that dries and washes off")
                    .define("mud_baths", true);
            mudBathChance = builder
                    .comment("While idle, a Capybara has a 1 in N chance per tick of looking for mud to bathe in (400 = about 20 seconds on average while idle; standing in or beside mud uses a fixed 1 in 30 instead). Pups join an adult's bath much sooner")
                    .defineInRange("mud_bath_chance", 400, 20, 1000000);
            mudBathRange = builder
                    .comment("How many blocks away (horizontally) a Capybara will look for mud to bathe in")
                    .defineInRange("mud_bath_range", 24, 2, 48);
            mudBathLove = builder
                    .comment("If finishing a mud bath can put an adult Capybara in love (comfort builds with every bath: 1% at first, about 65% after 12 baths, and once it has happened at least 65% and up to 90%). Capybaras on a breeding cooldown still bathe but get no love. Cookies and glistering melon slices are the other way to breed")
                    .define("mud_bath_love", true);
            snoozing = builder
                    .comment("If Capybaras take random daytime naps (lying down, breathing, snoring). Pups nap beside or on an adult")
                    .define("snoozing", true);
            snoozeChance = builder
                    .comment("While idle in daylight, a Capybara has a 1 in N chance per tick of dozing off (1200 = about once a minute, then a cooldown of a few minutes)")
                    .defineInRange("snooze_chance", 1200, 20, 1000000);
            pupPlay = builder
                    .comment("If Capybara pups play with the adults: tail chasing, zoomies around an adult, and climbing onto an adult's back")
                    .define("pup_play", true);
            snoutRiding = builder
                    .comment("If small mobs perch on an adult Capybara's snout: its own pups now and then, and any mob type in the tag uam_capybaras:rests_on_capybara_snout that fits the seat (Building Bridges adds Naturalist ducklings)")
                    .define("snout_riding", true);
            pupSnoutChance = builder
                    .comment("While idle near an adult, a Capybara pup has a 1 in N chance per tick of climbing onto its snout (6000 = about once every five idle minutes)")
                    .defineInRange("pup_snout_chance", 6000, 20, 1000000);
            snoutPerchChance = builder
                    .comment("While idle within 8 blocks of an adult Capybara, a tagged small mob (e.g. a duckling) has a 1 in N chance per tick of walking over and perching on its snout (1200 = about once a minute)")
                    .defineInRange("snout_perch_chance", 1200, 20, 1000000);
            builder.pop();
        }

        public static void reload() {
            CapybaraConfig.capybaraSpawnWeight = INSTANCE.capybaraSpawnWeight.get();
            CapybaraConfig.capybaraAttractionGoal = INSTANCE.capybaraAttractionGoal.get();
            CapybaraConfig.albinoSpawnChance = INSTANCE.albinoSpawnChance.get();
            CapybaraConfig.mobRidingSizeRatio = INSTANCE.mobRidingSizeRatio.get();
            CapybaraConfig.mobDismountChance = INSTANCE.mobDismountChance.get();
            CapybaraConfig.mudBaths = INSTANCE.mudBaths.get();
            CapybaraConfig.mudBathChance = INSTANCE.mudBathChance.get();
            CapybaraConfig.mudBathRange = INSTANCE.mudBathRange.get();
            CapybaraConfig.mudBathLove = INSTANCE.mudBathLove.get();
            CapybaraConfig.snoozing = INSTANCE.snoozing.get();
            CapybaraConfig.snoozeChance = INSTANCE.snoozeChance.get();
            CapybaraConfig.pupPlay = INSTANCE.pupPlay.get();
            CapybaraConfig.snoutRiding = INSTANCE.snoutRiding.get();
            CapybaraConfig.pupSnoutChance = INSTANCE.pupSnoutChance.get();
            CapybaraConfig.snoutPerchChance = INSTANCE.snoutPerchChance.get();
        }
    }
}

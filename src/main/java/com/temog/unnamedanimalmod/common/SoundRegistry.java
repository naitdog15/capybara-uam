package com.temog.unnamedanimalmod.common;

import com.temog.unnamedanimalmod.CapybaraUAM;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class SoundRegistry {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, CapybaraUAM.MOD_ID);

    public static final RegistryObject<SoundEvent> CAPYBARA_AMBIENT = SOUND_EVENTS.register(
            "capybara.ambient",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.ambient")));

    public static final RegistryObject<SoundEvent> CAPYBARA_HURT = SOUND_EVENTS.register(
            "capybara.hurt",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.hurt")));

    public static final RegistryObject<SoundEvent> CAPYBARA_DEATH = SOUND_EVENTS.register(
            "capybara.death",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.death")));

    // Albino variant: same recordings as above, tweaked in sounds.json (no extra .ogg files)
    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_AMBIENT = SOUND_EVENTS.register(
            "capybara.albino.ambient",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.albino.ambient")));

    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_HURT = SOUND_EVENTS.register(
            "capybara.albino.hurt",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.albino.hurt")));

    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_DEATH = SOUND_EVENTS.register(
            "capybara.albino.death",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.albino.death")));

    // Pup (baby) voices: own recordings, pitched in sounds.json to offset the 1.5x baby voice boost
    public static final RegistryObject<SoundEvent> CAPYBARA_PUP_AMBIENT = SOUND_EVENTS.register(
            "capybara.pup.ambient",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.pup.ambient")));

    public static final RegistryObject<SoundEvent> CAPYBARA_PUP_HURT = SOUND_EVENTS.register(
            "capybara.pup.hurt",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.pup.hurt")));

    public static final RegistryObject<SoundEvent> CAPYBARA_PUP_DEATH = SOUND_EVENTS.register(
            "capybara.pup.death",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.pup.death")));

    // Albino pups: same pup recordings, tweaked in sounds.json (no extra .ogg files)
    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_PUP_AMBIENT = SOUND_EVENTS.register(
            "capybara.albino.pup.ambient",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.albino.pup.ambient")));

    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_PUP_HURT = SOUND_EVENTS.register(
            "capybara.albino.pup.hurt",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.albino.pup.hurt")));

    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_PUP_DEATH = SOUND_EVENTS.register(
            "capybara.albino.pup.death",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.albino.pup.death")));

    // Sleep voice: snore (two weighted takes in sounds.json) while snoozing, yawn when lying down.
    // Pups and albinos reuse these events and shift pitch at play time (voice pitch / 0.93).
    public static final RegistryObject<SoundEvent> CAPYBARA_SNORE = SOUND_EVENTS.register(
            "capybara.snore",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.snore")));

    public static final RegistryObject<SoundEvent> CAPYBARA_YAWN = SOUND_EVENTS.register(
            "capybara.yawn",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.yawn")));

    // Contented hum while wallowing in mud (Astra, 2026-10-31), mixed with the ordinary ambient calls
    public static final RegistryObject<SoundEvent> CAPYBARA_HAPPY = SOUND_EVENTS.register(
            "capybara.happy",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.happy")));

    // Sleep extras (Astra r2): a contented sigh and a dreaming murmur while asleep, a grumble when woken early
    public static final RegistryObject<SoundEvent> CAPYBARA_SLEEP_SIGH = SOUND_EVENTS.register(
            "capybara.sleep_sigh",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.sleep_sigh")));

    public static final RegistryObject<SoundEvent> CAPYBARA_SLEEP_MURMUR = SOUND_EVENTS.register(
            "capybara.sleep_murmur",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.sleep_murmur")));

    public static final RegistryObject<SoundEvent> CAPYBARA_WAKE_GRUMBLE = SOUND_EVENTS.register(
            "capybara.wake_grumble",
            () -> SoundEvent.createVariableRangeEvent(CapybaraUAM.rl("capybara.wake_grumble")));
}

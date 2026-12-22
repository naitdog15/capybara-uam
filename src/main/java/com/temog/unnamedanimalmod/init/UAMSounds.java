package com.temog.unnamedanimalmod.init;

import com.temog.unnamedanimalmod.UAMCapybaras;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UAMSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, UAMCapybaras.MOD_ID);

    public static final RegistryObject<SoundEvent> CAPYBARA_AMBIENT = create("capybara.ambient");

    public static final RegistryObject<SoundEvent> CAPYBARA_HURT = create("capybara.hurt");

    public static final RegistryObject<SoundEvent> CAPYBARA_DEATH = create("capybara.death");

    // Albino variant: same recordings as above, tweaked in sounds.json (no extra .ogg files)
    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_AMBIENT = create("capybara.albino.ambient");

    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_HURT = create("capybara.albino.hurt");

    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_DEATH = create("capybara.albino.death");

    // Pup (baby) voices: own recordings, pitched in sounds.json to offset the 1.5x baby voice boost
    public static final RegistryObject<SoundEvent> CAPYBARA_PUP_AMBIENT = create("capybara.pup.ambient");

    public static final RegistryObject<SoundEvent> CAPYBARA_PUP_HURT = create("capybara.pup.hurt");

    public static final RegistryObject<SoundEvent> CAPYBARA_PUP_DEATH = create("capybara.pup.death");

    // Albino pups: same pup recordings, tweaked in sounds.json (no extra .ogg files)
    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_PUP_AMBIENT = create("capybara.albino.pup.ambient");

    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_PUP_HURT = create("capybara.albino.pup.hurt");

    public static final RegistryObject<SoundEvent> CAPYBARA_ALBINO_PUP_DEATH = create("capybara.albino.pup.death");

    // Sleep voice: snore (two weighted takes in sounds.json) while snoozing, yawn when lying down.
    // Pups and albinos reuse these events and shift pitch at play time (voice pitch / 0.93).
    public static final RegistryObject<SoundEvent> CAPYBARA_SNORE = create("capybara.snore");

    public static final RegistryObject<SoundEvent> CAPYBARA_YAWN = create("capybara.yawn");

    // Contented hum while wallowing in mud (Astra, 2026-10-31), mixed with the ordinary ambient calls
    public static final RegistryObject<SoundEvent> CAPYBARA_HAPPY = create("capybara.happy");

    // Sleep extras (Astra r2): a contented sigh and a dreaming murmur while asleep, a grumble when woken early
    public static final RegistryObject<SoundEvent> CAPYBARA_SLEEP_SIGH = create("capybara.sleep_sigh");

    public static final RegistryObject<SoundEvent> CAPYBARA_SLEEP_MURMUR = create("capybara.sleep_murmur");

    public static final RegistryObject<SoundEvent> CAPYBARA_WAKE_GRUMBLE = create("capybara.wake_grumble");

    private static RegistryObject<SoundEvent> create(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(UAMCapybaras.rl(name)));
    }
}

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
}

package com.temog.unnamedanimalmod.common.event;

import com.temog.unnamedanimalmod.CapybaraUAM;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Vanilla's Player#rideTick() dismounts a rider the instant it reads
 * isShiftKeyDown() == true while mounted, and Capybara's own mount gesture
 * requires sneaking to trigger — clearing the flag server-side right after
 * mounting isn't reliably enough on its own (establishing the vehicle link
 * appears to make the client re-report the still-held sneak key as a fresh
 * press). Vetoing the resulting dismount outright for a short window after a
 * deliberate mount sidesteps that race entirely: whatever keeps re-asserting
 * the flag, the rider can't be forced off during the window.
 */
@Mod.EventBusSubscriber(modid = CapybaraUAM.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CapybaraMountEvents {
    private CapybaraMountEvents() {
    }

    @SubscribeEvent
    public static void onDismount(EntityMountEvent event) {
        if (event.isDismounting()
                && event.getEntityBeingMounted() instanceof Capybara capybara
                && capybara.isInMountGracePeriod()) {
            event.setCanceled(true);
        }
    }
}

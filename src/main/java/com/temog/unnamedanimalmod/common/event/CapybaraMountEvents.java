package com.temog.unnamedanimalmod.common.event;

import com.temog.unnamedanimalmod.UAMCapybaras;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.EventPriority;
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
@Mod.EventBusSubscriber(modid = UAMCapybaras.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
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

    /**
     * Any mob leaving a capybara (hop-off, drowning guard, knocked off, config change)
     * can't snap straight back on. LOW priority so a dismount vetoed above never counts.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onMobDismount(EntityMountEvent event) {
        if (event.isDismounting()
                && event.getEntityBeingMounted() instanceof Capybara
                && event.getEntityMounting() instanceof Mob mob
                && !mob.level().isClientSide) {
            mob.getPersistentData().putLong(Capybara.REBOARD_TAG,
                    mob.level().getGameTime() + Capybara.MOB_REBOARD_COOLDOWN);
        }
    }
}

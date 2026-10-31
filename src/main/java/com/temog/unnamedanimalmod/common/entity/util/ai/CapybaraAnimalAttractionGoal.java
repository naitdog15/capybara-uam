package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.CapybaraConfig;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public class CapybaraAnimalAttractionGoal extends Goal {
    private final Capybara entity;

    public CapybaraAnimalAttractionGoal(Capybara entity) {
        this.entity = entity;
    }

    @Override
    public boolean canUse() {
        return entity.tickCount % 60 < 2 && entity.getPassengers().isEmpty() && !entity.isBusy();
    }

    @Override
    public boolean canContinueToUse() {
        return entity.tickCount % 80 != 0;
    }

    @Override
    public void start() {
        super.start();
        if (CapybaraConfig.capybaraAttractionGoal) {
            // Same eligibility as the snap itself (size, cooldown, category), so only mobs
            // that can actually board are drawn in
            for (Mob mob : entity.level().getEntitiesOfClass(Mob.class,
                    entity.getBoundingBox().inflate(5), entity::canCarry)) {
                mob.getNavigation().moveTo(entity, mob.getSpeed() + 0.4);
            }
        }
    }
}

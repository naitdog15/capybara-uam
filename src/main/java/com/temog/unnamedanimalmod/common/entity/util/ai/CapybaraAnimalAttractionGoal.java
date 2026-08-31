package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.CapybaraConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;

public class CapybaraAnimalAttractionGoal extends Goal {
    private final Mob entity;

    public CapybaraAnimalAttractionGoal(Mob entity) {
        this.entity = entity;
    }

    @Override
    public boolean canUse() {
        return entity.tickCount % 60 == 0 && entity.getPassengers().isEmpty();
    }

    @Override
    public boolean canContinueToUse() {
        return entity.tickCount % 80 != 0;
    }

    @Override
    public void start() {
        super.start();
        if (CapybaraConfig.capybaraAttractionGoal) {
            for (Mob mob : entity.level().getEntitiesOfClass(Mob.class,
                    entity.getBoundingBox().inflate(5),
                    e -> e != entity && e.getVehicle() == null)) {
                if (mob.getBbWidth() <= 0.75f && mob.getBbHeight() <= 0.75f) {
                    if (mob instanceof TamableAnimal tamed && tamed.isOrderedToSit()) continue;
                    mob.getNavigation().moveTo(entity, mob.getSpeed() + 0.4);
                }
            }
        }
    }
}

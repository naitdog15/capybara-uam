package com.temog.unnamedanimalmod.common.entity;

/**
 * What a capybara is visibly busy with. One synced byte on the entity; the model poses it, the renderer
 * spins/sinks it, and the goals that set it own its start and end. Ordinals are synced, so only ever append.
 */
public enum CapybaraActivity {
    NONE,
    WALLOW,
    SNOOZE,
    TAIL_CHASE;

    /** One snoozing breath in ticks: the model's breathing cycle and the snore interval share it. */
    public static final int BREATH_PERIOD = 70;

    private static final CapybaraActivity[] VALUES = values();

    public static CapybaraActivity byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : NONE;
    }
}

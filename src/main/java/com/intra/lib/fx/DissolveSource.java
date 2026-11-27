package com.intra.lib.fx;

import net.minecraft.world.phys.Vec3;

/**
 * Tells {@link DissolveRenderer} which players are dissolving. Register one with
 * {@link DissolveRenderer#addSource(DissolveSource)} from client setup; the first source that reports an active
 * state for an entity drives it.
 */
public interface DissolveSource {
    /** Current state of the entity, or {@link DissolveState#NONE} when this source does not affect it. */
    DissolveState state(int entityId, float partialTick);

    /** World position the body collapses toward (only asked while {@link #state} is active). */
    Vec3 focal(int entityId, float partialTick);
}

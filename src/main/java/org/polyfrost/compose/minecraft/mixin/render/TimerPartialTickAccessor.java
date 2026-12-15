package org.polyfrost.compose.minecraft.mixin.render;

import net.minecraft.client.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accesses {@code Timer.partialTick} on versions before
 * {@code Timer.getGameTimeDeltaPartialTick} existed (1.20.4).
 */
@Mixin(Timer.class)
public interface TimerPartialTickAccessor {
    @Accessor("partialTick")
    float polycompose$partialTick();
}

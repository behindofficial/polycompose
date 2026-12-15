package org.polyfrost.compose.minecraft.mixin.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accesses the private {@code timer} field on versions before the public
 * {@code getDeltaTracker()} accessor existed (1.20.4).
 */
@Mixin(Minecraft.class)
public interface MinecraftTimerAccessor {
    @Accessor("timer")
    Timer polycompose$timer();
}

package net.tetraeder4.nullspaceunexplored.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface AttackTimersAccessor {
    @Accessor("attackStrengthTicker")
    int nullspace$getAttackTicks();

    @Accessor("attackStrengthTicker")
    void nullspace$setAttackTicks(int ticks);

    @Accessor("itemSwapTicker")
    int nullspace$getSwapTicks();

    @Accessor("itemSwapTicker")
    void nullspace$setSwapTicks(int ticks);
}

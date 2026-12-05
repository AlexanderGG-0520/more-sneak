package io.github.alexandergg0520.moresneak.mixin;

import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PlayerEntity.class)
public interface PlayerPoseInvoker {
    @Invoker("updatePose")
    void moreSneak$updatePose();
}

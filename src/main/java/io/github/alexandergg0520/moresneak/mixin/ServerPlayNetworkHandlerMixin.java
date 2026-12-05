package io.github.alexandergg0520.moresneak.mixin;

import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerPlayNetworkHandlerMixin {
    @Shadow public ServerPlayerEntity player;

    @Inject(method = "onClientCommand", at = @At("RETURN"))
    private void moreSneak$applyPoseBeforeMovement(ClientCommandC2SPacket packet, CallbackInfo ci) {
        // The vanilla sneak command precedes the absolute movement packet.
        // Update the collision box now so movement is checked against the new pose.
        switch (packet.getMode()) {
            case PRESS_SHIFT_KEY, RELEASE_SHIFT_KEY -> {
                if (!player.isOnGround()) {
                    ((PlayerPoseInvoker) player).moreSneak$updatePose();
                }
            }
            default -> { }
        }
    }
}

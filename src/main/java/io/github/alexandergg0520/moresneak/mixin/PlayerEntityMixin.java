package io.github.alexandergg0520.moresneak.mixin;

import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShapes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "updatePose", at = @At("HEAD"), cancellable = true)
    private void moreSneak$updateAirPose(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        // Remote clients consume authoritative pose/position updates.
        if (player.getWorld().isClient && !player.isMainPlayer()) return;
        if (!moreSneak$canAirCrouch(player)) return;

        EntityPose current = player.getPose();
        EntityPose target;
        if (current == EntityPose.STANDING && player.isSneaking()) {
            target = EntityPose.CROUCHING;
        } else if (current == EntityPose.CROUCHING && !player.isSneaking()) {
            target = EntityPose.STANDING;
        } else {
            return;
        }

        EntityDimensions oldDimensions = player.getDimensions(current);
        EntityDimensions newDimensions = player.getDimensions(target);
        double dy = (double) oldDimensions.height - newDimensions.height;
        if (dy < 0.0) {
            // Clamp expansion towards the ground instead of clipping into a block.
            Box box = player.getBoundingBox();
            dy = VoxelShapes.calculateMaxOffset(Direction.Axis.Y, box,
                    player.getWorld().getBlockCollisions(player, box.stretch(0.0, dy, 0.0)), dy);
        }

        double x = player.getX();
        double y = player.getY() + dy;
        double z = player.getZ();
        Box targetBox = newDimensions.getBoxAt(x, y, z);
        if (!player.getWorld().isSpaceEmpty(player, targetBox)) return;

        if (target == EntityPose.CROUCHING) {
            // Shrink before moving the feet up.
            player.setPose(target);
            player.setPosition(x, y, z);
        } else {
            // Move the smaller box down before expanding it.
            player.setPosition(x, y, z);
            player.setPose(target);
        }
        ci.cancel();
    }

    @Unique
    private static boolean moreSneak$canAirCrouch(PlayerEntity player) {
        return player.isAlive()
                && !player.isOnGround()
                && !player.isSpectator()
                && !player.getAbilities().flying
                && !player.hasNoGravity()
                && !player.hasVehicle()
                && !player.isTouchingWater()
                && !player.isInLava()
                && !player.isSwimming()
                && !player.isClimbing()
                && !player.isFallFlying()
                && !player.isUsingRiptide()
                && !player.isSleeping();
    }
}

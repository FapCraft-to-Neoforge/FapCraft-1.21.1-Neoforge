package com.chm.sexmod.mixin;

import com.chm.sexmod.client.SceneCamera;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    private boolean detached;

    @Shadow
    protected abstract void setPosition(Vec3 position);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "setup", at = @At("TAIL"))
    private void chm$sceneEyes(BlockGetter level, Entity entity, boolean detached, boolean flipped, float partialTick, CallbackInfo ci) {
        if (SceneCamera.isFreecam()) {
            SceneCamera.syncFreecamMouse(Minecraft.getInstance());
            this.detached = true;
            this.setRotation(SceneCamera.freecamYaw(), SceneCamera.freecamPitch());
            this.setPosition(SceneCamera.freecamPos(partialTick));
            return;
        }
        Vec3 pos = SceneCamera.resolveCameraPos(level, (Camera) (Object) this, entity, detached, flipped);
        if (pos != null) {
            this.setPosition(pos);
        }
    }
}

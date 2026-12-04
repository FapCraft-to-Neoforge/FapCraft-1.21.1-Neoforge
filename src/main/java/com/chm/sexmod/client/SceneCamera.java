package com.chm.sexmod.client;

import com.chm.sexmod.entity.GirlEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Камера сцены в 1-м лице ставится в мировые координаты кости boyCam (или Head2),
 * а в 3-м лице плавно облетает сцену с проверкой коллизий со стенами.
 */
public final class SceneCamera {
    private static final long STALE_MS = 500L;
    private static final double THIRD_PERSON_DISTANCE = 3.2D;

    private static int activeEntityId = -1;
    private static @Nullable Vec3 boyCam;
    private static @Nullable Vec3 head2;
    private static @Nullable Vec3 head;
    private static @Nullable Vec3 girlCam;
    private static @Nullable Vec3 torso;
    private static long updatedAt;
    private static boolean aimPending;
    private static long aimAfter;
    private static boolean freecam;
    private static Vec3 freePos = Vec3.ZERO;
    private static Vec3 freePrevPos = Vec3.ZERO;
    private static Vec3 freeVel = Vec3.ZERO;
    private static Vec3 freeCenter = Vec3.ZERO;
    private static float freeYaw;
    private static float freePitch;
    private static float targetYaw;
    private static float targetPitch;
    private static float anchorYaw;
    private static float anchorPitch;

    private SceneCamera() {}

    public static void noteWorldPos(int entityId, String bone, double x, double y, double z) {
        if (entityId != activeEntityId) {
            activeEntityId = entityId;
            boyCam = null;
            head2 = null;
            head = null;
            girlCam = null;
            torso = null;
        }
        Vec3 pos = new Vec3(x, y, z);
        updatedAt = System.currentTimeMillis();
        if ("boyCam".equalsIgnoreCase(bone)) {
            boyCam = pos;
        } else if ("Head2".equalsIgnoreCase(bone)) {
            head2 = pos.add(0.0D, 0.14D, 0.0D);
        } else if ("head".equals(bone)) {
            head = pos.add(0.0D, 0.25D, 0.0D);
        } else if ("girlCam".equalsIgnoreCase(bone)) {
            girlCam = pos;
        } else if ("torso".equalsIgnoreCase(bone) || "Torso2".equalsIgnoreCase(bone)) {
            torso = pos;
        }

        if (aimPending && updatedAt >= aimAfter) {
            Vec3 eyePos = boyCam != null ? boyCam : head2;
            Vec3 focus = focusPoint(null);
            if (eyePos != null && focus != null) {
                aimPending = false;
                Vec3 delta = focus.subtract(eyePos);
                var player = Minecraft.getInstance().player;
                if (player != null && delta.lengthSqr() > 1.0E-4D) {
                    player.setYRot((float) (Mth.atan2(delta.z, delta.x) * Mth.RAD_TO_DEG) - 90.0F);
                    player.setXRot((float) (-(Mth.atan2(delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z)) * Mth.RAD_TO_DEG)));
                }
            }
        }
    }

    public static void aim() {
        aimPending = true;
        aimAfter = System.currentTimeMillis() + 200L;
    }

    public static void reset() {
        activeEntityId = -1;
        boyCam = null;
        head2 = null;
        head = null;
        girlCam = null;
        torso = null;
        updatedAt = 0L;
        aimPending = false;
        freecam = false;
        freeVel = Vec3.ZERO;
    }

    public static boolean isFreecam() {
        return freecam;
    }

    public static void stopFreecam(Minecraft client) {
        if (!freecam) {
            return;
        }
        freecam = false;
        freeVel = Vec3.ZERO;
        if (client.player != null) {
            client.player.setYRot(anchorYaw);
            client.player.yRotO = anchorYaw;
            client.player.yHeadRot = anchorYaw;
            client.player.yHeadRotO = anchorYaw;
            client.player.setXRot(anchorPitch);
            client.player.xRotO = anchorPitch;
        }
        aim();
    }

    public static void toggleFreecam(Minecraft client, GirlEntity sceneGirl) {
        if (freecam) {
            stopFreecam(client);
            return;
        }
        if (client.player == null || sceneGirl == null) {
            return;
        }
        Vec3 start = client.gameRenderer.getMainCamera().getPosition();
        freePos = start;
        freePrevPos = start;
        freeVel = Vec3.ZERO;
        freeCenter = sceneGirl.position();
        anchorYaw = client.player.getYRot();
        anchorPitch = client.player.getXRot();
        // При включении свободной камеры возвращаем взгляд/голову игрока прямо к точке сцены
        Vec3 focus = focusPoint(sceneGirl);
        if (focus != null) {
            Vec3 d = focus.subtract(client.player.getEyePosition());
            if (d.lengthSqr() > 1.0E-4D) {
                anchorYaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F;
                anchorPitch = (float) (-(Mth.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * Mth.RAD_TO_DEG));
            }
        }
        client.player.setYRot(anchorYaw);
        client.player.yRotO = anchorYaw;
        client.player.yHeadRot = anchorYaw;
        client.player.yHeadRotO = anchorYaw;
        client.player.setXRot(anchorPitch);
        client.player.xRotO = anchorPitch;

        freeYaw = anchorYaw;
        freePitch = anchorPitch;
        targetYaw = anchorYaw;
        targetPitch = anchorPitch;
        freecam = true;
    }

    public static void stepFreecam(float forward, float left, boolean sprint) {
        if (!freecam) {
            return;
        }
        freePrevPos = freePos;
        double maxSpeed = sprint ? 0.34D : 0.14D;
        Vec3 look = Vec3.directionFromRotation(freePitch, freeYaw);
        Vec3 right = Vec3.directionFromRotation(0.0F, freeYaw + 90.0F);
        Vec3 dir = Vec3.ZERO;
        if (forward != 0.0F) {
            dir = dir.add(look.scale(forward));
        }
        if (left != 0.0F) {
            dir = dir.add(right.scale(-left));
        }
        Vec3 desiredVel = dir.lengthSqr() > 1.0E-5D ? dir.normalize().scale(maxSpeed) : Vec3.ZERO;
        freeVel = freeVel.lerp(desiredVel, 0.22D);
        Vec3 next = freePos.add(freeVel);
        Vec3 fromCenter = next.subtract(freeCenter);
        double distSq = fromCenter.lengthSqr();
        if (distSq > 256.0D) {
            next = freeCenter.add(fromCenter.scale(16.0D / Math.sqrt(distSq)));
        }
        freePos = next;
    }

    public static void syncFreecamMouse(Minecraft client) {
        if (!freecam || client.player == null) {
            return;
        }
        var p = client.player;
        float dy = p.getYRot() - anchorYaw;
        float dp = p.getXRot() - anchorPitch;
        if (dy != 0.0F || dp != 0.0F) {
            targetYaw += dy;
            targetPitch = Mth.clamp(targetPitch + dp, -89.9F, 89.9F);
            p.setYRot(anchorYaw);
            p.yRotO = anchorYaw;
            p.yHeadRot = anchorYaw;
            p.yHeadRotO = anchorYaw;
            p.setXRot(anchorPitch);
            p.xRotO = anchorPitch;
        }
        freeYaw = Mth.lerp(0.24F, freeYaw, targetYaw);
        freePitch = Mth.lerp(0.24F, freePitch, targetPitch);
    }

    public static Vec3 freecamPos(float partialTick) {
        return freePrevPos.lerp(freePos, partialTick);
    }

    public static float freecamYaw() {
        return freeYaw;
    }

    public static float freecamPitch() {
        return freePitch;
    }

    public static @Nullable Vec3 resolveCameraPos(BlockGetter blockGetter, Camera camera, Entity cameraEntity, boolean detached, boolean flipped) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !(client.player.getVehicle() instanceof GirlEntity girl)) {
            return null;
        }
        if (System.currentTimeMillis() - updatedAt > STALE_MS || girl.getId() != activeEntityId) {
            return null;
        }
        Level level = client.level;
        Vec3 pivot = focusPoint(girl);
        if (!detached) {
            Vec3 eyePos = isSanePos(boyCam, girl) ? boyCam
                    : (isSanePos(head2, girl) ? head2
                    : (isSanePos(head, girl) ? head : girl.position().add(0.0D, girl.getBbHeight() * 0.85D, 0.0D)));
            return clipRay(level, cameraEntity, pivot, eyePos, 0.12D);
        }
        // В 3-м лице центрируем орбиту камеры на персонаже, а не на ногах скрытого игрока
        var look = camera.getLookVector();
        Vec3 forward = new Vec3(look.x(), look.y(), look.z());
        Vec3 desired = pivot.subtract(forward.scale(THIRD_PERSON_DISTANCE));
        return clipRay(level, cameraEntity, pivot, desired, 0.2D);
    }

    private static boolean isSanePos(@Nullable Vec3 pos, @Nullable GirlEntity girl) {
        if (pos == null || !Double.isFinite(pos.x) || !Double.isFinite(pos.y) || !Double.isFinite(pos.z)) {
            return false;
        }
        if (girl == null) {
            return true;
        }
        return pos.y >= girl.getY() + 0.15D
                && pos.y <= girl.getY() + 4.0D
                && pos.distanceToSqr(girl.position()) <= 16.0D;
    }

    private static Vec3 focusPoint(@Nullable GirlEntity girl) {
        Vec3 gc = isSanePos(girlCam, girl) ? girlCam : null;
        Vec3 ts = isSanePos(torso, girl) ? torso : null;
        Vec3 hd = isSanePos(head, girl) ? head : null;
        if (gc != null && ts != null) {
            return gc.add(ts).scale(0.5D);
        }
        if (gc != null) {
            return gc;
        }
        if (hd != null) {
            return hd;
        }
        if (ts != null) {
            return ts;
        }
        return girl == null ? null : girl.position().add(0.0D, girl.getBbHeight() * 0.65D, 0.0D);
    }

    private static Vec3 clipRay(@Nullable Level level, Entity entity, Vec3 from, Vec3 to, double margin) {
        if (level == null || from == null) {
            return to;
        }
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return to;
        }
        Vec3 back = from.subtract(hit.getLocation());
        double len = back.length();
        if (len < 1.0E-4D) {
            return hit.getLocation();
        }
        return hit.getLocation().add(back.scale(Math.min(1.0D, margin / len)));
    }
}

package com.chm.sexmod.client;

import com.chm.sexmod.entity.GirlEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.util.RenderUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Проецирует UV стандартных ванильных текстур брони (64x32, layer_1 / layer_2) на armor*-кости модели
 * с поддержкой покраски кожаной брони и эффекта зачарования.
 */
public final class GirlArmorHelper {
    private enum BodyPart {
        HEAD(0, 0, 8, 8, 8),
        BODY(16, 16, 8, 12, 4),
        ARM_R(40, 16, 4, 12, 4),
        ARM_L(40, 16, 4, 12, 4),
        LEG_R(0, 16, 4, 12, 4),
        LEG_L(0, 16, 4, 12, 4);

        final int texU;
        final int texV;
        final int width;
        final int height;
        final int depth;

        BodyPart(int texU, int texV, int width, int height, int depth) {
            this.texU = texU;
            this.texV = texV;
            this.width = width;
            this.height = height;
            this.depth = depth;
        }
    }

    private record ArmorMapping(BodyPart part, EquipmentSlot slot, float uFrom, float uTo, float vFrom, float vTo, boolean sculpted) {}

    private static final class Bounds {
        float minX = Float.POSITIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY;
        float minZ = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float maxY = Float.NEGATIVE_INFINITY;
        float maxZ = Float.NEGATIVE_INFINITY;

        void expand(float x, float y, float z) {
            if (x < this.minX) this.minX = x;
            if (y < this.minY) this.minY = y;
            if (z < this.minZ) this.minZ = z;
            if (x > this.maxX) this.maxX = x;
            if (y > this.maxY) this.maxY = y;
            if (z > this.maxZ) this.maxZ = z;
        }

        boolean valid() {
            return this.maxX > this.minX && this.maxY > this.minY && this.maxZ > this.minZ;
        }

        float sizeX() { return Math.max(1.0E-4F, this.maxX - this.minX); }
        float sizeY() { return Math.max(1.0E-4F, this.maxY - this.minY); }
        float sizeZ() { return Math.max(1.0E-4F, this.maxZ - this.minZ); }
    }

    private static final Map<String, ArmorMapping> BONE_MAP = new HashMap<>();
    private static final Map<GeoBone, Bounds> BOUNDS_CACHE = new WeakHashMap<>();

    static {
        put("armorHelmet", BodyPart.HEAD, EquipmentSlot.HEAD, 0.0F, 1.0F, 0.0F, 1.0F, false);
        put("armorChest", BodyPart.BODY, EquipmentSlot.CHEST, 0.0F, 1.0F, 0.0F, 1.0F, false);
        put("armorTorso", BodyPart.BODY, EquipmentSlot.CHEST, 0.0F, 1.0F, 0.0F, 1.0F, false);
        put("armorBoobs", BodyPart.BODY, EquipmentSlot.CHEST, 0.0F, 1.0F, 0.05F, 0.55F, true);
        put("armorBoobR", BodyPart.BODY, EquipmentSlot.CHEST, 0.0F, 0.5F, 0.05F, 0.55F, true);
        put("armorBoobL", BodyPart.BODY, EquipmentSlot.CHEST, 0.5F, 1.0F, 0.05F, 0.55F, true);
        put("armorShoulderR", BodyPart.ARM_R, EquipmentSlot.CHEST, 0.0F, 1.0F, 0.0F, 0.45F, false);
        put("armorShoulderL", BodyPart.ARM_L, EquipmentSlot.CHEST, 0.0F, 1.0F, 0.0F, 0.45F, false);
        put("armorHip", BodyPart.BODY, EquipmentSlot.LEGS, 0.0F, 1.0F, 0.6F, 1.0F, false);
        put("armorBootyR", BodyPart.BODY, EquipmentSlot.LEGS, 0.0F, 1.0F, 0.6F, 1.0F, true);
        put("armorBootyL", BodyPart.BODY, EquipmentSlot.LEGS, 0.0F, 1.0F, 0.6F, 1.0F, true);
        put("armorPantsUpR", BodyPart.LEG_R, EquipmentSlot.LEGS, 0.0F, 1.0F, 0.0F, 0.55F, false);
        put("armorPantsUpL", BodyPart.LEG_L, EquipmentSlot.LEGS, 0.0F, 1.0F, 0.0F, 0.55F, false);
        put("armorPantsLowR", BodyPart.LEG_R, EquipmentSlot.LEGS, 0.0F, 1.0F, 0.45F, 0.74F, false);
        put("armorPantsLowL", BodyPart.LEG_L, EquipmentSlot.LEGS, 0.0F, 1.0F, 0.45F, 0.74F, false);
        put("armorLegR", BodyPart.LEG_R, EquipmentSlot.LEGS, 0.0F, 1.0F, 0.0F, 0.74F, false);
        put("armorLegL", BodyPart.LEG_L, EquipmentSlot.LEGS, 0.0F, 1.0F, 0.0F, 0.74F, false);
        put("armorShoesR", BodyPart.LEG_R, EquipmentSlot.FEET, 0.0F, 1.0F, 0.6F, 1.0F, false);
        put("armorShoesL", BodyPart.LEG_L, EquipmentSlot.FEET, 0.0F, 1.0F, 0.6F, 1.0F, false);
        put("armorFootR", BodyPart.LEG_R, EquipmentSlot.FEET, 0.0F, 1.0F, 0.6F, 1.0F, false);
        put("armorFootL", BodyPart.LEG_L, EquipmentSlot.FEET, 0.0F, 1.0F, 0.6F, 1.0F, false);
    }

    private GirlArmorHelper() {}

    private static void put(String name, BodyPart part, EquipmentSlot slot, float uFrom, float uTo, float vFrom, float vTo, boolean sculpted) {
        BONE_MAP.put(name, new ArmorMapping(part, slot, uFrom, uTo, vFrom, vTo, sculpted));
    }

    public static boolean isMappedArmorBone(String boneName) {
        return BONE_MAP.containsKey(boneName);
    }

    public static EquipmentSlot slotForBone(String boneName) {
        if (boneName == null) {
            return null;
        }
        ArmorMapping exact = BONE_MAP.get(boneName);
        if (exact != null) {
            return exact.slot();
        }
        String lower = boneName.toLowerCase();
        if (lower.contains("helmet") || lower.contains("head")) {
            return EquipmentSlot.HEAD;
        }
        if (lower.contains("shoe") || lower.contains("boot") || lower.contains("foot")) {
            return EquipmentSlot.FEET;
        }
        if (lower.contains("pant") || lower.contains("hip") || lower.contains("booty") || lower.contains("cheek") || lower.contains("leg")) {
            return EquipmentSlot.LEGS;
        }
        return EquipmentSlot.CHEST;
    }

    private static ArmorMapping mappingFor(String boneName) {
        ArmorMapping exact = BONE_MAP.get(boneName);
        if (exact != null) {
            return exact;
        }
        EquipmentSlot slot = slotForBone(boneName);
        BodyPart part = switch (slot) {
            case HEAD -> BodyPart.HEAD;
            case LEGS, FEET -> boneName.endsWith("L") ? BodyPart.LEG_L : BodyPart.LEG_R;
            default -> BodyPart.BODY;
        };
        return new ArmorMapping(part, slot, 0.0F, 1.0F, 0.0F, 1.0F, false);
    }

    public static boolean renderArmorBone(
            PoseStack poseStack,
            GirlEntity entity,
            GeoBone bone,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            VertexConsumer fallbackBuffer
    ) {
        ArmorMapping mapping = mappingFor(bone.getName());
        ItemStack stack = entity.getItemBySlot(mapping.slot());
        if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armor)) {
            return false;
        }

        boolean inner = mapping.slot() == EquipmentSlot.LEGS;
        ArmorMaterial material = armor.getMaterial().value();
        Bounds bounds = BOUNDS_CACHE.computeIfAbsent(bone, GirlArmorHelper::measureBoneBounds);
        if (!bounds.valid()) {
            return true;
        }

        boolean hasFoil = stack.hasFoil();
        int dyedColor = stack.has(DataComponents.DYED_COLOR)
                ? DyedItemColor.getOrDefault(stack, DyedItemColor.LEATHER_COLOR)
                : -1;

        for (ArmorMaterial.Layer layer : material.layers()) {
            ResourceLocation tex = layer.texture(inner);
            int color = layer.dyeable() ? (dyedColor != -1 ? dyedColor : DyedItemColor.LEATHER_COLOR) : -1;
            int r = FastColor.ARGB32.red(color);
            int g = FastColor.ARGB32.green(color);
            int b = FastColor.ARGB32.blue(color);
            int argb = FastColor.ARGB32.color(255, r, g, b);

            VertexConsumer vc = ItemRenderer.getArmorFoilBuffer(
                    bufferSource,
                    RenderType.armorCutoutNoCull(tex),
                    hasFoil
            );
            renderCubesProjected(poseStack, bone, bounds, mapping, vc, packedLight, packedOverlay, argb);
        }
        return true;
    }

    private static void renderCubesProjected(
            PoseStack poseStack,
            GeoBone bone,
            Bounds bounds,
            ArmorMapping mapping,
            VertexConsumer vc,
            int packedLight,
            int packedOverlay,
            int argb
    ) {
        PoseStack.Pose currentPose = poseStack.last();
        Matrix4f poseMatrix = currentPose.pose();
        Matrix3f normalMatrix = currentPose.normal();

        Vector3f localPos = new Vector3f();
        Vector3f localNorm = new Vector3f();
        Vector4f worldPos = new Vector4f();
        float[] uv = new float[2];

        float cx = (bounds.minX + bounds.maxX) * 0.5F;
        float cy = (bounds.minY + bounds.maxY) * 0.5F;
        float cz = (bounds.minZ + bounds.maxZ) * 0.5F;
        float inflate = (mapping.slot() == EquipmentSlot.HEAD) ? 0.010F : 0.012F;
        float scaleX = Math.min(1.08F, (bounds.sizeX() + 2.0F * inflate) / bounds.sizeX());
        float scaleY = Math.min(1.08F, (bounds.sizeY() + 2.0F * inflate) / bounds.sizeY());
        float scaleZ = Math.min(1.08F, (bounds.sizeZ() + 2.0F * inflate) / bounds.sizeZ());

        for (GeoCube cube : bone.getCubes()) {
            poseStack.pushPose();
            RenderUtil.translateToPivotPoint(poseStack, cube);
            RenderUtil.rotateMatrixAroundCube(poseStack, cube);
            RenderUtil.translateAwayFromPivotPoint(poseStack, cube);

            PoseStack.Pose cubePose = poseStack.last();
            Matrix4f cubeMat = cubePose.pose();
            Matrix3f cubeNormMat = cubePose.normal();

            for (GeoQuad quad : cube.quads()) {
                if (quad == null) {
                    continue;
                }
                Vector3f quadNormal = quad.normal();
                localNorm.set(quadNormal).mul(cubeNormMat).normalize();

                for (GeoVertex vertex : quad.vertices()) {
                    localPos.set(vertex.position());
                    projectVertexUV(mapping, bounds, localPos, quadNormal, uv);
                    localPos.set(
                            cx + (localPos.x() - cx) * scaleX,
                            cy + (localPos.y() - cy) * scaleY,
                            cz + (localPos.z() - cz) * scaleZ
                    );
                    worldPos.set(localPos.x(), localPos.y(), localPos.z(), 1.0F).mul(cubeMat);
                    vc.addVertex(
                            worldPos.x(), worldPos.y(), worldPos.z(),
                            argb, uv[0], uv[1],
                            packedOverlay, packedLight,
                            localNorm.x(), localNorm.y(), localNorm.z()
                    );
                }
            }
            poseStack.popPose();
        }
    }

    private static Bounds measureBoneBounds(GeoBone bone) {
        Bounds bounds = new Bounds();
        for (GeoCube cube : bone.getCubes()) {
            for (GeoQuad quad : cube.quads()) {
                if (quad == null) continue;
                for (GeoVertex vertex : quad.vertices()) {
                    Vector3f p = vertex.position();
                    bounds.expand(p.x(), p.y(), p.z());
                }
            }
        }
        return bounds;
    }

    private static void projectVertexUV(ArmorMapping mapping, Bounds b, Vector3f pos, Vector3f normal, float[] out) {
        float nx = (pos.x() - b.minX) / b.sizeX();
        float ny = (b.maxY - pos.y()) / b.sizeY();
        float nz = (pos.z() - b.minZ) / b.sizeZ();

        float uNorm = mapping.uFrom() + nx * (mapping.uTo() - mapping.uFrom());
        float vNorm = mapping.vFrom() + ny * (mapping.vTo() - mapping.vFrom());

        BodyPart part = mapping.part();
        int pw = part.width;
        int ph = part.height;
        int pd = part.depth;
        int baseU = part.texU;
        int baseV = part.texV;

        float pixelU;
        float pixelV;

        if (mapping.sculpted()) {
            boolean front = normal.z() < 0.0F || (normal.z() == 0.0F && pos.z() < (b.minZ + b.maxZ) * 0.5F);
            float faceStartU = front ? (baseU + pd) : (baseU + pd + pw + pd);
            float faceU = front ? uNorm : (1.0F - uNorm);
            pixelU = faceStartU + faceU * pw;
            pixelV = (baseV + pd) + vNorm * ph;
        } else {
            float ax = Math.abs(normal.x());
            float ay = Math.abs(normal.y());
            float az = Math.abs(normal.z());
            boolean noCapUv = part == BodyPart.LEG_R || part == BodyPart.LEG_L || part == BodyPart.BODY;
            if (ay > ax && ay > az && !noCapUv) {
                boolean top = normal.y() > 0.0F;
                float faceStartU = top ? (baseU + pd) : (baseU + pd + pw);
                pixelU = faceStartU + uNorm * pw;
                pixelV = baseV + nz * pd;
            } else if (ay > ax && ay > az) {
                boolean front = pos.z() < (b.minZ + b.maxZ) * 0.5F;
                float faceStartU = front ? (baseU + pd) : (baseU + pd + pw + pd);
                float faceU = front ? uNorm : (1.0F - uNorm);
                pixelU = faceStartU + faceU * pw;
                pixelV = (baseV + pd) + vNorm * ph;
            } else if (ax > az) {
                boolean east = normal.x() > 0.0F;
                float faceStartU = east ? (baseU + pd + pw) : baseU;
                pixelU = faceStartU + nz * pd;
                pixelV = (baseV + pd) + vNorm * ph;
            } else {
                boolean back = normal.z() > 0.0F;
                float faceStartU = back ? (baseU + pd + pw + pd) : (baseU + pd);
                float faceU = back ? (1.0F - uNorm) : uNorm;
                pixelU = faceStartU + faceU * pw;
                pixelV = (baseV + pd) + vNorm * ph;
            }
        }

        out[0] = pixelU / 64.0F;
        out[1] = pixelV / 32.0F;
    }
}

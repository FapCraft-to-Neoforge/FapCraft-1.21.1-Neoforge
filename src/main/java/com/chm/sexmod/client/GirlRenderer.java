package com.chm.sexmod.client;

import com.chm.sexmod.GirlSkins;
import com.chm.sexmod.GirlType;
import com.chm.sexmod.entity.GirlEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;
import software.bernie.geckolib.util.RenderUtil;

import java.util.ArrayDeque;

/**
 * Вырезной проход сущности (entityCutoutNoCull) для совместимости с Iris и Sodium.
 * Риг игрока вынесен в PartnerSkinLayer, предметы в руках — в BlockAndItemGeoLayer (со снятием остаточного наклона цепочки предков),
 * броня на armor*-костях рисуется через GirlArmorHelper.
 */
public final class GirlRenderer extends GeoEntityRenderer<GirlEntity> {
    private static final String[] CAMERA_BONES = {"boyCam", "girlCam", "Head2", "head", "torso", "Torso2"};
    private static final java.util.Map<String, Integer> BONE_HIDE_CLASS = new java.util.HashMap<>();
    private static final java.util.Map<BakedGeoModel, CachedModelBones> MODEL_BONE_CACHE = new java.util.WeakHashMap<>();
    private static final ModelPart FIRST_PERSON_HAND = buildVanillaHandPart();
    private static final java.util.Map<GirlType, GirlEntity> FIRST_PERSON_PROXIES = new java.util.EnumMap<>(GirlType.class);
    private MultiBufferSource activeBufferSource;
    private int activePackedLight;
    private int activePackedOverlay;
    private boolean activeModelHasWeaponBone;
    private boolean activeModelHasOffhandBone;
    private boolean activeShadowPass;

    private record ArmorBoneEntry(GeoBone bone, net.minecraft.world.entity.EquipmentSlot slot) {}

    private static final class CachedModelBones {
        final boolean hasWeaponBone;
        final boolean hasOffhandBone;
        final GeoBone[] steveBones;
        final GeoBone[] alwaysHiddenGenitals;
        final GeoBone[] sceneProps;
        final ArmorBoneEntry[] armorBones;

        CachedModelBones(
                boolean hasWeaponBone,
                boolean hasOffhandBone,
                GeoBone[] steveBones,
                GeoBone[] alwaysHiddenGenitals,
                GeoBone[] sceneProps,
                ArmorBoneEntry[] armorBones
        ) {
            this.hasWeaponBone = hasWeaponBone;
            this.hasOffhandBone = hasOffhandBone;
            this.steveBones = steveBones;
            this.alwaysHiddenGenitals = alwaysHiddenGenitals;
            this.sceneProps = sceneProps;
            this.armorBones = armorBones;
        }
    }

    public GirlRenderer(EntityRendererProvider.Context context) {
        super(context, new GirlModel());
        this.shadowRadius = 0.25F;
        this.addRenderLayer(new PartnerSkinLayer(this));
        this.addRenderLayer(new BlockAndItemGeoLayer<>(this) {
            @Override
            protected ItemStack getStackForBone(GeoBone bone, GirlEntity animatable) {
                if (animatable.inScene()
                        || (animatable.getMainHandItem().isEmpty() && animatable.getOffhandItem().isEmpty())) {
                    return null;
                }
                String name = bone.getName();
                if ("weapon".equals(name)
                        || ("lowerArmR".equals(name) && !GirlRenderer.this.activeModelHasWeaponBone)) {
                    ItemStack main = animatable.getMainHandItem();
                    return main.isEmpty() ? null : main;
                }
                if ("offhand".equals(name)
                        || ("lowerArmL".equals(name)
                        && !GirlRenderer.this.activeModelHasOffhandBone
                        && !hasChildBone(bone, "weapon"))) {
                    ItemStack off = animatable.getOffhandItem();
                    return off.isEmpty() ? null : off;
                }
                return null;
            }

            @Override
            protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, GirlEntity animatable) {
                String boneName = bone.getName();
                boolean isOffhandBone = "offhand".equals(boneName) || "lowerArmL".equals(boneName);
                if (isOffhandBone && !(stack.getItem() instanceof ShieldItem)) {
                    return ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
                }
                return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
            }

            @Override
            public void renderForBone(
                    PoseStack poseStack,
                    GirlEntity animatable,
                    GeoBone bone,
                    RenderType renderType,
                    MultiBufferSource bufferSource,
                    VertexConsumer buffer,
                    float partialTick,
                    int packedLight,
                    int packedOverlay
            ) {
                ItemStack stack = this.getStackForBone(bone, animatable);
                if (stack == null) {
                    return;
                }
                poseStack.pushPose();
                RenderUtil.translateToPivotPoint(poseStack, bone);
                this.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
                poseStack.popPose();
            }

            @Override
            protected void renderStackForBone(
                    PoseStack poseStack,
                    GeoBone bone,
                    ItemStack stack,
                    GirlEntity animatable,
                    MultiBufferSource bufferSource,
                    float partialTick,
                    int packedLight,
                    int packedOverlay
            ) {
                poseStack.pushPose();
                String boneName = bone.getName();
                if ("lowerArmR".equals(boneName) || "lowerArmL".equals(boneName)) {
                    translateToHandAnchor(poseStack, bone);
                }
                // Снимаем строительный rest-наклон по всей цепочке предков (torso -> armR -> lowerArmR[-140°] -> weapon),
                // чтобы осталась только живая поза анимации, где -Z всегда вперёд персонажа, а +Y — вверх.
                cancelAncestorRestRotations(poseStack, bone);

                boolean isOffhand = "offhand".equals(boneName) || "lowerArmL".equals(boneName);
                boolean isSmall = animatable.girlType() == GirlType.GOBLIN
                        || animatable.girlType() == GirlType.KOBOLD
                        || animatable.girlType() == GirlType.BEE;
                float scale = isSmall ? 0.58F : 0.75F;

                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                if (stack.getItem() instanceof ShieldItem) {
                    poseStack.translate(isOffhand ? 0.06F : -0.06F, -0.02F, -0.08F);
                    poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
                    if (isOffhand) {
                        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                    }
                } else if (isOffhand) {
                    poseStack.translate(0.05F, -0.05F, -0.20F);
                    poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
                    poseStack.mulPose(Axis.YP.rotationDegrees(200.0F));
                } else {
                    poseStack.translate(0.0F, 0.05F, -0.10F);
                    poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
                    poseStack.mulPose(Axis.YP.rotationDegrees(-20.0F));
                }
                poseStack.scale(scale, scale, scale);
                super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
                poseStack.popPose();
            }
        });
    }

    private static void translateToHandAnchor(PoseStack poseStack, GeoBone bone) {
        if (bone.getCubes().isEmpty()) {
            poseStack.translate(0.0F, -0.28F, 0.0F);
            return;
        }
        float minX = Float.POSITIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY;
        float minZ = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float maxZ = Float.NEGATIVE_INFINITY;
        boolean found = false;
        for (GeoCube cube : bone.getCubes()) {
            if (cube == null || cube.quads() == null) {
                continue;
            }
            for (GeoQuad quad : cube.quads()) {
                if (quad == null || quad.vertices() == null) {
                    continue;
                }
                for (GeoVertex vertex : quad.vertices()) {
                    if (vertex == null || vertex.position() == null) {
                        continue;
                    }
                    var pos = vertex.position();
                    if (pos.x < minX) minX = pos.x;
                    if (pos.x > maxX) maxX = pos.x;
                    if (pos.y < minY) minY = pos.y;
                    if (pos.z < minZ) minZ = pos.z;
                    if (pos.z > maxZ) maxZ = pos.z;
                    found = true;
                }
            }
        }
        if (!found) {
            poseStack.translate(0.0F, -0.28F, 0.0F);
            return;
        }
        float dx = (minX + maxX) * 0.5F - bone.getPivotX() / 16.0F;
        float dy = (minY + 1.0F / 16.0F) - bone.getPivotY() / 16.0F;
        float dz = (minZ + maxZ) * 0.5F - bone.getPivotZ() / 16.0F;
        poseStack.translate(dx, dy, dz);
    }

    private static void cancelAncestorRestRotations(PoseStack poseStack, GeoBone target) {
        ArrayDeque<GeoBone> chain = new ArrayDeque<>();
        for (GeoBone cur = target; cur != null; cur = cur.getParent()) {
            chain.addFirst(cur);
        }
        Matrix4f rest = new Matrix4f();
        boolean dirty = false;
        for (GeoBone b : chain) {
            BoneSnapshot init = b.getInitialSnapshot();
            if (init == null) {
                continue;
            }
            if (init.getRotZ() != 0.0F) {
                rest.rotateZ(init.getRotZ());
                dirty = true;
            }
            if (init.getRotY() != 0.0F) {
                rest.rotateY(init.getRotY());
                dirty = true;
            }
            if (init.getRotX() != 0.0F) {
                rest.rotateX(init.getRotX());
                dirty = true;
            }
        }
        if (dirty) {
            poseStack.mulPose(rest.invert());
        }
    }

    private static ModelPart buildVanillaHandPart() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hand",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -6.0F, 0.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offset(-5.0F, 2.5F, 0.0F));
        return LayerDefinition.create(mesh, 16, 16).bakeRoot().getChild("hand");
    }

    @Override
    public RenderType getRenderType(GirlEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        SkinPrefetcher.touchTexture(texture);
        return RenderType.entityCutoutNoCull(texture);
    }

    private static boolean hasChildBone(GeoBone bone, String targetName) {
        for (GeoBone child : bone.getChildBones()) {
            if (targetName.equals(child.getName())) {
                return true;
            }
        }
        return false;
    }

    /** Отрисовывает руку от 1-го лица напрямую из 3D-костей armR/lowerArmR активной модели и основной текстуры скина. */
    public static void renderFirstPersonArm(
            GirlType type,
            String skinId,
            InteractionHand hand,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            float swingProgress,
            float equipProgress
    ) {
        boolean right = hand == InteractionHand.MAIN_HAND;
        float side = right ? 1.0F : -1.0F;
        float swing = Mth.sqrt(swingProgress);
        float offsetX = -0.3F * Mth.sin(swing * Mth.PI);
        float offsetY = 0.4F * Mth.sin(swing * Mth.TWO_PI);
        float offsetZ = -0.4F * Mth.sin(swingProgress * Mth.PI);
        float swingSq = Mth.sin(swingProgress * swingProgress * Mth.PI);
        float swingSin = Mth.sin(swing * Mth.PI);

        // 1. Прямой рендер 3D-руки из BakedGeoModel в естественной позе от 1-го лица (без ванильного разворота PlayerModel)
        poseStack.pushPose();
        poseStack.translate(side * (offsetX + 0.82F), offsetY - 0.60F + equipProgress * -0.6F, offsetZ - 0.42F);
        poseStack.mulPose(Axis.YP.rotationDegrees(side * (12.0F + swingSin * 35.0F)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * swingSq * -15.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(106.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * 18.0F));
        if (render3dArmFromModel(type, skinId, poseStack, bufferSource, packedLight)) {
            poseStack.popPose();
            return;
        }
        poseStack.popPose();

        // 2. Fallback на ванильную руку с hand.png, если у модели отсутствует пригодная 3D-кость руки
        poseStack.pushPose();
        poseStack.translate(side * (offsetX + 0.64000005F), offsetY - 0.6F + equipProgress * -0.6F, offsetZ - 0.71999997F);
        poseStack.mulPose(Axis.YP.rotationDegrees(side * 45.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * swingSin * 70.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * swingSq * -20.0F));
        poseStack.translate(side * -1.0F, 3.6F, 3.5F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * 120.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(200.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * -135.0F));
        poseStack.translate(side * 5.6F, 0.0F, 0.0F);
        poseStack.translate(0.5F, 1.1F, 0.0F);
        poseStack.scale(2.8F, 2.8F, 2.8F);

        ResourceLocation handTex = GirlSkins.resolve(type, skinId).handTexture();
        if (handTex == null) {
            handTex = type.handTexture;
        }
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(handTex));
        FIRST_PERSON_HAND.render(poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    private static boolean render3dArmFromModel(
            GirlType type,
            String skinId,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return false;
        }
        GirlEntity proxy = FIRST_PERSON_PROXIES.get(type);
        if (proxy == null || proxy.level() != mc.level) {
            proxy = com.chm.sexmod.registry.ModEntities.get(type).create(mc.level);
            if (proxy == null) {
                return false;
            }
            FIRST_PERSON_PROXIES.put(type, proxy);
        }
        proxy.setDressed(true);
        proxy.setSkinId(skinId == null ? "" : skinId);

        var renderer = mc.getEntityRenderDispatcher().getRenderer(proxy);
        if (!(renderer instanceof GirlRenderer girlRenderer)) {
            return false;
        }
        var geoModel = girlRenderer.getGeoModel();
        ResourceLocation modelLoc = geoModel.getModelResource(proxy);
        ResourceLocation texLoc = geoModel.getTextureResource(proxy);
        if (modelLoc == null || texLoc == null) {
            return false;
        }
        BakedGeoModel baked = geoModel.getBakedModel(modelLoc);
        GeoBone armBone = findFirstPersonArmBone(baked);
        if (armBone == null) {
            return false;
        }

        prepareArmBoneForFirstPerson(armBone, true);
        SkinPrefetcher.touchTexture(texLoc);
        RenderType renderType = RenderType.entityCutoutNoCull(texLoc);
        VertexConsumer buffer = bufferSource.getBuffer(renderType);

        ArmMetrics metrics = computeTransformedArmMetrics(armBone);
        if (metrics != null) {
            // Равномерное масштабирование по длине руки сохраняет пропорции всех 3D-элементов (рукава, браслеты, когти)
            float uniformScale = metrics.length > 0.08F ? Mth.clamp(0.75F / metrics.length, 0.75F, 1.8F) : 1.0F;
            poseStack.scale(uniformScale, uniformScale, uniformScale);
            poseStack.mulPose(metrics.align);
            poseStack.translate(-metrics.shoulder.x, -metrics.shoulder.y, -metrics.shoulder.z);
        } else {
            poseStack.translate(-armBone.getPivotX() / 16.0F, -armBone.getPivotY() / 16.0F, -armBone.getPivotZ() / 16.0F);
        }

        GirlEntity prevAnimatable = girlRenderer.animatable;
        MultiBufferSource prevBufferSource = girlRenderer.activeBufferSource;
        int prevLight = girlRenderer.activePackedLight;
        int prevOverlay = girlRenderer.activePackedOverlay;
        try {
            girlRenderer.animatable = proxy;
            girlRenderer.activeBufferSource = bufferSource;
            girlRenderer.activePackedLight = packedLight;
            girlRenderer.activePackedOverlay = OverlayTexture.NO_OVERLAY;
            girlRenderer.renderRecursively(
                    poseStack,
                    proxy,
                    armBone,
                    renderType,
                    bufferSource,
                    buffer,
                    false,
                    0.0F,
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    0xFFFFFFFF
            );
        } finally {
            girlRenderer.animatable = prevAnimatable;
            girlRenderer.activeBufferSource = prevBufferSource;
            girlRenderer.activePackedLight = prevLight;
            girlRenderer.activePackedOverlay = prevOverlay;
            restoreArmBoneFromSnapshot(armBone);
        }
        return true;
    }

    private static GeoBone findFirstPersonArmBone(BakedGeoModel model) {
        for (String candidate : new String[]{
                "armR", "NewArmR", "RightArm", "rightArm",
                "lowerArmR", "NewLowerArmR", "RightLowerArm", "foreArmR", "handR"
        }) {
            var opt = model.getBone(candidate);
            if (opt.isPresent() && hasVisibleArmCubes(opt.get())) {
                return opt.get();
            }
        }
        return null;
    }

    private static boolean hasVisibleArmCubes(GeoBone bone) {
        if (isExcludedArmChild(bone.getName())) {
            return false;
        }
        if (!bone.getCubes().isEmpty()) {
            return true;
        }
        for (GeoBone child : bone.getChildBones()) {
            if (hasVisibleArmCubes(child)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isExcludedArmChild(String name) {
        String lower = name.toLowerCase(java.util.Locale.ROOT);
        return lower.startsWith("armor")
                || lower.startsWith("weapon")
                || "offhand".equals(lower)
                || "item".equals(lower)
                || "steve".equals(lower)
                || "alex".equals(lower);
    }

    private static boolean isPrimaryArmPartName(String name, String rootName) {
        if (name.equals(rootName)) {
            return true;
        }
        String lower = name.toLowerCase(java.util.Locale.ROOT);
        return lower.contains("arm")
                || lower.contains("hand")
                || lower.contains("sleeve")
                || lower.contains("glove")
                || lower.contains("cuff")
                || lower.contains("wrist")
                || lower.contains("elbow")
                || lower.contains("ellbow")
                || lower.contains("finger")
                || lower.contains("claw")
                || lower.contains("paw");
    }

    private static void restoreArmBoneFromSnapshot(GeoBone bone) {
        bone.setHidden(false);
        bone.setChildrenHidden(false);
        BoneSnapshot init = bone.getInitialSnapshot();
        if (init != null) {
            bone.setPosX(init.getOffsetX());
            bone.setPosY(init.getOffsetY());
            bone.setPosZ(init.getOffsetZ());
            bone.setRotX(init.getRotX());
            bone.setRotY(init.getRotY());
            bone.setRotZ(init.getRotZ());
            bone.setScaleX(init.getScaleX());
            bone.setScaleY(init.getScaleY());
            bone.setScaleZ(init.getScaleZ());
        }
        for (GeoBone child : bone.getChildBones()) {
            restoreArmBoneFromSnapshot(child);
        }
    }

    private static void prepareArmBoneForFirstPerson(GeoBone bone, boolean isRoot) {
        if (isExcludedArmChild(bone.getName())) {
            bone.setHidden(true);
            bone.setChildrenHidden(true);
            return;
        }
        bone.setHidden(false);
        bone.setChildrenHidden(false);
        BoneSnapshot init = bone.getInitialSnapshot();
        if (!isRoot && init != null) {
            bone.setPosX(init.getOffsetX());
            bone.setPosY(init.getOffsetY());
            bone.setPosZ(init.getOffsetZ());
            bone.setRotX(init.getRotX());
            bone.setRotY(init.getRotY());
            bone.setRotZ(init.getRotZ());
            bone.setScaleX(init.getScaleX());
            bone.setScaleY(init.getScaleY());
            bone.setScaleZ(init.getScaleZ());
        } else {
            bone.setPosX(0.0F);
            bone.setPosY(0.0F);
            bone.setPosZ(0.0F);
            bone.setRotX(0.0F);
            bone.setRotY(0.0F);
            bone.setRotZ(0.0F);
            bone.setScaleX(1.0F);
            bone.setScaleY(1.0F);
            bone.setScaleZ(1.0F);
        }
        for (GeoBone child : bone.getChildBones()) {
            prepareArmBoneForFirstPerson(child, false);
        }
    }

    private static final class ArmMetrics {
        final Vector3f shoulder;
        final Quaternionf align;
        final float length;
        final float width;

        ArmMetrics(Vector3f shoulder, Quaternionf align, float length, float width) {
            this.shoulder = shoulder;
            this.align = align;
            this.length = length;
            this.width = width;
        }
    }

    private static ArmMetrics computeTransformedArmMetrics(GeoBone armBone) {
        java.util.List<Vector3f> rootVerts = new java.util.ArrayList<>();
        java.util.List<Vector3f> primaryVerts = new java.util.ArrayList<>();
        java.util.List<Vector3f> allVerts = new java.util.ArrayList<>();
        collectTransformedArmVertices(armBone, new Matrix4f(), armBone.getName(), true, rootVerts, primaryVerts, allVerts);

        java.util.List<Vector3f> verts = !primaryVerts.isEmpty() ? primaryVerts : allVerts;
        if (verts.isEmpty()) {
            return null;
        }

        java.util.List<Vector3f> topSource = !rootVerts.isEmpty() ? rootVerts : verts;
        float rMinX = Float.POSITIVE_INFINITY, rMaxX = Float.NEGATIVE_INFINITY;
        float rMaxY = Float.NEGATIVE_INFINITY;
        float rMinZ = Float.POSITIVE_INFINITY, rMaxZ = Float.NEGATIVE_INFINITY;
        for (Vector3f v : topSource) {
            if (v.x < rMinX) rMinX = v.x;
            if (v.x > rMaxX) rMaxX = v.x;
            if (v.y > rMaxY) rMaxY = v.y;
            if (v.z < rMinZ) rMinZ = v.z;
            if (v.z > rMaxZ) rMaxZ = v.z;
        }
        Vector3f shoulder = new Vector3f((rMinX + rMaxX) * 0.5F, rMaxY, (rMinZ + rMaxZ) * 0.5F);

        float maxDistSq = 0.0F;
        for (Vector3f v : verts) {
            float dSq = v.distanceSquared(shoulder);
            if (dSq > maxDistSq) {
                maxDistSq = dSq;
            }
        }

        Vector3f hand = new Vector3f();
        int handCount = 0;
        if (maxDistSq > 1.0E-5F) {
            float threshold = maxDistSq * 0.65F;
            for (Vector3f v : verts) {
                if (v.distanceSquared(shoulder) >= threshold) {
                    hand.add(v);
                    handCount++;
                }
            }
        }
        Vector3f dir = new Vector3f(0.0F, -1.0F, 0.0F);
        if (handCount > 0) {
            hand.div(handCount);
            Vector3f diff = new Vector3f(hand).sub(shoulder);
            if (diff.lengthSquared() > 1.0E-5F) {
                dir.set(diff).normalize();
            }
        }

        Quaternionf align = new Quaternionf().rotationTo(dir, new Vector3f(0.0F, -1.0F, 0.0F));
        float minX = Float.POSITIVE_INFINITY, maxX = Float.NEGATIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
        float minZ = Float.POSITIVE_INFINITY, maxZ = Float.NEGATIVE_INFINITY;
        Vector3f p = new Vector3f();
        for (Vector3f v : verts) {
            p.set(v).sub(shoulder);
            align.transform(p);
            if (p.x < minX) minX = p.x;
            if (p.x > maxX) maxX = p.x;
            if (p.y < minY) minY = p.y;
            if (p.y > maxY) maxY = p.y;
            if (p.z < minZ) minZ = p.z;
            if (p.z > maxZ) maxZ = p.z;
        }
        float length = maxY - minY;
        float width = ((maxX - minX) + (maxZ - minZ)) * 0.5F;
        return new ArmMetrics(shoulder, align, length, width);
    }

    private static void collectTransformedArmVertices(
            GeoBone bone,
            Matrix4f parentMatrix,
            String rootName,
            boolean isRoot,
            java.util.List<Vector3f> rootVerts,
            java.util.List<Vector3f> primaryVerts,
            java.util.List<Vector3f> allVerts
    ) {
        if (bone.isHidden()) {
            return;
        }
        Matrix4f mat = new Matrix4f(parentMatrix);
        if (!isRoot) {
            mat.translate(bone.getPivotX() / 16.0F, bone.getPivotY() / 16.0F, bone.getPivotZ() / 16.0F);
            mat.translate(bone.getPosX() / 16.0F, bone.getPosY() / 16.0F, bone.getPosZ() / 16.0F);
            mat.rotateZ(bone.getRotZ());
            mat.rotateY(bone.getRotY());
            mat.rotateX(bone.getRotX());
            mat.scale(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ());
            mat.translate(-bone.getPivotX() / 16.0F, -bone.getPivotY() / 16.0F, -bone.getPivotZ() / 16.0F);
        }
        boolean primary = isPrimaryArmPartName(bone.getName(), rootName);
        for (GeoCube cube : bone.getCubes()) {
            Matrix4f cubeMat = mat;
            var cp = cube.pivot();
            var cr = cube.rotation();
            if (cr.x != 0.0 || cr.y != 0.0 || cr.z != 0.0) {
                cubeMat = new Matrix4f(mat);
                cubeMat.translate((float) (cp.x / 16.0), (float) (cp.y / 16.0), (float) (cp.z / 16.0));
                cubeMat.rotateZ((float) cr.z);
                cubeMat.rotateY((float) cr.y);
                cubeMat.rotateX((float) cr.x);
                cubeMat.translate((float) (-cp.x / 16.0), (float) (-cp.y / 16.0), (float) (-cp.z / 16.0));
            }
            for (GeoQuad quad : cube.quads()) {
                if (quad == null) {
                    continue;
                }
                for (GeoVertex v : quad.vertices()) {
                    Vector3f pos = new Vector3f(v.position().x(), v.position().y(), v.position().z());
                    cubeMat.transformPosition(pos);
                    allVerts.add(pos);
                    if (primary) {
                        primaryVerts.add(pos);
                    }
                    if (isRoot) {
                        rootVerts.add(pos);
                    }
                }
            }
        }
        for (GeoBone child : bone.getChildBones()) {
            collectTransformedArmVertices(child, mat, rootName, false, rootVerts, primaryVerts, allVerts);
        }
    }

    @Override
    public void preRender(
            PoseStack poseStack,
            GirlEntity entity,
            BakedGeoModel model,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            int renderColor
    ) {
        this.activeBufferSource = bufferSource;
        this.activePackedLight = packedLight;
        this.activePackedOverlay = packedOverlay;
        this.activeShadowPass = IrisCompat.isRenderingShadowPass();
        CachedModelBones cached = getCachedModelBones(model);
        this.activeModelHasWeaponBone = cached.hasWeaponBone;
        this.activeModelHasOffhandBone = cached.hasOffhandBone;
        super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, renderColor);
        if (!isReRender) {
            boolean inScene = entity.inScene();
            for (GeoBone bone : cached.alwaysHiddenGenitals) {
                PartnerSkinLayer.hideRecursively(bone);
            }
            if (!inScene) {
                for (GeoBone bone : cached.steveBones) {
                    PartnerSkinLayer.hideRecursively(bone);
                }
                for (GeoBone bone : cached.sceneProps) {
                    PartnerSkinLayer.hideRecursively(bone);
                }
                for (ArmorBoneEntry entry : cached.armorBones) {
                    if (entity.getItemBySlot(entry.slot).isEmpty() || entity.isArmorSlotHidden(entry.slot)) {
                        PartnerSkinLayer.hideRecursively(entry.bone);
                    } else {
                        showRecursively(entry.bone);
                    }
                }
            }
        }
        if (!this.activeShadowPass && isLocalRider(entity)) {
            for (String boneName : CAMERA_BONES) {
                model.getBone(boneName).ifPresent(b -> b.setTrackingMatrices(true));
            }
        }
    }

    private static void showRecursively(GeoBone bone) {
        bone.setHidden(false);
        bone.setChildrenHidden(false);
        for (GeoBone child : bone.getChildBones()) {
            showRecursively(child);
        }
    }

    private static CachedModelBones getCachedModelBones(BakedGeoModel model) {
        CachedModelBones cached = MODEL_BONE_CACHE.get(model);
        if (cached != null) {
            return cached;
        }
        java.util.List<GeoBone> steve = new java.util.ArrayList<>();
        java.util.List<GeoBone> genitals = new java.util.ArrayList<>();
        java.util.List<GeoBone> props = new java.util.ArrayList<>();
        java.util.List<ArmorBoneEntry> armor = new java.util.ArrayList<>();
        for (GeoBone top : model.topLevelBones()) {
            collectHideBonesRecursive(top, steve, genitals, props);
            collectArmorBonesRecursive(top, armor);
        }
        cached = new CachedModelBones(
                model.getBone("weapon").isPresent(),
                model.getBone("offhand").isPresent(),
                steve.toArray(GeoBone[]::new),
                genitals.toArray(GeoBone[]::new),
                props.toArray(GeoBone[]::new),
                armor.toArray(ArmorBoneEntry[]::new)
        );
        MODEL_BONE_CACHE.put(model, cached);
        return cached;
    }

    private static void collectHideBonesRecursive(
            GeoBone bone,
            java.util.List<GeoBone> steve,
            java.util.List<GeoBone> genitals,
            java.util.List<GeoBone> props
    ) {
        int cls = classifyBoneHide(bone.getName());
        if (cls == 3) {
            steve.add(bone);
            return;
        }
        if (cls == 2) {
            genitals.add(bone);
            return;
        }
        if (cls == 1) {
            props.add(bone);
        }
        for (GeoBone child : bone.getChildBones()) {
            collectHideBonesRecursive(child, steve, genitals, props);
        }
    }

    private static void collectArmorBonesRecursive(GeoBone bone, java.util.List<ArmorBoneEntry> armor) {
        String name = bone.getName();
        if (name.length() >= 5 && name.regionMatches(true, 0, "armor", 0, 5)) {
            armor.add(new ArmorBoneEntry(bone, GirlArmorHelper.slotForBone(name)));
            return;
        }
        for (GeoBone child : bone.getChildBones()) {
            collectArmorBonesRecursive(child, armor);
        }
    }

    private static int classifyBoneHide(String raw) {
        Integer cached = BONE_HIDE_CLASS.get(raw);
        if (cached != null) {
            return cached;
        }
        String lower = raw.toLowerCase(java.util.Locale.ROOT);
        int cls = 0;
        if ("steve".equals(lower) || "alex".equals(lower) || "steve2".equals(lower)) {
            cls = 3;
        } else if (GirlModel.isHiddenGenitalBone(lower)) {
            cls = 2;
        } else if (lower.startsWith("spider_web") || lower.contains("cobweb")
                || "donut".equals(lower) || "bakchair".equals(lower) || "sofa".equals(lower)) {
            cls = 1;
        }
        if (BONE_HIDE_CLASS.size() < 4096) {
            BONE_HIDE_CLASS.put(raw, cls);
        }
        return cls;
    }

    @Override
    public void renderCubesOfBone(
            PoseStack poseStack,
            GeoBone bone,
            VertexConsumer buffer,
            int packedLight,
            int packedOverlay,
            int colour
    ) {
        if (bone != null && bone.getName().length() >= 5 && bone.getName().regionMatches(true, 0, "armor", 0, 5)) {
            if (this.animatable != null
                    && !this.animatable.inScene()
                    && !this.animatable.isArmorSlotHidden(GirlArmorHelper.slotForBone(bone.getName()))
                    && this.activeBufferSource != null
                    && GirlArmorHelper.isMappedArmorBone(bone.getName())) {
                GirlArmorHelper.renderArmorBone(
                        poseStack, this.animatable, bone, this.activeBufferSource, packedLight, packedOverlay, buffer);
            }
            return;
        }
        if (PartnerSkinLayer.renderingPartnerArmPass && bone != null) {
            if (isElbowFanBone(bone)) {
                var cubes = bone.getCubes();
                this.renderCube(poseStack, cubes.get(0), buffer, packedLight, packedOverlay, colour);
                if (cubes.size() > 7) {
                    renderOffsetCube(poseStack, cubes.get(7), buffer, packedLight, packedOverlay, colour);
                }
                return;
            }
            if (isLowerArmOverlayBone(bone)) {
                var cubes = bone.getCubes();
                if (cubes.size() == 2) {
                    this.renderCube(poseStack, cubes.get(1), buffer, packedLight, packedOverlay, colour);
                    renderOffsetCube(poseStack, cubes.get(0), buffer, packedLight, packedOverlay, colour);
                    return;
                }
            }
            String lowerName = bone.getName().toLowerCase(java.util.Locale.ROOT);
            if ("leftsleeve".equals(lowerName) || "rightsleeve".equals(lowerName)) {
                for (GeoCube cube : bone.getCubes()) {
                    renderOffsetCube(poseStack, cube, buffer, packedLight, packedOverlay, colour);
                }
                return;
            }
        }
        super.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, colour);
    }

    private void renderOffsetCube(
            PoseStack poseStack,
            GeoCube cube,
            VertexConsumer buffer,
            int packedLight,
            int packedOverlay,
            int colour
    ) {
        poseStack.pushPose();
        poseStack.scale(1.06F, 1.06F, 1.06F);
        this.renderCube(poseStack, cube, buffer, packedLight, packedOverlay, colour);
        poseStack.popPose();
    }

    private static boolean isElbowFanBone(GeoBone bone) {
        if (bone.getCubes().size() != 26) {
            return false;
        }
        String n = bone.getName();
        return "leftArmSteve".equals(n) || "rightArmSteve".equals(n)
                || "leftArmAlex".equals(n) || "rightArmAlex".equals(n);
    }

    private static boolean isLowerArmOverlayBone(GeoBone bone) {
        String n = bone.getName();
        return "leftLowerArmSteve".equals(n) || "rightLowerArmSteve".equals(n)
                || "leftLowerArmAlex".equals(n) || "rightLowerArmAlex".equals(n);
    }

    @Override
    public void postRender(
            PoseStack poseStack,
            GirlEntity entity,
            BakedGeoModel model,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            int renderColor
    ) {
        super.postRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, renderColor);
        if (!this.activeShadowPass && isLocalRider(entity)) {
            for (String boneName : CAMERA_BONES) {
                model.getBone(boneName).ifPresent(b -> recordWorldPos(entity.getId(), boneName, b));
            }
        }
    }

    private static void recordWorldPos(int entityId, String boneName, GeoBone bone) {
        Vector3d pos = bone.getWorldPosition();
        if (pos.x != 0.0D || pos.y != 0.0D || pos.z != 0.0D) {
            SceneCamera.noteWorldPos(entityId, boneName, pos.x, pos.y, pos.z);
        }
    }

    private static boolean isLocalRider(GirlEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && entity.getFirstPassenger() == mc.player;
    }
}

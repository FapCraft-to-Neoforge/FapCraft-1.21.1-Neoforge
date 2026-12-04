package com.chm.sexmod.client;

import com.chm.sexmod.SexMod;
import com.chm.sexmod.entity.GirlEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Отрисовка рига игрока ("steve") и гениталий отдельным проходом после основной модели,
 * чтобы не переключать буферы посреди кости и не ломать проход сущностей Iris/Sodium.
 * Для cock/ballL/ballR используется partner_parts.png, т.к. их UV лежат на координатах (0,0)/(5,1),
 * которые на текстурах девушек полностью прозрачны.
 */
public final class PartnerSkinLayer extends GeoRenderLayer<GirlEntity> {
    private static final ResourceLocation PARTS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "textures/entity/partner_parts.png");
    private static final Set<String> ALEX_ARMS = Set.of("leftarmalex", "leftlowerarmalex", "rightarmalex", "rightlowerarmalex");
    private static final Set<String> STEVE_ARMS = Set.of("leftarmsteve", "leftlowerarmsteve", "rightarmsteve", "rightlowerarmsteve");
    private static final Set<String> GENITAL_ROOTS = Set.of("cock", "balll", "ballr");
    public static boolean renderingPartnerArmPass = false;

    private record Visibility(boolean hidden, boolean childrenHidden) {}

    public PartnerSkinLayer(GeoRenderer<GirlEntity> renderer) {
        super(renderer);
    }

    @Override
    public void render(
            PoseStack poseStack,
            GirlEntity entity,
            BakedGeoModel model,
            RenderType renderType,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            float partialTick,
            int packedLight,
            int packedOverlay
    ) {
        if (IrisCompat.isRenderingShadowPass()) {
            return;
        }
        if (!(entity.getFirstPassenger() instanceof AbstractClientPlayer partner)) {
            return;
        }
        GeoBone steve = model.getBone("steve").orElse(null);
        if (steve == null) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        boolean firstPerson = partner == mc.player && mc.options.getCameraType().isFirstPerson();
        boolean slim = partner.getSkin().model() == PlayerSkin.Model.SLIM;
        boolean skipDetails = mc.player != null && entity.distanceToSqr(mc.player) > 1024.0D;

        Map<GeoBone, Visibility> saved = new IdentityHashMap<>();
        snapshotRelevant(model, steve, saved);
        try {
            // Pass 1: тело игрока со скином партнёра (без гениталий и без Head2 в 1-м лице)
            isolateRig(model, steve);
            applyRigBone(steve, slim, firstPerson, false, false);

            RenderType skinType = RenderType.entityCutout(partner.getSkin().texture());
            renderingPartnerArmPass = true;
            try {
                this.getRenderer().reRender(
                        model, poseStack, bufferSource, entity, skinType,
                        bufferSource.getBuffer(skinType), partialTick, packedLight, packedOverlay, 0xFFFFFFFF);
            } finally {
                renderingPartnerArmPass = false;
            }

            // Pass 2: гениталии внутри steve с текстурой partner_parts.png
            if (!skipDetails) {
                isolateRig(model, steve);
                applyRigBone(steve, slim, firstPerson, true, false);

                RenderType partsType = RenderType.entityCutoutNoCull(PARTS_TEXTURE);
                this.getRenderer().reRender(
                        model, poseStack, bufferSource, entity, partsType,
                        bufferSource.getBuffer(partsType), partialTick, packedLight, packedOverlay, 0xFFFFFFFF);
            }
        } finally {
            restoreAll(saved);
        }
    }

    /** Снимает состояние только с корней модели, пути к steve и самого поддерева steve (~30 костей вместо ~2000). */
    private static void snapshotRelevant(BakedGeoModel model, GeoBone steve, Map<GeoBone, Visibility> out) {
        for (GeoBone top : model.topLevelBones()) {
            putVisibility(top, out);
        }
        for (GeoBone cur = steve; cur != null; cur = cur.getParent()) {
            putVisibility(cur, out);
            GeoBone parent = cur.getParent();
            if (parent != null) {
                for (GeoBone sibling : parent.getChildBones()) {
                    if (sibling != cur) {
                        putVisibility(sibling, out);
                    }
                }
            }
        }
        snapshotBone(steve, out);
    }

    private static void putVisibility(GeoBone bone, Map<GeoBone, Visibility> out) {
        out.putIfAbsent(bone, new Visibility(bone.isHidden(), bone.isHidingChildren()));
    }

    private static void snapshotBone(GeoBone bone, Map<GeoBone, Visibility> out) {
        putVisibility(bone, out);
        for (GeoBone child : bone.getChildBones()) {
            snapshotBone(child, out);
        }
    }

    public static void hideRecursively(GeoBone bone) {
        bone.setHidden(true);
        bone.setChildrenHidden(true);
        for (GeoBone child : bone.getChildBones()) {
            hideRecursively(child);
        }
    }

    private static void restoreAll(Map<GeoBone, Visibility> saved) {
        for (Map.Entry<GeoBone, Visibility> entry : saved.entrySet()) {
            GeoBone bone = entry.getKey();
            Visibility vis = entry.getValue();
            bone.setHidden(vis.hidden());
            bone.setChildrenHidden(vis.childrenHidden());
        }
    }

    private static void isolateRig(BakedGeoModel model, GeoBone steve) {
        for (GeoBone top : model.topLevelBones()) {
            top.setHidden(true);
            top.setChildrenHidden(true);
        }
        for (GeoBone cur = steve; cur != null; cur = cur.getParent()) {
            cur.setHidden(false);
            cur.setChildrenHidden(false);
            GeoBone parent = cur.getParent();
            if (parent != null) {
                for (GeoBone sibling : parent.getChildBones()) {
                    if (sibling != cur) {
                        sibling.setHidden(true);
                        sibling.setChildrenHidden(true);
                    }
                }
            }
        }
    }

    private static void applyRigBone(GeoBone bone, boolean slim, boolean firstPerson, boolean partsPass, boolean underGenital) {
        String name = bone.getName().toLowerCase(Locale.ROOT);
        boolean isGenital = underGenital || GENITAL_ROOTS.contains(name)
                || name.contains("cock") || name.contains("nut") || name.contains("dick") || name.contains("penis");

        if (partsPass) {
            bone.setHidden(!isGenital);
            bone.setChildrenHidden(false);
        } else {
            if (isGenital) {
                bone.setHidden(true);
                bone.setChildrenHidden(true);
                return;
            }
            boolean hideArm = (ALEX_ARMS.contains(name) && !slim) || (STEVE_ARMS.contains(name) && slim);
            boolean hideHead = firstPerson && "head2".equals(name);
            bone.setHidden(hideArm || hideHead);
            bone.setChildrenHidden(hideArm);
        }

        for (GeoBone child : bone.getChildBones()) {
            applyRigBone(child, slim, firstPerson, partsPass, isGenital);
        }
    }
}

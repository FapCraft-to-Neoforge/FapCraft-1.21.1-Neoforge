package com.chm.sexmod.client;

import com.chm.sexmod.SexMod;
import com.chm.sexmod.item.AlliesLampItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/** GeckoLib-рендерер лампы Элли: скрывает встроенные гигантские руки Стива и аккуратно ставит лампу в руке/слоте. */
public final class AlliesLampRenderer extends GeoItemRenderer<AlliesLampItem> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "geo/allie/lamp.geo.json");
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "textures/entity/allie/lamp.png");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "animations/allie/lamp.animation.json");

    public AlliesLampRenderer() {
        super(new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(AlliesLampItem animatable) {
                return MODEL;
            }

            @Override
            public ResourceLocation getTextureResource(AlliesLampItem animatable) {
                return TEXTURE;
            }

            @Override
            public ResourceLocation getAnimationResource(AlliesLampItem animatable) {
                return ANIMATION;
            }
        });
    }

    @Override
    public RenderType getRenderType(AlliesLampItem animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public void renderByItem(
            ItemStack stack,
            ItemDisplayContext transformType,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        poseStack.pushPose();
        if (transformType == ItemDisplayContext.GUI) {
            poseStack.translate(0.5D, 0.08D, 0.5D);
            poseStack.mulPose(Axis.XP.rotationDegrees(22.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(35.0F));
            poseStack.scale(1.12F, 1.12F, 1.12F);
            poseStack.translate(-0.5D, -0.05D, -0.5D);
        }
        super.renderByItem(stack, transformType, poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();
    }

    @Override
    public void preRender(
            PoseStack poseStack,
            AlliesLampItem animatable,
            BakedGeoModel model,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            int colour
    ) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
        hideBone(model, "rightArm");
        hideBone(model, "leftArm");
    }

    private static void hideBone(BakedGeoModel model, String name) {
        model.getBone(name).ifPresent(bone -> {
            bone.setHidden(true);
            bone.setChildrenHidden(true);
        });
    }
}

package com.chm.sexmod.client;

import com.chm.sexmod.GirlSkins;
import com.chm.sexmod.GirlType;
import com.chm.sexmod.entity.GirlEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class GirlModel extends GeoModel<GirlEntity> {
    private static final Set<String> HIDDEN_UNLESS_SCENE = Set.of(
            "items", "coin", "weaponstart", "weaponend", "boycam", "girlcam", "girlcam2",
            "spider_web", "spider_web_3", "cobweb", "web", "donut", "bakchair", "sofa",
            "portal", "portal2", "bed");
    private static final Set<String> LUNA_OUTFIT_BONES = Set.of(
            "bra", "brar", "bral", "cloth", "clothes", "panties", "underwear", "bikini", "skirt", "shirt", "apron", "jacket", "coat", "hoodie");
    private static final Set<String> CHEST_OUTFIT_BONES = Set.of(
            "bra", "bra2", "bra3", "bral", "brar", "bralside", "brarside", "bralside2", "brarside2",
            "bralside3", "brarside3", "branatal", "whitebra", "jenny_bluebra",
            "boobs2", "boobs3", "boobs4", "clothes", "cloth", "shirttop", "shirtbottom", "dress");
    private static final float CHEST_OUTFIT_SCALE = 1.015F;
    private static final float CHEST_OUTFIT_Z_OFFSET = 0.02F;

    private static final class CachedLayout {
        GeoBone probe;
        final List<GeoBone> alwaysHidden = new ArrayList<>();
        final List<GeoBone> lunaOutfit = new ArrayList<>();
        final List<GeoBone> detachedChestOutfit = new ArrayList<>();
        final List<GeoBone> chestOutfitOffset = new ArrayList<>();
        final List<GeoBone> armorHelmet = new ArrayList<>();
        final List<GeoBone> armorChest = new ArrayList<>();
        final List<GeoBone> armorLegs = new ArrayList<>();
        final List<GeoBone> armorFeet = new ArrayList<>();
        GeoBone cum;
        GeoBone bedSlime;
        GeoBone bedSlimeLayer;
        GeoBone slime;
        GeoBone figure;
        GeoBone upperBody;
        GeoBone dress;
        GeoBone head;
        GeoBone hat;
        GeoBone boobs;
        GeoBone boobsSlime;
        GeoBone bia;
    }

    private final Map<ResourceLocation, CachedLayout> layoutCache = new HashMap<>();
    private final Map<Long, ResourceLocation> lastModelPerInstance = new HashMap<>();

    @Override
    public ResourceLocation getModelResource(GirlEntity entity) {
        GirlSkins.SkinVariant skin = GirlSkins.resolve(entity.girlType(), entity.getSkinId());
        if (!entity.isDressed() && skin.nudeModel() != null) {
            return skin.nudeModel();
        }
        return skin.model();
    }

    @Override
    public ResourceLocation getTextureResource(GirlEntity entity) {
        return GirlSkins.resolve(entity.girlType(), entity.getSkinId()).texture();
    }

    @Override
    public ResourceLocation getAnimationResource(GirlEntity entity) {
        return entity.girlType().animations;
    }

    @Override
    public void setCustomAnimations(GirlEntity entity, long instanceId, AnimationState<GirlEntity> animationState) {
        // Восстанавливаем только голову в её родной InitialSnapshot у активной сейчас модели,
        // чтобы поворот головы взглядом не накапливался в клипах без ключей на head.
        if (entity.isProxyMode() && !entity.inScene()) {
            GeoBone activeHead = this.getAnimationProcessor().getBone("head");
            if (activeHead != null) {
                BoneSnapshot init = activeHead.getInitialSnapshot();
                activeHead.setRotX(init.getRotX());
                activeHead.setRotY(init.getRotY());
                activeHead.setRotZ(init.getRotZ());
            }
        }

        ResourceLocation activeModelKey = this.getModelResource(entity);
        ResourceLocation prevModelKey = this.lastModelPerInstance.put(instanceId, activeModelKey);
        if (this.lastModelPerInstance.size() > 256) {
            this.lastModelPerInstance.clear();
            this.lastModelPerInstance.put(instanceId, activeModelKey);
        }
        if (prevModelKey != null && !prevModelKey.equals(activeModelKey)) {
            for (GeoBone bone : this.getAnimationProcessor().getRegisteredBones()) {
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
                bone.setHidden(false);
                bone.setChildrenHidden(false);
            }
            CachedLayout oldCache = this.layoutCache.get(activeModelKey);
            if (oldCache != null) {
                oldCache.probe = null;
            }
        }

        CachedLayout layout = this.layoutFor(activeModelKey);
        if (!entity.inScene()) {
            for (GeoBone bone : layout.chestOutfitOffset) {
                if (bone == layout.dress && entity.girlType() == GirlType.SLIME) {
                    continue;
                }
                BoneSnapshot init = bone.getInitialSnapshot();
                if (init != null) {
                    bone.setPosZ(init.getOffsetZ());
                }
            }
        }

        super.setCustomAnimations(entity, instanceId, animationState);
        boolean inScene = entity.inScene();
        boolean showCum = false;
        boolean showBedSlime = false;
        if (inScene) {
            String anim = entity.getAnimation().toLowerCase(Locale.ROOT);
            showCum = anim.contains("cum");
            showBedSlime = anim.contains("doggy");
        }

        if (!entity.inScene()) {
            resetBoneScaleAndVisibility(layout.boobs);
            if (entity.girlType() == GirlType.SLIME) {
                resetCollapsedScale(layout.boobsSlime);
                resetCollapsedScale(layout.dress);
            } else {
                resetBoneScaleAndVisibility(layout.boobsSlime);
                resetBoneScaleAndVisibility(layout.dress);
            }
            resetBoneScaleAndVisibility(layout.upperBody);
            for (GeoBone bone : layout.lunaOutfit) {
                resetBoneScaleAndVisibility(bone);
            }
            for (GeoBone bone : layout.detachedChestOutfit) {
                resetBoneScaleAndVisibility(bone);
            }
            for (GeoBone bone : layout.chestOutfitOffset) {
                if (bone == layout.dress && entity.girlType() == GirlType.SLIME) {
                    continue;
                }
                resetBoneScaleAndVisibility(bone);
            }
        }
        for (GeoBone bone : layout.alwaysHidden) {
            bone.setHidden(true);
            bone.setChildrenHidden(true);
        }
        boolean allowArmor = !entity.inScene();
        setArmorGroupVisible(layout.armorHelmet, allowArmor && !entity.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && !entity.isArmorSlotHidden(EquipmentSlot.HEAD));
        setArmorGroupVisible(layout.armorChest, allowArmor && !entity.getItemBySlot(EquipmentSlot.CHEST).isEmpty() && !entity.isArmorSlotHidden(EquipmentSlot.CHEST));
        setArmorGroupVisible(layout.armorLegs, allowArmor && !entity.getItemBySlot(EquipmentSlot.LEGS).isEmpty() && !entity.isArmorSlotHidden(EquipmentSlot.LEGS));
        setArmorGroupVisible(layout.armorFeet, allowArmor && !entity.getItemBySlot(EquipmentSlot.FEET).isEmpty() && !entity.isArmorSlotHidden(EquipmentSlot.FEET));
        GirlSkins.SkinVariant activeSkin = GirlSkins.resolve(entity.girlType(), entity.getSkinId());
        if (entity.girlType() == GirlType.LUNA || activeSkin.nudeModel() == null) {
            setArmorGroupVisible(layout.lunaOutfit, entity.isDressed());
            if (entity.girlType() != GirlType.SLIME && layout.dress != null) {
                layout.dress.setHidden(!entity.isDressed());
                layout.dress.setChildrenHidden(!entity.isDressed());
            }
        }
        if (layout.cum != null) {
            layout.cum.setHidden(!showCum);
            layout.cum.setChildrenHidden(!showCum);
        }
        if (layout.bedSlime != null) {
            layout.bedSlime.setHidden(!showBedSlime);
            layout.bedSlime.setChildrenHidden(!showBedSlime);
        }
        if (layout.bedSlimeLayer != null) {
            layout.bedSlimeLayer.setHidden(!showBedSlime);
            layout.bedSlimeLayer.setChildrenHidden(!showBedSlime);
        }
        if (layout.bia != null) {
            String anim = entity.getAnimation();
            boolean showBia = entity.inScene() && (anim.startsWith("p232_") || anim.startsWith("p243_"));
            layout.bia.setHidden(!showBia);
            layout.bia.setChildrenHidden(!showBia);
        }

        if (entity.isProxyMode() && !entity.inScene() && layout.head != null) {
            float pitch = Mth.clamp(entity.getProxyPitch(), -55.0F, 55.0F) * Mth.DEG_TO_RAD * 0.75F;
            float netYaw = Mth.clamp(entity.getProxyNetYaw(), -50.0F, 50.0F) * Mth.DEG_TO_RAD * 0.85F;
            layout.head.setRotX(layout.head.getRotX() - pitch);
            layout.head.setRotY(layout.head.getRotY() - netYaw);
        }

        // У Слизня внешняя оболочка/платье/волосы (figure -> dress -> hat -> hair1..3, boobsSlime)
        // лежат в отдельном корне "figure" и синхронизируются 1-в-1 дельтой от исходного снапшота без двойного умножения.
        // Выполняется до раннего выхода shadow pass, чтобы тень оболочки под Iris не застывала на месте.
        if (entity.girlType() == GirlType.SLIME) {
            copyBoneDelta(layout.slime, layout.figure);
            copyBoneDelta(layout.upperBody, layout.dress);
            copyBoneDelta(layout.head, layout.hat);
            copyBoneDelta(layout.boobs, layout.boobsSlime);
        }

        if (IrisCompat.isRenderingShadowPass()) {
            return;
        }

        // Ограничиваем уход груди/лифа внутрь торса у Луны при анимации бега/ходьбы.
        if (entity.girlType() == GirlType.LUNA && !entity.inScene() && layout.boobs != null) {
            BoneSnapshot init = layout.boobs.getInitialSnapshot();
            if (init != null) {
                if (layout.boobs.getPosZ() > init.getOffsetZ() + 0.05F) {
                    layout.boobs.setPosZ(init.getOffsetZ() + 0.05F);
                }
                if (layout.boobs.getRotX() < init.getRotX() - 0.22F) {
                    layout.boobs.setRotX(init.getRotX() - 0.22F);
                }
            }
        }

        // Синхронизируем физику/движение груди с отделёнными костями одежды на торсе у кастомных скинов (кроме Слизня — у него своя оболочка boobsSlime).
        if (!entity.inScene() && entity.girlType() != GirlType.SLIME && layout.boobs != null && !layout.detachedChestOutfit.isEmpty()) {
            BoneSnapshot bInit = layout.boobs.getInitialSnapshot();
            if (bInit != null) {
                float dRotX = layout.boobs.getRotX() - bInit.getRotX();
                float dRotY = layout.boobs.getRotY() - bInit.getRotY();
                float dRotZ = layout.boobs.getRotZ() - bInit.getRotZ();
                float dPosY = layout.boobs.getPosY() - bInit.getOffsetY();
                float dPosZ = layout.boobs.getPosZ() - bInit.getOffsetZ();
                for (GeoBone outfit : layout.detachedChestOutfit) {
                    BoneSnapshot oInit = outfit.getInitialSnapshot();
                    if (oInit != null) {
                        outfit.setRotX(oInit.getRotX() + dRotX);
                        outfit.setRotY(oInit.getRotY() + dRotY);
                        outfit.setRotZ(oInit.getRotZ() + dRotZ);
                        outfit.setPosY(oInit.getOffsetY() + dPosY);
                        outfit.setPosZ(oInit.getOffsetZ() + dPosZ);
                    }
                }
            }
        }

        // Гарантированный микровынос слоя одежды на груди (-Z и лёгкий радиальный scale) против Z-fighting под Iris.
        if (!entity.inScene() && !layout.chestOutfitOffset.isEmpty()) {
            for (GeoBone outfit : layout.chestOutfitOffset) {
                if ((outfit == layout.dress && entity.girlType() == GirlType.SLIME)
                        || outfit.isHidden()
                        || outfit.getScaleX() <= 0.001F) {
                    continue;
                }
                outfit.setScaleX(outfit.getScaleX() * CHEST_OUTFIT_SCALE);
                outfit.setScaleY(outfit.getScaleY() * CHEST_OUTFIT_SCALE);
                outfit.setScaleZ(outfit.getScaleZ() * CHEST_OUTFIT_SCALE);
                outfit.setPosZ(outfit.getPosZ() - CHEST_OUTFIT_Z_OFFSET);
            }
        }
    }

    private CachedLayout layoutFor(ResourceLocation modelKey) {
        if (this.layoutCache.size() > 64) {
            this.layoutCache.clear();
        }
        CachedLayout cache = this.layoutCache.computeIfAbsent(modelKey, k -> new CachedLayout());
        Collection<GeoBone> registered = this.getAnimationProcessor().getRegisteredBones();
        Iterator<GeoBone> it = registered.iterator();
        GeoBone probe = it.hasNext() ? it.next() : null;
        if (probe != null && probe == cache.probe) {
            return cache;
        }
        cache.probe = probe;
        cache.alwaysHidden.clear();
        cache.lunaOutfit.clear();
        cache.detachedChestOutfit.clear();
        cache.chestOutfitOffset.clear();
        cache.armorHelmet.clear();
        cache.armorChest.clear();
        cache.armorLegs.clear();
        cache.armorFeet.clear();
        cache.cum = null;
        cache.bedSlime = null;
        cache.bedSlimeLayer = null;
        cache.slime = null;
        cache.figure = null;
        cache.upperBody = null;
        cache.dress = null;
        cache.head = null;
        cache.hat = null;
        cache.boobs = null;
        cache.boobsSlime = null;
        cache.bia = null;
        for (GeoBone bone : registered) {
            String rawName = bone.getName();
            String name = rawName.toLowerCase(Locale.ROOT);
            if (name.startsWith("armor")) {
                EquipmentSlot slot = GirlArmorHelper.slotForBone(rawName);
                switch (slot) {
                    case HEAD -> cache.armorHelmet.add(bone);
                    case LEGS -> cache.armorLegs.add(bone);
                    case FEET -> cache.armorFeet.add(bone);
                    default -> cache.armorChest.add(bone);
                }
            } else if (HIDDEN_UNLESS_SCENE.contains(name)
                    || "steve".equals(name)
                    || "alex".equals(name)
                    || isHiddenGenitalBone(name)) {
                cache.alwaysHidden.add(bone);
            } else if ("cum".equals(name)) {
                cache.cum = bone;
            } else if ("bedslime".equals(name)) {
                cache.bedSlime = bone;
            } else if ("bedslimelayer".equals(name)) {
                cache.bedSlimeLayer = bone;
            } else if ("slime".equals(rawName)) {
                cache.slime = bone;
            } else if ("figure".equals(rawName)) {
                cache.figure = bone;
            } else if ("upperBody".equals(rawName)) {
                cache.upperBody = bone;
            } else if ("dress".equals(rawName)) {
                cache.dress = bone;
            } else if ("head".equals(rawName)) {
                cache.head = bone;
            } else if ("hat".equals(rawName)) {
                cache.hat = bone;
            } else if ("boobs".equals(rawName)) {
                cache.boobs = bone;
            } else if ("boobsSlime".equals(rawName)) {
                cache.boobsSlime = bone;
            } else if ("bia".equals(name)) {
                cache.bia = bone;
            }
            if (LUNA_OUTFIT_BONES.contains(name)) {
                cache.lunaOutfit.add(bone);
            }
            if (isDetachedChestBone(bone, name)) {
                cache.detachedChestOutfit.add(bone);
            }
            if (isChestOutfitOffsetBone(bone, name)) {
                cache.chestOutfitOffset.add(bone);
            }
        }
        return cache;
    }

    static boolean isHiddenGenitalBone(String lowerName) {
        return lowerName.startsWith("futa")
                || lowerName.startsWith("penis")
                || lowerName.startsWith("cock")
                || lowerName.startsWith("horsecock")
                || lowerName.startsWith("horseball")
                || lowerName.equals("nut")
                || lowerName.startsWith("nut2")
                || lowerName.startsWith("nut3")
                || lowerName.startsWith("nut4")
                || lowerName.startsWith("nutiporemen")
                || lowerName.startsWith("rnutside")
                || lowerName.startsWith("lnutside")
                || lowerName.startsWith("balll")
                || lowerName.startsWith("ballr")
                || lowerName.startsWith("dick")
                || lowerName.startsWith("newballpoke")
                || lowerName.startsWith("piercingball");
    }

    private static boolean isDetachedChestBone(GeoBone bone, String name) {
        if (name.startsWith("armor") || name.contains("preview") || name.contains("previw") || name.contains("steve") || name.contains("alex")) {
            return false;
        }
        if (!(name.equals("bra") || name.equals("bra2") || name.equals("bra3")
                || name.equals("bral") || name.equals("brar")
                || name.equals("bralside") || name.equals("brarside")
                || name.equals("branatal") || name.equals("whitebra") || name.equals("jenny_bluebra")
                || name.equals("boobs2") || name.equals("boobs3") || name.equals("boobs4"))) {
            return false;
        }
        for (GeoBone cur = bone.getParent(); cur != null; cur = cur.getParent()) {
            String pName = cur.getName();
            if ("boobs".equalsIgnoreCase(pName) || "boobsSlime".equalsIgnoreCase(pName)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isChestOutfitOffsetBone(GeoBone bone, String name) {
        if (name.startsWith("armor") || name.contains("preview") || name.contains("previw") || name.contains("steve") || name.contains("alex")) {
            return false;
        }
        boolean matches = CHEST_OUTFIT_BONES.contains(name);
        if (!matches && "top".equals(name)) {
            GeoBone parent = bone.getParent();
            String pName = parent != null ? parent.getName().toLowerCase(Locale.ROOT) : "";
            matches = "torso".equals(pName) || "upperbody".equals(pName) || "boobs".equals(pName);
        }
        if (!matches) {
            return false;
        }
        for (GeoBone cur = bone.getParent(); cur != null; cur = cur.getParent()) {
            String pLower = cur.getName().toLowerCase(Locale.ROOT);
            if (pLower.startsWith("armor") || CHEST_OUTFIT_BONES.contains(pLower)) {
                return false;
            }
        }
        return true;
    }

    private static void copyBoneDelta(GeoBone from, GeoBone to) {
        if (from == null || to == null) {
            return;
        }
        BoneSnapshot fInit = from.getInitialSnapshot();
        BoneSnapshot tInit = to.getInitialSnapshot();
        if (fInit == null || tInit == null) {
            copyBoneTransform(from, to);
            return;
        }
        to.setRotX(tInit.getRotX() + (from.getRotX() - fInit.getRotX()));
        to.setRotY(tInit.getRotY() + (from.getRotY() - fInit.getRotY()));
        to.setRotZ(tInit.getRotZ() + (from.getRotZ() - fInit.getRotZ()));
        to.setPosX(tInit.getOffsetX() + (from.getPosX() - fInit.getOffsetX()));
        to.setPosY(tInit.getOffsetY() + (from.getPosY() - fInit.getOffsetY()));
        to.setPosZ(tInit.getOffsetZ() + (from.getPosZ() - fInit.getOffsetZ()));
        to.setScaleX(from.getScaleX());
        to.setScaleY(from.getScaleY());
        to.setScaleZ(from.getScaleZ());
    }

    private static void copyBoneTransform(GeoBone from, GeoBone to) {
        if (from == null || to == null) {
            return;
        }
        to.setRotX(from.getRotX());
        to.setRotY(from.getRotY());
        to.setRotZ(from.getRotZ());
        to.setPosX(from.getPosX());
        to.setPosY(from.getPosY());
        to.setPosZ(from.getPosZ());
        to.setScaleX(from.getScaleX());
        to.setScaleY(from.getScaleY());
        to.setScaleZ(from.getScaleZ());
    }

    private static void resetCollapsedScale(GeoBone bone) {
        if (bone == null) {
            return;
        }
        bone.setHidden(false);
        bone.setChildrenHidden(false);
        if (bone.getScaleX() <= 0.001F || bone.getScaleY() <= 0.001F || bone.getScaleZ() <= 0.001F) {
            bone.setScaleX(1.0F);
            bone.setScaleY(1.0F);
            bone.setScaleZ(1.0F);
        }
    }

    private static void resetBoneScaleAndVisibility(GeoBone bone) {
        if (bone == null) {
            return;
        }
        bone.setHidden(false);
        bone.setChildrenHidden(false);
        BoneSnapshot init = bone.getInitialSnapshot();
        if (init != null) {
            bone.setScaleX(init.getScaleX());
            bone.setScaleY(init.getScaleY());
            bone.setScaleZ(init.getScaleZ());
        } else {
            bone.setScaleX(1.0F);
            bone.setScaleY(1.0F);
            bone.setScaleZ(1.0F);
        }
    }

    private static void setArmorGroupVisible(List<GeoBone> bones, boolean visible) {
        if (bones.isEmpty()) {
            return;
        }
        boolean hidden = !visible;
        for (GeoBone bone : bones) {
            bone.setHidden(hidden);
            bone.setChildrenHidden(hidden);
        }
    }
}

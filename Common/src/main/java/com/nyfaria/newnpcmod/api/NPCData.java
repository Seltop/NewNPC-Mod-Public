package com.nyfaria.newnpcmod.api;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public class NPCData {
    @Nullable
    private URL skinUrl = null;
    @Nullable
    private ByteBuffer cachedSkinData = null;
    private boolean invalidSKinUrl = true;
    private SkinType urlSkinType = SkinType.DEFAULT;
    private String name = "";
    private int nameColor = 0xFFFFFF;
    private ResourceLocation fileSkin = new ResourceLocation("textures/entity/steve.png");
    private ResourceLocation fileCape = new ResourceLocation("textures/entity/steve.png");
    @Nullable
    private boolean hasCape = false;
    @Nullable
    private URL capeUrl = null;
    @Nullable
    private ByteBuffer cachedCapeData = null;
    private boolean invalidCapeUrl = true;
    private boolean showName = false;
    private EntityType<? extends LivingEntity> entityType = EntityType.PLAYER;
    private boolean hurtTime = false;
    private Object2ObjectMap<String, BodyPartTransforms> bodyPartTransforms = new Object2ObjectOpenHashMap<>();
    private double yRot = 0;
    private double xRot = 0;
    private double zRot = 0;
    private double xTrans = 0;
    private double yTrans = 0;
    private double zTrans = 0;
    private double elytraProgress = 0;
    private boolean activated = true;
    private int scale = 5;
    private boolean hasLivingAnimations = false;
    private HumanoidArm hand = HumanoidArm.RIGHT;
    public boolean isSaddled = false;
    public ResourceKey<Level> entityLevel; // The dimension in which the related entity resides.
    public int entityId = -1; // The ID of the related entity.
    public boolean canPickupItems = true;
    public EnumMap<HumanoidArm, RenderTransforms> itemTransforms = new EnumMap<>(HumanoidArm.class);

    private final NonNullList<ItemStack> armorItems = NonNullList.withSize(5, ItemStack.EMPTY);

    private final NonNullList<ItemStack> handItems = NonNullList.withSize(2, ItemStack.EMPTY);

    public Optional<Entity> getRelatedEntity(Level level) {
        if (this.entityId == -1) return Optional.empty();

        return Optional.ofNullable(level.getEntity(this.entityId));
    }

    public record RenderTransforms(Vec3 translation, Vec3 rotation) {
        public RenderTransforms() {
            this(new Vec3(0, 0, 0), new Vec3(0, 0, 0));
        }


        public CompoundTag toNbt() {
            CompoundTag tag = new CompoundTag();

            tag.putDouble("TranslationX", translation.x);
            tag.putDouble("TranslationY", translation.y);
            tag.putDouble("TranslationZ", translation.z);

            tag.putDouble("RotationX", rotation.x);
            tag.putDouble("RotationY", rotation.y);
            tag.putDouble("RotationZ", rotation.z);

            return tag;
        }

        public static RenderTransforms fromNbt(CompoundTag tag) {
            Vec3 translation = new Vec3(tag.getDouble("TranslationX"), tag.getDouble("TranslationY"), tag.getDouble("TranslationZ"));
            Vec3 rotation = new Vec3(tag.getDouble("RotationX"), tag.getDouble("RotationY"), tag.getDouble("RotationZ"));

            return new RenderTransforms(translation, rotation);
        }

        public static RenderTransforms empty() {
            return new RenderTransforms(new Vec3(0, 0, 0), new Vec3(0, 0, 0));
        }
    }

    public NPCData() {
    }

    public int getScale() {
        return scale;
    }

    public void setScale(int scale) {
        this.scale = scale;
    }

    public boolean isHasLivingAnimations() {
        return hasLivingAnimations;
    }

    public void setHasLivingAnimations(boolean hasLivingAnimations) {
        this.hasLivingAnimations = hasLivingAnimations;
    }

    public double getElytraProgress() {
        return elytraProgress;
    }

    public void setElytraProgress(double elytraProgress) {
        this.elytraProgress = elytraProgress;
    }

    private boolean isSneaking = false;

    public boolean hasCape() {
        return hasCape;
    }

    public void setHasCape(boolean hasCape) {
        this.hasCape = hasCape;
    }

    public boolean getHurtTime() {
        return hurtTime;
    }

    public void setHurtTime(boolean hurtTime) {
        this.hurtTime = hurtTime;
    }

    public URL getSkinUrl() {
        return skinUrl;
    }

    public void setSkinUrl(URL skinUrl) {
        this.skinUrl = skinUrl;
    }

    public ByteBuffer getCachedSkinData() {
        return cachedSkinData;
    }

    public void setCachedSkinData(ByteBuffer cachedSkinData) {
        this.cachedSkinData = cachedSkinData;
        setFileSkin(CustomSkinManager.getSkinLocation(cachedSkinData));
    }

    public boolean isInvalidSKinUrl() {
        return invalidSKinUrl;
    }

    public void setInvalidSKinUrl(boolean invalidSKinUrl) {
        this.invalidSKinUrl = invalidSKinUrl;
    }

    public SkinType getUrlSkinType() {
        return urlSkinType;
    }

    public void setUrlSkinType(SkinType urlSkinType) {
        this.urlSkinType = urlSkinType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ResourceLocation getFileSkin() {
        if (fileSkin.getPath().contains("steve") && getSkinUrl() != null) {
            try {
                ByteBuffer buffer = SkinDownloader.getTextureBufferFromURL(getSkinUrl().toString());
                CustomSkinManager.getOrCreateSkinTexture(getName(), buffer);
                setCachedSkinData(buffer);
            } catch (IOException e) {
            }
        }
        return fileSkin;
    }

    public void setFileSkin(ResourceLocation fileSkin) {
        this.fileSkin = fileSkin;
    }

    public ResourceLocation getFileCape() {
        return fileCape;
    }

    public void setFileCape(ResourceLocation fileCape) {
        this.fileCape = fileCape;
    }

    public URL getCapeUrl() {
        return capeUrl;
    }

    public void setCapeUrl(URL capeUrl) {
        this.capeUrl = capeUrl;
    }

    public ByteBuffer getCachedCapeData() {
        return cachedCapeData;
    }

    public void setCachedCapeData(ByteBuffer cachedCapeData) {
        this.cachedCapeData = cachedCapeData;
        setFileCape(CustomSkinManager.getCapeLocation(cachedCapeData));
    }

    public boolean isInvalidCapeUrl() {
        return invalidCapeUrl;
    }

    public void setInvalidCapeUrl(boolean invalidCapeUrl) {
        this.invalidCapeUrl = invalidCapeUrl;
    }

    public boolean isShowName() {
        return showName;
    }

    public void setShowName(boolean showName) {
        this.showName = showName;
    }

    public EntityType<? extends LivingEntity> getEntityType() {
        return entityType;
    }

    public void setEntityType(EntityType<? extends LivingEntity> entityType) {
        this.entityType = entityType;
    }

    public int getNameColor() {
        return nameColor;
    }

    public void setNameColor(int nameColor) {
        this.nameColor = nameColor;
    }

    public Map<String, BodyPartTransforms> getBodyPartTransforms() {
        bodyPartTransforms.computeIfAbsent("left_arm", (ignored) -> new BodyPartTransforms("left_arm", 0, 0, 0, 0, 0, 0));
        bodyPartTransforms.computeIfAbsent("right_arm", (ignored) -> new BodyPartTransforms("right_arm", 0, 0, 0, 0, 0, 0));

        return bodyPartTransforms;
    }

    public void setBodyPartTransforms(Object2ObjectMap<String, BodyPartTransforms> bodyPartTransforms) {
        this.bodyPartTransforms = bodyPartTransforms;
    }

    public double getyRot() {
        return yRot;
    }

    public void setyRot(double yRot) {
        this.yRot = yRot;
    }

    public double getxRot() {
        return xRot;
    }

    public void setxRot(double xRot) {
        this.xRot = xRot;
    }

    public double getzRot() {
        return zRot;
    }

    public void setzRot(double zRot) {
        this.zRot = zRot;
    }

    public double getxTrans() {
        return xTrans;
    }

    public void setxTrans(double xTrans) {
        this.xTrans = xTrans;
    }

    public double getyTrans() {
        return yTrans;
    }

    public void setyTrans(double yTrans) {
        this.yTrans = yTrans;
    }

    public double getzTrans() {
        return zTrans;
    }

    public void setzTrans(double zTrans) {
        this.zTrans = zTrans;
    }

    public boolean isSneaking() {
        return isSneaking;
    }

    public void setSneaking(boolean sneaking) {
        isSneaking = sneaking;
    }

    public NonNullList<ItemStack> getArmorItems() {
        return armorItems;
    }

    public NonNullList<ItemStack> getHandItems() {
        return handItems;
    }

    public boolean isActivated() {
        return activated;
    }

    public void setActivated(boolean activated) {
        this.activated = activated;
    }

    public void setUsingLeftHand(boolean usingLeftHand) {
        this.hand = usingLeftHand ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
    }

    public boolean isUsingLeftHand() {
        return hand == HumanoidArm.LEFT;
    }

    public void setUsingRightHand(boolean usingRightHand) {
        this.hand = usingRightHand ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
    }

    public boolean isUsingRightHand() {
        return hand == HumanoidArm.RIGHT;
    }

    public boolean isUsingHand(HumanoidArm hand) {
        return this.hand == hand;
    }

    public CompoundTag serialize() {
        CompoundTag tag = new CompoundTag();
        if (skinUrl != null) {
            tag.putString("skinUrl", skinUrl.toString());
        }
        if (cachedSkinData != null) {
            tag.putByteArray("cachedSkinData", cachedSkinData.array());
        }
        tag.putBoolean("invalidSKinUrl", invalidSKinUrl);
        tag.putString("urlSkinType", urlSkinType.name());
        tag.putString("name", name);
        tag.putString("fileSkin", fileSkin.toString());
        tag.putString("fileCape", fileCape.toString());
        tag.putBoolean("hasCape", hasCape);
        tag.putBoolean("isSneaking", isSneaking);

        if (capeUrl != null) {
            tag.putString("capeUrl", capeUrl.toString());
        }
        if (cachedCapeData != null) {
            tag.putByteArray("cachedCapeData", cachedCapeData.array());
        }
        tag.putBoolean("invalidCapeUrl", invalidCapeUrl);
        tag.putBoolean("showName", showName);
        tag.putString("entityType", BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString());
        tag.putInt("nameColor", nameColor);

        CompoundTag bodyPartTransformsTag = new CompoundTag();
        for (String bodyPart : bodyPartTransforms.keySet()) {
            bodyPartTransformsTag.put(bodyPart, bodyPartTransforms.get(bodyPart).serialize());
        }
        tag.put("bodyPartTransforms", bodyPartTransformsTag);
        tag.putDouble("yRot", yRot);
        tag.putDouble("xRot", xRot);
        tag.putDouble("zRot", zRot);
        tag.putDouble("xTrans", xTrans);
        tag.putDouble("yTrans", yTrans);
        tag.putDouble("zTrans", zTrans);
        CompoundTag itemsTag = new CompoundTag();
        for (int i = 0; i < 2; i++) {
            itemsTag.put("handItems" + i, handItems.get(i).save(new CompoundTag()));
        }
        for (int i = 0; i < 5; i++) {
            itemsTag.put("armorItems" + i, armorItems.get(i).save(new CompoundTag()));
        }
        tag.put("items", itemsTag);
        tag.putDouble("elytraProgress", elytraProgress);
        tag.putBoolean("activated", activated);
        tag.putInt("scale", scale);
        tag.putBoolean("hasLivingAnimations", hasLivingAnimations);
        tag.putBoolean("hurtTime", hurtTime);
        tag.putInt("hand", hand == HumanoidArm.LEFT ? 0 : 1);
        tag.putBoolean("isSaddled", isSaddled);
        tag.putBoolean("canPickupItems", canPickupItems);
        tag.put("LeftItemTransforms", itemTransforms.computeIfAbsent(HumanoidArm.LEFT, (ignored) -> new RenderTransforms()).toNbt());
        tag.put("RightItemTransforms", itemTransforms.computeIfAbsent(HumanoidArm.RIGHT, (ignored) -> new RenderTransforms()).toNbt());

        if (entityLevel != null) {
            tag.putString("entityLevel", entityLevel.location().toString());
        }

        tag.putInt("entityId", entityId);

        return tag;
    }

    public NPCData deserialize(CompoundTag compoundTag) {
        if (compoundTag.contains("skinUrl")) {
            try {
                skinUrl = new URL(compoundTag.getString("skinUrl"));
            } catch (MalformedURLException e) {
                skinUrl = null;
            }
        }
        if (compoundTag.contains("cachedSkinData")) {
            cachedSkinData = ByteBuffer.wrap(compoundTag.getByteArray("cachedSkinData"));
        }
        invalidSKinUrl = compoundTag.getBoolean("invalidSKinUrl");
        urlSkinType = SkinType.valueOf(compoundTag.getString("urlSkinType"));
        name = compoundTag.getString("name");
        fileSkin = new ResourceLocation(compoundTag.getString("fileSkin"));
        fileCape = new ResourceLocation(compoundTag.getString("fileCape"));

        hasCape = compoundTag.getBoolean("hasCape");
        isSneaking = compoundTag.getBoolean("isSneaking");
        if (compoundTag.contains("capeUrl")) {
            capeUrl = null;
        }
        if (compoundTag.contains("cachedCapeData")) {
            cachedCapeData = ByteBuffer.wrap(compoundTag.getByteArray("cachedCapeData"));
        }
        invalidCapeUrl = compoundTag.getBoolean("invalidCapeUrl");
        showName = compoundTag.getBoolean("showName");
        entityType = (EntityType<? extends LivingEntity>) BuiltInRegistries.ENTITY_TYPE.get(new ResourceLocation(compoundTag.getString("entityType")));
        nameColor = compoundTag.getInt("nameColor");

        CompoundTag bodyPartTransformsTag = compoundTag.getCompound("bodyPartTransforms");
        for (String key : bodyPartTransformsTag.getAllKeys()) {
            bodyPartTransforms.put(key, BodyPartTransforms.deserialize(bodyPartTransformsTag.getCompound(key)));
        }
        yRot = compoundTag.getDouble("yRot");
        xRot = compoundTag.getDouble("xRot");
        zRot = compoundTag.getDouble("zRot");
        xTrans = compoundTag.getDouble("xTrans");
        yTrans = compoundTag.getDouble("yTrans");
        zTrans = compoundTag.getDouble("zTrans");
        CompoundTag itemsTag = compoundTag.getCompound("items");
        for (int i = 0; i < 2; i++) {
            handItems.set(i, ItemStack.of(itemsTag.getCompound("handItems" + i)));
        }
        for (int i = 0; i < 5; i++) {
            armorItems.set(i, ItemStack.of(itemsTag.getCompound("armorItems" + i)));
        }
        elytraProgress = compoundTag.getDouble("elytraProgress");
        activated = compoundTag.getBoolean("activated");
        if (compoundTag.contains("scale"))
            scale = compoundTag.getInt("scale");
        else {
            scale = 5;
        }
        hasLivingAnimations = compoundTag.getBoolean("hasLivingAnimations");
        hurtTime = compoundTag.getBoolean("hurtTime");
        hand = compoundTag.getInt("hand") == 0 ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
        isSaddled = compoundTag.getBoolean("isSaddled");
        canPickupItems = compoundTag.getBoolean("canPickupItems");
        itemTransforms.put(HumanoidArm.LEFT, RenderTransforms.fromNbt(compoundTag.getCompound("LeftItemTransforms")));
        itemTransforms.put(HumanoidArm.RIGHT, RenderTransforms.fromNbt(compoundTag.getCompound("RightItemTransforms")));

        if (compoundTag.contains("entityLevel")) {
            entityLevel = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(compoundTag.getString("entityLevel")));
        }

        entityId = compoundTag.contains("entityId") ? compoundTag.getInt("entityId") : -1;

        return this;
    }

    public NPCData copy() {
        NPCData npcData = new NPCData();
        npcData.skinUrl = skinUrl;
        npcData.cachedSkinData = cachedSkinData;
        npcData.invalidSKinUrl = invalidSKinUrl;
        npcData.urlSkinType = urlSkinType;
        npcData.name = name;
        npcData.fileSkin = fileSkin;
        npcData.fileCape = fileCape;
        npcData.hasCape = hasCape;
        npcData.isSneaking = isSneaking;
        npcData.capeUrl = capeUrl;
        npcData.cachedCapeData = cachedCapeData;
        npcData.invalidCapeUrl = invalidCapeUrl;
        npcData.showName = showName;
        npcData.entityType = entityType;
        npcData.nameColor = nameColor;
        this.bodyPartTransforms.forEach((key, value) -> {
            npcData.bodyPartTransforms.put(key, value.copy());
        });
        npcData.yRot = yRot;
        npcData.xRot = xRot;
        npcData.zRot = zRot;
        npcData.xTrans = xTrans;
        npcData.yTrans = yTrans;
        npcData.zTrans = zTrans;
        for (int i = 0; i < 2; i++) {
            npcData.handItems.set(i, handItems.get(i));
        }
        for (int i = 0; i < 5; i++) {
            npcData.armorItems.set(i, armorItems.get(i));
        }
        npcData.elytraProgress = elytraProgress;
        npcData.activated = activated;
        npcData.scale = scale;
        npcData.hasLivingAnimations = hasLivingAnimations;
        npcData.hurtTime = hurtTime;
        npcData.hand = hand;
        npcData.isSaddled = isSaddled;
        npcData.canPickupItems = canPickupItems;
        npcData.itemTransforms = itemTransforms;
        npcData.entityLevel = entityLevel;
        npcData.entityId = entityId;

        return npcData;

    }

    public static NPCData convertLegacy(CompoundTag compoundTag, MinecraftServer server) throws IOException {
        NPCData npcData = new NPCData();
        npcData.setxRot(compoundTag.getDouble("xRot"));
        if(compoundTag.contains("size")) {
            npcData.setScale(compoundTag.getInt("size"));
        } else {
            npcData.setScale(5);
        }
        if (compoundTag.contains("PuppetHead")) {
            CompoundTag headConfig = compoundTag.getCompound("NpcModelData").getCompound("HeadConfig");
            CompoundTag puppetHead = compoundTag.getCompound("PuppetHead");
            BodyPartTransforms headTransform = new BodyPartTransforms("head", headConfig.getFloat("TransX"), headConfig.getFloat("TransY"), headConfig.getFloat("TransZ"), (180 * puppetHead.getDouble("RotationX")), (180 * puppetHead.getDouble("RotationY")), (180 * puppetHead.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("head", headTransform);
        }
        if (compoundTag.contains("PuppetBody")) {
            CompoundTag bodyConfig = compoundTag.getCompound("NpcModelData").getCompound("BodyConfig");
            CompoundTag puppetBody = compoundTag.getCompound("PuppetBody");
            BodyPartTransforms bodyTransform = new BodyPartTransforms("body", (180 * bodyConfig.getFloat("TransX")), (180 * bodyConfig.getFloat("TransY")), (180 * bodyConfig.getFloat("TransZ")), (180 * puppetBody.getDouble("RotationX")), (180 * puppetBody.getDouble("RotationY")), (180 * puppetBody.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("body", bodyTransform);
        }
        if (compoundTag.contains("PuppetLArm")) {
            CompoundTag armConfig = compoundTag.getCompound("NpcModelData").getCompound("ArmsConfig");
            CompoundTag puppetArm = compoundTag.getCompound("PuppetLArm");
            BodyPartTransforms armTransform = new BodyPartTransforms("left_arm", armConfig.getFloat("TransX"), armConfig.getFloat("TransY"), armConfig.getFloat("TransZ"), (180 * puppetArm.getDouble("RotationX")), (180 * puppetArm.getDouble("RotationY")), (180 * puppetArm.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("left_arm", armTransform);
        }
        if (compoundTag.contains("PuppetRArm")) {
            CompoundTag armConfig = compoundTag.getCompound("NpcModelData").getCompound("ArmsConfig");
            CompoundTag puppetArm = compoundTag.getCompound("PuppetRArm");
            BodyPartTransforms armTransform = new BodyPartTransforms("right_arm", armConfig.getFloat("TransX"), armConfig.getFloat("TransY"), armConfig.getFloat("TransZ"), (180 * puppetArm.getDouble("RotationX")), (180 * puppetArm.getDouble("RotationY")), (180 * puppetArm.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("right_arm", armTransform);
        }
        if (compoundTag.contains("PuppetLLeg")) {
            CompoundTag legConfig = compoundTag.getCompound("NpcModelData").getCompound("LegsConfig");
            CompoundTag puppetLeg = compoundTag.getCompound("PuppetLLeg");
            BodyPartTransforms legTransform = new BodyPartTransforms("left_leg", legConfig.getFloat("TransX"), legConfig.getFloat("TransY"), legConfig.getFloat("TransZ"), (180 * puppetLeg.getDouble("RotationX")), (180 * puppetLeg.getDouble("RotationY")), (180 * puppetLeg.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("left_leg", legTransform);
        }
        if (compoundTag.contains("PuppetRLeg")) {
            CompoundTag legConfig = compoundTag.getCompound("NpcModelData").getCompound("LegsConfig");
            CompoundTag puppetLeg = compoundTag.getCompound("PuppetRLeg");
            BodyPartTransforms legTransform = new BodyPartTransforms("right_leg", legConfig.getFloat("TransX"), legConfig.getFloat("TransY"), legConfig.getFloat("TransZ"), (180 * puppetLeg.getDouble("RotationX")), (180 * puppetLeg.getDouble("RotationY")), (180 * puppetLeg.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("right_leg", legTransform);
        }

        if (compoundTag.getShort("HurtTime") > 0) {
            npcData.setHurtTime(true);
        }
        if (compoundTag.contains("Sneaking")) {
            npcData.setSneaking(compoundTag.getBoolean("Sneaking"));
        }
        if (compoundTag.contains("ShowName")) {
            npcData.setShowName(compoundTag.getInt("ShowName") == 1);
        }
        if (compoundTag.contains("SkinUsername")) {
            GameProfile gameProfile = NbtUtils.readGameProfile(compoundTag.getCompound("SkinUsername"));
            MinecraftSessionService sessionService = server.getSessionService();
            Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> textures = sessionService.getTextures(gameProfile, true);
            if (textures.isEmpty()) {
                return npcData;
            }
            MinecraftProfileTexture skinProfileTexture = textures.get(MinecraftProfileTexture.Type.SKIN);
            if (skinProfileTexture == null) {
                return npcData;
            }
            npcData.setSkinUrl(new URL(skinProfileTexture.getUrl()));
            npcData.setInvalidSKinUrl(false);
            npcData.setUrlSkinType(SkinType.DEFAULT);
            npcData.setName(compoundTag.getString("Name"));
            npcData.setCachedSkinData(SkinDownloader.getTextureBufferFromURL(skinProfileTexture.getUrl()));
        }
        if (compoundTag.contains("Weapons")) {
            ListTag weapons = compoundTag.getList("Weapons", 10);
            for (int i = 0; i < weapons.size(); i++) {
                CompoundTag weapon = weapons.getCompound(i);
                Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(weapon.getString("id")));
                if (item == null) {
                    continue;
                }
                ItemStack itemStack = new ItemStack(item);
                itemStack.setCount(weapon.getInt("Count"));
                npcData.getHandItems().set(i, itemStack);
            }
        }
        return npcData;

    }

}

package com.nyfaria.newnpcmod.api;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.UUID;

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

    private final NonNullList<ItemStack> armorItems = NonNullList.withSize(5, ItemStack.EMPTY);

    private final NonNullList<ItemStack> handItems = NonNullList.withSize(2, ItemStack.EMPTY);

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
        for (int i = 0; i < 4; i++) {
            itemsTag.put("armorItems" + i, armorItems.get(i).save(new CompoundTag()));
        }
        tag.put("items", itemsTag);
        tag.putDouble("elytraProgress", elytraProgress);
        tag.putBoolean("activated", activated);
        tag.putInt("scale", scale);
        tag.putBoolean("hasLivingAnimations", hasLivingAnimations);
        tag.putBoolean("hurtTime", hurtTime);
        return tag;
    }

    public void deserialize(CompoundTag compoundTag) {
        if (compoundTag.contains("skinUrl")) {
            skinUrl = null;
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
        for (int i = 0; i < 4; i++) {
            armorItems.set(i, ItemStack.of(itemsTag.getCompound("armorItems" + i)));
        }
        elytraProgress = compoundTag.getDouble("elytraProgress");
        activated = compoundTag.getBoolean("activated");
        scale = compoundTag.getInt("scale");
        hasLivingAnimations = compoundTag.getBoolean("hasLivingAnimations");
        hurtTime = compoundTag.getBoolean("hurtTime");
    }

    public static NPCData convertLegacy(CompoundTag compoundTag, MinecraftServer server) throws IOException {
        NPCData npcData = new NPCData();
        npcData.setxRot(compoundTag.getDouble("xRot"));
        npcData.setScale(compoundTag.getInt("size"));
        if (compoundTag.contains("Puppethead")) {
            CompoundTag headConfig = compoundTag.getCompound("NpcModelData").getCompound("HeadConfig");
            CompoundTag puppetHead = compoundTag.getCompound("PuppetHead");
            BodyPartTransforms headTransform = new BodyPartTransforms("head", headConfig.getFloat("TransX"), headConfig.getFloat("TransY"), headConfig.getFloat("TransZ"), Math.toDegrees(puppetHead.getDouble("RotationX")), Math.toDegrees(puppetHead.getDouble("RotationY")), Math.toDegrees(puppetHead.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("head", headTransform);
        }
        if (compoundTag.contains("PuppetBody")) {
            CompoundTag bodyConfig = compoundTag.getCompound("NpcModelData").getCompound("BodyConfig");
            CompoundTag puppetBody = compoundTag.getCompound("PuppetBody");
            BodyPartTransforms bodyTransform = new BodyPartTransforms("body", Math.toDegrees(bodyConfig.getFloat("TransX")), Math.toDegrees(bodyConfig.getFloat("TransY")), Math.toDegrees(bodyConfig.getFloat("TransZ")), Math.toDegrees(puppetBody.getDouble("RotationX")), Math.toDegrees(puppetBody.getDouble("RotationY")), Math.toDegrees(puppetBody.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("body", bodyTransform);
        }
        if (compoundTag.contains("PuppetLArm")) {
            CompoundTag armConfig = compoundTag.getCompound("NpcModelData").getCompound("ArmsConfig");
            CompoundTag puppetArm = compoundTag.getCompound("PuppetLArm");
            BodyPartTransforms armTransform = new BodyPartTransforms("left_arm", armConfig.getFloat("TransX"), armConfig.getFloat("TransY"), armConfig.getFloat("TransZ"), Math.toDegrees(puppetArm.getDouble("RotationX")), Math.toDegrees(puppetArm.getDouble("RotationY")), Math.toDegrees(puppetArm.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("left_arm", armTransform);
        }
        if (compoundTag.contains("PuppetRArm")) {
            CompoundTag armConfig = compoundTag.getCompound("NpcModelData").getCompound("ArmsConfig");
            CompoundTag puppetArm = compoundTag.getCompound("PuppetRArm");
            BodyPartTransforms armTransform = new BodyPartTransforms("right_arm", armConfig.getFloat("TransX"), armConfig.getFloat("TransY"), armConfig.getFloat("TransZ"), Math.toDegrees(puppetArm.getDouble("RotationX")), Math.toDegrees(puppetArm.getDouble("RotationY")), Math.toDegrees(puppetArm.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("right_arm", armTransform);
        }
        if (compoundTag.contains("PuppetLLeg")) {
            CompoundTag legConfig = compoundTag.getCompound("NpcModelData").getCompound("LegsConfig");
            CompoundTag puppetLeg = compoundTag.getCompound("PuppetLLeg");
            BodyPartTransforms legTransform = new BodyPartTransforms("left_leg", legConfig.getFloat("TransX"), legConfig.getFloat("TransY"), legConfig.getFloat("TransZ"), Math.toDegrees(puppetLeg.getDouble("RotationX")), Math.toDegrees(puppetLeg.getDouble("RotationY")), Math.toDegrees(puppetLeg.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("left_leg", legTransform);
        }
        if (compoundTag.contains("PuppetRLeg")) {
            CompoundTag legConfig = compoundTag.getCompound("NpcModelData").getCompound("LegsConfig");
            CompoundTag puppetLeg = compoundTag.getCompound("PuppetRLeg");
            BodyPartTransforms legTransform = new BodyPartTransforms("right_leg", legConfig.getFloat("TransX"), legConfig.getFloat("TransY"), legConfig.getFloat("TransZ"), Math.toDegrees(puppetLeg.getDouble("RotationX")), Math.toDegrees(puppetLeg.getDouble("RotationY")), Math.toDegrees(puppetLeg.getFloat("RotationZ")));
            npcData.getBodyPartTransforms().put("right_leg", legTransform);
        }

        if (compoundTag.getShort("HurtTime") > 0) {
            npcData.setHurtTime(true);
        }
        if(compoundTag.contains("Sneaking")) {
            npcData.setSneaking(compoundTag.getBoolean("Sneaking"));
        }
        if(compoundTag.contains("ShowName")) {
            npcData.setShowName(compoundTag.getInt("ShowName") == 1);
        }
        if(compoundTag.contains("SkinUsername")) {
            GameProfile gameProfile = NbtUtils.readGameProfile(compoundTag.getCompound("SkinUsername"));
            MinecraftSessionService sessionService = server.getSessionService();
            Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> textures = sessionService.getTextures(gameProfile, true);
            if(textures.isEmpty()) {
                return npcData;
            }
            MinecraftProfileTexture skinProfileTexture = textures.get(MinecraftProfileTexture.Type.SKIN);
            if(skinProfileTexture == null) {
                return npcData;
            }
            npcData.setSkinUrl(new URL(skinProfileTexture.getUrl()));
            npcData.setInvalidSKinUrl(false);
            npcData.setUrlSkinType(SkinType.DEFAULT);
            npcData.setName(compoundTag.getString("Name"));
            npcData.setCachedSkinData(SkinDownloader.getTextureBufferFromURL(skinProfileTexture.getUrl()));
        }
        return npcData;

    }
}

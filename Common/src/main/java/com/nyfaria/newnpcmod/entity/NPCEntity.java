package com.nyfaria.newnpcmod.entity;

import com.google.common.collect.ImmutableMap;
import com.nyfaria.newnpcmod.api.BodyPartTransforms;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import com.nyfaria.newnpcmod.init.DataSerializerInit;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.io.IOUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class NPCEntity extends PathfinderMob {
    public static final EntityDimensions STANDING_DIMENSIONS = EntityDimensions.scalable(0.6F, 1.8F);
    private static final Map<Pose, EntityDimensions> POSES = ImmutableMap.<Pose, EntityDimensions>builder().put(Pose.STANDING, STANDING_DIMENSIONS).put(Pose.SLEEPING, SLEEPING_DIMENSIONS).put(Pose.FALL_FLYING, EntityDimensions.scalable(0.6F, 0.6F)).put(Pose.SWIMMING, EntityDimensions.scalable(0.6F, 0.6F)).put(Pose.SPIN_ATTACK, EntityDimensions.scalable(0.6F, 0.6F)).put(Pose.CROUCHING, EntityDimensions.scalable(0.6F, 1.5F)).put(Pose.DYING, EntityDimensions.fixed(0.2F, 0.2F)).build();
    public double xCloakO = 0;
    public double yCloakO = 0;
    public double zCloakO = 0;
    public double xCloak = 0;
    public double yCloak = 0;
    public double zCloak = 0;
    public float oBob = 0;
    public float bob = 0;
    public int npcId = 0;
    public static EntityDataAccessor<NPCData> NPC_DATA = SynchedEntityData.defineId(NPCEntity.class, DataSerializerInit.NPC_DATA);
    public static EntityDataAccessor<Integer> NPC_ID = SynchedEntityData.defineId(NPCEntity.class, EntityDataSerializers.INT);
    public static EntityDataAccessor<Optional<UUID>> ROTATOR_TARGET = SynchedEntityData.defineId(NPCEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    public static EntityDataAccessor<Boolean> ROTATOR_TARGET_HEAD_ONLY = SynchedEntityData.defineId(NPCEntity.class, EntityDataSerializers.BOOLEAN);
    public LivingEntity currentEntity = null;

    public NPCEntity(EntityType<NPCEntity> $$0, Level $$1) {
        super($$0, $$1);
    }

    public void setNpcId(int npcId) {
        this.entityData.set(NPC_ID, npcId);
    }

    public int getNpcId() {
        return this.entityData.get(NPC_ID);
    }

    public NPCData getNpcData() {
        return this.entityData.get(NPC_DATA);
    }

    public void setNpcData(NPCData npcData) {
        this.entityData.set(NPC_DATA, npcData);
    }

    public void setRotatorTargetHeadOnly(boolean rotatorTargetHeadOnly) {
        this.entityData.set(ROTATOR_TARGET_HEAD_ONLY, rotatorTargetHeadOnly);
    }
    public boolean isRotatorTargetHeadOnly() {
        return this.entityData.get(ROTATOR_TARGET_HEAD_ONLY);
    }
    public UUID getRotatorTarget() {
        return this.entityData.get(ROTATOR_TARGET).orElse(null);
    }
    public void setRotatorTarget(UUID rotatorTarget) {
        this.entityData.set(ROTATOR_TARGET, Optional.ofNullable(rotatorTarget));
    }

    @Override
    public boolean canPickUpLoot() {
        return getNpcData().canPickupItems;
    }

    @Override
    public void onItemPickup(ItemEntity pItemEntity) {
        super.onItemPickup(pItemEntity);

        // sync back to the npc data
        for (int i = 0; i < getNpcData().getArmorItems().size(); i++) {
            if (getItemBySlot(EquipmentSlot.values()[i]).isEmpty()) {
                getNpcData().getArmorItems().set(i, pItemEntity.getItem());
                break;
            }
        }

        for (int i = 0; i < getNpcData().getHandItems().size(); i++) {
            if (getItemBySlot(EquipmentSlot.values()[i + 4]).isEmpty()) {
                getNpcData().getHandItems().set(i, pItemEntity.getItem());
                break;
            }
        }

        NPCManager.updateExisting(this);
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(NPC_DATA, new NPCData());
        this.entityData.define(NPC_ID, 0);
        this.entityData.define(ROTATOR_TARGET, Optional.empty());
        this.entityData.define(ROTATOR_TARGET_HEAD_ONLY, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.put("NPCData", this.entityData.get(NPC_DATA).serialize());
        compoundTag.putInt("npcId", getNpcId());

    }

    @Override
    public void readAdditionalSaveData(CompoundTag $$0) {
        super.readAdditionalSaveData($$0);
        NPCData npcData = new NPCData();
        npcData.deserialize($$0.getCompound("NPCData"));

        boolean refreshEntity = (this.getNpcData().isSaddled != npcData.isSaddled);

        this.entityData.set(NPC_DATA, npcData);
        this.entityData.set(NPC_ID, $$0.getInt("npcId"));

        if (refreshEntity) {
            this.currentEntity = null;
        }
    }

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> pDataValues) {
        super.onSyncedDataUpdated(pDataValues);

        this.currentEntity = null;
    }

    @Override
    public void tick() {
        NPCData npcData = getNpcData();
        if (getNpcData().getHurtTime())
            this.hurtTime = 10;

        if (currentEntity != null && !ScreenShotManager.SCREENSHOTTING) {
            if(getNpcData().isHasLivingAnimations()) {
                currentEntity.setSilent(true);
                currentEntity.tick();
            }
            this.fixupDimensions();
            currentEntity.hurtTime = this.hurtTime;
        }
        if (!ScreenShotManager.SCREENSHOTTING) {
            super.tick();
            refreshDimensions();
        }
    }

    @Override
    public boolean isDiscrete() {
        return getNpcData().isSneaking();
    }

    @Override
    public Pose getPose() {
        return getNpcData().isSneaking() ? Pose.CROUCHING : Pose.STANDING;
    }

    @Override
    public EntityDimensions getDimensions(Pose pPose) {
        if (currentEntity != null) {
            return currentEntity.getDimensions(pPose).scale(getNpcData().getScale()/5f);
        }
        return POSES.getOrDefault(pPose, STANDING_DIMENSIONS).scale(getNpcData().getScale()/5f);
    }


    @Override
    public void baseTick() {
        super.baseTick();

        if (this.getNpcData().entityLevel == null) {
            this.getNpcData().entityLevel = this.level().dimension();
        }

        if (level().isClientSide) return;

        if (this.getNpcData().entityId == -1) {
            this.getNpcData().entityId = this.getId();

            // send to all
            for (Player player : level().players()) {
                NPCManager.sendExistingToPlayer(player);
            }
        }

        if (this.getRotatorTarget() != null) {
            Player player = this.level().getPlayerByUUID(this.getRotatorTarget());
            if (player != null) {
                if (!this.isRotatorTargetHeadOnly()) {
                    this.lookAt(player, 30.0F, 30.0F);
                } else {
                    // rotate head to look at player
                    Vec3 playerEyes = player.getEyePosition(1.0F);
                    Vec3 npcEyes = this.getEyePosition(1.0F);

                    BodyPartTransforms headTransforms = getNpcData().getBodyPartTransforms().computeIfAbsent("head", (name) -> new BodyPartTransforms("head", 0, 0, 0, 0, 0, 0));

                    double deltaX = npcEyes.x - playerEyes.x;
                    double deltaY = npcEyes.y - playerEyes.y;
                    double deltaZ = npcEyes.z - playerEyes.z;

                    double distanceXZ = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

                    float yRot = (float) ((Mth.atan2(deltaZ, deltaX) * (180F / Math.PI)) - 90F + this.getNpcData().getyRot());
                    float xRot = (float) ((Mth.atan2(deltaY, distanceXZ) * (180F / Math.PI)));

                    headTransforms.setyRot(yRot);
                    headTransforms.setxRot(xRot);
                }
            }
        }
        if (NPCManager.EXISTING_NPCS.containsKey(getNpcId())) {
            if (NPCManager.EXISTING_NPCS.get(getNpcId()).requiresUpdate()) {
                this.entityData.set(NPC_DATA, NPCManager.EXISTING_NPCS.get(getNpcId()).data());
                NPCManager.EXISTING_NPCS.put(getNpcId(), new NPCManager.ExistingNPCs(NPCManager.EXISTING_NPCS.get(getNpcId()).data(), blockPosition(), false));
            }
        } else {
            discard();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy())
            NPCManager.removeExisting(this.getNpcId(), level(), false);
        super.remove(reason);
    }

    public void lookAt(Entity pEntity, float pMaxYRotIncrease, float pMaxXRotIncrease) {
        double d0 = pEntity.getX() - this.getX();
        double d2 = pEntity.getZ() - this.getZ();
        double d1;
        if (pEntity instanceof LivingEntity livingentity) {
            d1 = livingentity.getEyeY() - this.getEyeY();
        } else {
            d1 = (pEntity.getBoundingBox().minY + pEntity.getBoundingBox().maxY) / 2.0D - this.getEyeY();
        }

        double d3 = Math.sqrt(d0 * d0 + d2 * d2);
        float f = (float) (Mth.atan2(d2, d0) * (double) (180F / (float) Math.PI)) + 90f;
        float f1 = (float) (-(Mth.atan2(d1, d3) * (double) (180F / (float) Math.PI)));
        this.getNpcData().setyRot(this.rotlerp((float) this.getNpcData().getyRot(), -f, pMaxYRotIncrease));
    }

    private float rotlerp(float $$0, float $$1, float $$2) {
        float $$3 = Mth.wrapDegrees($$1 - $$0);
        if ($$3 > $$2) {
            $$3 = $$2;
        }

        if ($$3 < -$$2) {
            $$3 = -$$2;
        }

        return $$0 + $$3;
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return getNpcData().getArmorItems();
    }

    @Override
    public @NotNull ItemStack getItemBySlot(EquipmentSlot equipmentSlot) {
        return switch (equipmentSlot.getType()) {
            case HAND -> this.getNpcData().getHandItems().get(equipmentSlot.getIndex());
            case ARMOR -> this.getNpcData().getArmorItems().get(equipmentSlot.getIndex());
        };
    }

    @Override
    public void setItemSlot(EquipmentSlot equipmentSlot, ItemStack itemStack) {
        this.verifyEquippedItem(itemStack);
        switch (equipmentSlot.getType()) {
            case HAND:
                this.onEquipItem(equipmentSlot, this.getNpcData().getHandItems().set(equipmentSlot.getIndex(), itemStack), itemStack);
                break;
            case ARMOR:
                this.onEquipItem(equipmentSlot, this.getNpcData().getArmorItems().set(equipmentSlot.getIndex(), itemStack), itemStack);
        }

    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override
    public void push(Entity $$0) {

    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> $$0) {
        super.onSyncedDataUpdated($$0);
        if (NPC_DATA.equals($$0)) {
            this.hurtTime = this.getEntityData().get(NPC_DATA).getHurtTime() ? 10 : 0;
        }
    }

    @Override
    protected void pushEntities() {

    }

    @Nullable
    @Override
    public Component getCustomName() {
        return Component.literal(entityData.get(NPC_DATA).getName()).withStyle(Style.EMPTY.withColor(entityData.get(NPC_DATA).getNameColor()));
    }

    @Override
    public boolean shouldShowName() {
        return entityData.get(NPC_DATA).isShowName();
    }


    public void setRemainingUseTicks(int $$0) {
        useItemRemaining = $$0;
    }

    @Override
    public ItemStack getUseItem() {
        if ((getItemBySlot(EquipmentSlot.MAINHAND).getItem() instanceof BowItem || getItemBySlot(EquipmentSlot.MAINHAND).getItem() instanceof CrossbowItem) && getNpcData().getArmorItems().get(4).getCount() > 0) {
            return getItemBySlot(EquipmentSlot.MAINHAND);
        }
        if ((getItemBySlot(EquipmentSlot.OFFHAND).getItem() instanceof BowItem || getItemBySlot(EquipmentSlot.OFFHAND).getItem() instanceof CrossbowItem) && getNpcData().getArmorItems().get(4).getCount() > 0) {
            return getItemBySlot(EquipmentSlot.OFFHAND);
        }
        if (getNpcData().isUsingRightHand() && getItemBySlot(EquipmentSlot.MAINHAND).getItem() instanceof ShieldItem) {
            return getItemBySlot(EquipmentSlot.MAINHAND);
        }
        if (getNpcData().isUsingLeftHand() && getItemBySlot(EquipmentSlot.OFFHAND).getItem() instanceof ShieldItem) {
            return getItemBySlot(EquipmentSlot.OFFHAND);
        }
        return super.getUseItem();
    }

    @Override
    public boolean isUsingItem() {
        return getUseItem().getItem() instanceof BowItem || getUseItem().getItem() instanceof CrossbowItem || getUseItem().getItem() instanceof ShieldItem;
    }

    public int getPoseUseItemRemainingTicks() {
        return getNpcData().isUsingLeftHand() || getNpcData().isUsingRightHand() ? 10 : 0;
    }

    @Override
    public InteractionHand getUsedItemHand() {
        return getNpcData().isUsingRightHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public int getUseItemRemainingTicks() {
        if (getUseItem().getItem() instanceof BowItem) {
            int count = getNpcData().getArmorItems().get(4).getCount();
            if (count == 1) {
                return 72000;
            }
            if (count == 2) {
                return 72000 - 13;
            }
            if (count >= 3) {
                return 72000 - 18;
            }
        }
        if (getUseItem().getItem() instanceof CrossbowItem) {
            int count = getNpcData().getArmorItems().get(4).getCount();
            if (count == 1) {
                return CrossbowItem.getChargeDuration(getUseItem());
            }
            if (count == 2) {
                return (int) (CrossbowItem.getChargeDuration(getUseItem()) * 0.58) - 1;
            }
            if (count >= 3) {
                return 0;
            }
        }
        return super.getUseItemRemainingTicks();
    }

    @Override
    protected void actuallyHurt(DamageSource source, float $$1) {
        if (source == level().damageSources().genericKill()) {
            super.actuallyHurt(source, $$1);
        }
    }


    @Override
    public boolean hurt(DamageSource $$0, float $$1) {
        if ($$0 == level().damageSources().genericKill()) {
            return super.hurt($$0, $$1);
        }
        return false;
    }

    @Override
    protected void updateUsingItem(ItemStack $$0) {

    }

    @Override
    public boolean isCrouching() {
        return getNpcData().isSneaking();
    }


    @Override
    public float getNameTagOffsetY() {
        if(currentEntity != null)
            return currentEntity.getNameTagOffsetY();
//        return ((super.getNameTagOffsetY()* (getNpcData().getScale() / 5f) * (getNpcData().isSneaking() ? 0.8f : 0.9f)) );
        return this.getBbHeight() + (0.5f * (getNpcData().getScale() / 5f));
    }

    public boolean isCapeLoaded() {
        return this.entityData.get(NPC_DATA).getCachedCapeData() != null;
    }

    public boolean isModelPartShown(PlayerModelPart playerModelPart) {
        return true;
    }

    public ResourceLocation getCloakTextureLocation() {
        return getNpcData().getFileCape();
    }

    public void setTexture(String texture) throws IOException {
        this.entityData.get(NPC_DATA).setCachedSkinData(ByteBuffer.wrap(IOUtils.toByteArray(new URL(texture))));
    }

    @Override
    public void checkDespawn() {

    }

    public ResourceLocation getSkinTextureLocation() {
        if (this.entityData.get(NPC_DATA).getCachedSkinData() == null) {
            return new ResourceLocation("textures/entity/player/wide/steve.png");
        }
        return getNpcData().getFileSkin();
    }


    @Override
    public AABB getBoundingBoxForCulling() {
        if(currentEntity != null)
            return currentEntity.getBoundingBoxForCulling().inflate(getNpcData().getScale()/5d);
        return super.getBoundingBoxForCulling().inflate(getNpcData().getScale()/5d);
    }
}

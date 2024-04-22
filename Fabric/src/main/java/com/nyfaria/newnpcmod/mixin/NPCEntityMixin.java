package com.nyfaria.newnpcmod.mixin;

import com.nyfaria.newnpcmod.entity.NPCEntity;
import dev.tr7zw.skinlayers.accessor.PlayerSettings;
import dev.tr7zw.skinlayers.api.Mesh;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

import java.util.UUID;

@Mixin(NPCEntity.class)
public abstract class NPCEntityMixin extends PathfinderMob implements PlayerSettings {
    private Mesh headMesh;
    private Mesh torsoMesh;
    private Mesh leftArmMesh;
    private Mesh rightArmMesh;
    private Mesh leftLegMesh;
    private Mesh rightLegMesh;
    private ResourceLocation currentSkin = null;
    private boolean thinarms = false;

    protected NPCEntityMixin(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public Mesh getHeadMesh() {
        return this.headMesh;
    }

    public void setHeadMesh(Mesh headMesh) {
        this.headMesh = headMesh;
    }

    public Mesh getTorsoMesh() {
        return this.torsoMesh;
    }

    public void setTorsoMesh(Mesh torsoMesh) {
        this.torsoMesh = torsoMesh;
    }

    public Mesh getLeftArmMesh() {
        return this.leftArmMesh;
    }

    public void setLeftArmMesh(Mesh leftArmMesh) {
        this.leftArmMesh = leftArmMesh;
    }

    public Mesh getRightArmMesh() {
        return this.rightArmMesh;
    }

    public void setRightArmMesh(Mesh rightArmMesh) {
        this.rightArmMesh = rightArmMesh;
    }

    public Mesh getLeftLegMesh() {
        return this.leftLegMesh;
    }

    public void setLeftLegMesh(Mesh leftLegMesh) {
        this.leftLegMesh = leftLegMesh;
    }

    public Mesh getRightLegMesh() {
        return this.rightLegMesh;
    }

    public void setRightLegMesh(Mesh rightLegMesh) {
        this.rightLegMesh = rightLegMesh;
    }

    public ResourceLocation getCurrentSkin() {
        return this.currentSkin;
    }

    public void setCurrentSkin(ResourceLocation skin) {
        this.currentSkin = skin;
    }

    public UUID getUUID() {
        return super.uuid;
    }

    public boolean hasThinArms() {
        return this.thinarms;
    }

    public void setThinArms(boolean thin) {
        this.thinarms = thin;
    }
}

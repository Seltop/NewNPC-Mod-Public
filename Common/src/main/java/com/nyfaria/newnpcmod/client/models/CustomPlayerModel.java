package com.nyfaria.newnpcmod.client.models;

import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.EquipmentSlot;

public class CustomPlayerModel<T extends NPCEntity> extends PlayerModel<T> {
    public CustomPlayerModel(ModelPart $$0, boolean $$1) {
        super($$0, $$1);
    }

    @Override
    public void setupAnim(T npc, float $$1, float $$2, float $$3, float $$4, float $$5) {
        if (npc.getNpcData().isSneaking()) {
            this.body.xRot = 0.5F;
            this.rightArm.xRot += 0.4F;
            this.leftArm.xRot += 0.4F;
            this.rightLeg.z = 4.0F;
            this.leftLeg.z = 4.0F;
            this.rightLeg.y = 12.2F;
            this.leftLeg.y = 12.2F;
            this.head.y = 4.2F;
            this.body.y = 3.2F;
            this.leftArm.y = 5.2F;
            this.rightArm.y = 5.2F;
            this.leftPants.copyFrom(this.leftLeg);
            this.rightPants.copyFrom(this.rightLeg);
            this.leftSleeve.copyFrom(this.leftArm);
            this.rightSleeve.copyFrom(this.rightArm);
            this.jacket.copyFrom(this.body);
            if (npc.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
                this.cloak.z = 1.4F;
                this.cloak.y = 1.85F;
            } else {
                this.cloak.z = 0.3F;
                this.cloak.y = 0.8F;
            }
        }
    }

}

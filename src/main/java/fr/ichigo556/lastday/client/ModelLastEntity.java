package fr.ichigo556.lastday.client;

import fr.ichigo556.lastday.entity.LastEntity;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.entity.Entity;

public class ModelLastEntity extends ModelPlayer {

    public ModelLastEntity() {
        super(0.0F, false);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount,
                                  float ageInTicks, float netHeadYaw,
                                  float headPitch, float scaleFactor,
                                  Entity entityIn) {
        super.setRotationAngles(limbSwing, limbSwingAmount,
                ageInTicks, netHeadYaw, headPitch, scaleFactor, entityIn);

        if (!(entityIn instanceof LastEntity))
            return;

        byte pose = ((LastEntity) entityIn).getPose();

        if (pose == LastEntity.POSE_LEFT_ARM) {
            this.bipedRightArm.rotateAngleX = -1.5F;  // inversé : gauche→droit
        }
        else if (pose == LastEntity.POSE_RIGHT_ARM) {
            this.bipedLeftArm.rotateAngleX = -1.5F;   // inversé : droit→gauche
        }
        else if (pose == LastEntity.POSE_BOTH_ARMS) {
            this.bipedRightArm.rotateAngleX = -2.6F;
            this.bipedLeftArm.rotateAngleX = -2.6F;
        }

        this.bipedLeftArmwear.rotateAngleX = this.bipedLeftArm.rotateAngleX;
        this.bipedLeftArmwear.rotateAngleY = this.bipedLeftArm.rotateAngleY;
        this.bipedLeftArmwear.rotateAngleZ = this.bipedLeftArm.rotateAngleZ;

        this.bipedRightArmwear.rotateAngleX = this.bipedRightArm.rotateAngleX;
        this.bipedRightArmwear.rotateAngleY = this.bipedRightArm.rotateAngleY;
        this.bipedRightArmwear.rotateAngleZ = this.bipedRightArm.rotateAngleZ;
    }
}
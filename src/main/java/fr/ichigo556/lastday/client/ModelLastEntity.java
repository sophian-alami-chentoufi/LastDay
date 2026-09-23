package fr.ichigo556.lastday.client;

import fr.ichigo556.lastday.entity.LastEntity;
import net.minecraft.client.model.ModelPlayer;

public class ModelLastEntity extends ModelPlayer {

    public ModelLastEntity() {
        super(0.0F, false);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount,
                                  float ageInTicks, float netHeadYaw,
                                  float headPitch, float scaleFactor,
                                  net.minecraft.entity.Entity entityIn) {
        super.setRotationAngles(limbSwing, limbSwingAmount,
                ageInTicks, netHeadYaw, headPitch, scaleFactor, entityIn);

        if (!(entityIn instanceof LastEntity))
            return;

        byte pose = ((LastEntity) entityIn).getPose();

        if (pose == LastEntity.POSE_LEFT_ARM) {
            this.bipedLeftArm.rotateAngleX = -1.5F;
        }
        else if (pose == LastEntity.POSE_RIGHT_ARM) {
            this.bipedRightArm.rotateAngleX = -1.5F;
        }
        else if (pose == LastEntity.POSE_BOTH_ARMS) {
            this.bipedRightArm.rotateAngleX = -2.6F;
            this.bipedLeftArm.rotateAngleX = -2.6F;
        }
    }
}
package fr.ichigo556.lastday.client;

import fr.ichigo556.lastday.entity.LastEntity;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderLastEntity extends RenderLiving<LastEntity> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("lastday", "textures/entity/last_entity.png");

    public RenderLastEntity(RenderManager manager) {
        super(manager, new ModelLastEntity(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(LastEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void preRenderCallback(LastEntity entity, float partialTicks) {
        float time = entity.ticksExisted + partialTicks;
        float shakeX = net.minecraft.util.math.MathHelper.sin(time * 2.5F) * 0.09F
                + net.minecraft.util.math.MathHelper.sin(time * 7.3F) * 0.05F;
        float shakeZ = net.minecraft.util.math.MathHelper.cos(time * 3.1F) * 0.09F
                + net.minecraft.util.math.MathHelper.cos(time * 6.7F) * 0.05F;
        net.minecraft.client.renderer.GlStateManager.translate(shakeX, 0, shakeZ);
    }
}
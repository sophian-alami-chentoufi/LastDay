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
        float shake = (entity.ticksExisted + partialTicks) * 0.3F;
        float offsetX = net.minecraft.util.math.MathHelper.sin(shake) * 0.03F;
        float offsetZ = net.minecraft.util.math.MathHelper.cos(shake * 1.3F) * 0.03F;
        net.minecraft.client.renderer.GlStateManager.translate(offsetX, 0, offsetZ);
    }
}
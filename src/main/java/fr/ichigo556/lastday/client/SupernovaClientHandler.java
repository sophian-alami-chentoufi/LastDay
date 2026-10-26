package fr.ichigo556.lastday.client;

import fr.ichigo556.lastday.dimension.WorldProviderSpace;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class SupernovaClientHandler {

    private boolean wasInSpace = false;

    private boolean inSpace() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.world != null && mc.world.provider instanceof WorldProviderSpace;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {

        if (event.phase != TickEvent.Phase.END)
            return;

        boolean now = inSpace();

        // On vient de quitter l'espace
        if (wasInSpace && !now)
            ClientSupernova.leaveSpace();

        wasInSpace = now;

        if (Minecraft.getMinecraft().isGamePaused())
            return;

        ClientSupernova.tick();
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {

        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL)
            return;

        if (!ClientSupernova.isStarted() || !inSpace())
            return;

        float t = ClientSupernova.time(event.getPartialTicks());

        // Seule la légère teinte bleue reste (supprime ces 3 lignes pour l'enlever aussi)
        float blue = ClientSupernova.blueAlpha(t);
        if (blue > 0.01F)
            fill(event.getResolution(), blue, 0x2F5FFF);
    }

    private void fill(ScaledResolution res, float alpha, int rgb) {
        int a = ((int) (Math.min(1F, alpha) * 255F)) & 0xFF;
        Gui.drawRect(0, 0, res.getScaledWidth(), res.getScaledHeight(), (a << 24) | rgb);
    }
    

    // Tremblement de caméra (roulis uniquement)
    @SubscribeEvent
    public void onCamera(EntityViewRenderEvent.CameraSetup event) {

        if (!ClientSupernova.isStarted() || !inSpace())
            return;

        float partial = (float) event.getRenderPartialTicks();
        float t = ClientSupernova.time(partial);
        float intensity = ClientSupernova.shake(t);
        if (intensity <= 0F)
            return;

        float roll = MathHelper.sin(t * 2.7F) * intensity
                + MathHelper.sin(t * 6.3F) * intensity * 0.5F;
        event.setRoll(event.getRoll() + roll);
    }

    // Le champ de vision s'élargit : les bords de l'écran s'étirent, on a l'impression d'être aspiré
    @SubscribeEvent
    public void onFov(EntityViewRenderEvent.FOVModifier event) {

        if (!ClientSupernova.isStarted() || !inSpace())
            return;

        float t = ClientSupernova.time((float) event.getRenderPartialTicks());
        float boost = ClientSupernova.fovBoost(t);

        if (boost > 0F)
            event.setFOV(event.getFOV() + boost);
    }
}
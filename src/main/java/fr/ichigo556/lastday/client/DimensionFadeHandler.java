package fr.ichigo556.lastday.client;

import fr.ichigo556.lastday.LastDay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class DimensionFadeHandler {

    private static final int BURGUNDY = 0x6E0C1C;
    private static final int DURATION = 50; // 2,5 s

    private Integer lastDim = null;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {

        if (event.phase != TickEvent.Phase.END)
            return;

        Minecraft mc = Minecraft.getMinecraft();

        if (mc.world == null) {
            lastDim = null;
            ScreenFade.cancel();
            return;
        }

        int dim = mc.world.provider.getDimension();

        // Entrée ou sortie de LastDay
        if (lastDim != null && lastDim != dim
                && (lastDim == LastDay.DIM_ID || dim == LastDay.DIM_ID)) {
            ScreenFade.request(BURGUNDY, DURATION);
        }

        lastDim = dim;

        if (!mc.isGamePaused())
            ScreenFade.tick();
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {

        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL)
            return;

        float alpha = ScreenFade.alpha(event.getPartialTicks());
        if (alpha <= 0.01F)
            return;

        int a = ((int) (alpha * 255F)) & 0xFF;
        ScaledResolution res = event.getResolution();
        Gui.drawRect(0, 0, res.getScaledWidth(), res.getScaledHeight(), (a << 24) | ScreenFade.color());
    }
}
package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.client.TimeChangerAnimation;
import fr.ichigo556.lastday.dimension.WorldProviderLastDay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientEventHandler {
    public static int nbParticules = 50; //80 particules par seconde dans un grand rayon autour du joueur

    // ── Paramètres de brume ──────────────────────────────────────────────────
    public static float FOG_RED   = 0.6f;  // composante rouge
    public static float FOG_GREEN = 0.2f;  // composante verte
    public static float FOG_BLUE  = 0.05f; // composante bleue
    public static float FOG_START = 5.0f;  // distance début du brouillard (en blocs)
    public static float FOG_END   = 40.0f; // distance fin du brouillard (en blocs)
    // ────────────────────────────────────────────────────────────────────────

    @SubscribeEvent
    public void onFogDensity(EntityViewRenderEvent.RenderFogEvent event) {

        Minecraft mc = Minecraft.getMinecraft();

        if (!(mc.world.provider instanceof WorldProviderLastDay))
            return;

        GlStateManager.setFogStart(FOG_START);
        GlStateManager.setFogEnd(FOG_END);
    }

    //Event 1 : Parcticule de cendre dans l'air (meme particule généré que quand on éteint un feu ou quand on transforme de la lave en obsi
    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onGenerateCendresParticules(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null || mc.world == null) return;
        if (!(mc.world.provider instanceof WorldProviderLastDay)) return;

        // Spawne quelques particules autour du joueur à chaque tick
        for (int i = 0; i < nbParticules; i++) {
            double x = player.posX + (mc.world.rand.nextDouble() - 0.5) * 160;
            double y = player.posY + mc.world.rand.nextDouble() * 80; // jusqu'à 40 blocs au dessus
            double z = player.posZ + (mc.world.rand.nextDouble() - 0.5) * 160;

            mc.world.spawnParticle(
                    EnumParticleTypes.SMOKE_LARGE,
                    x, y, z,
                    0, 0.01, 0
            );
        }
    }


    //Mettre a jour le fait que l'animation du tp est active ou non
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {

        if(event.phase != TickEvent.Phase.END)
            return;

        if(!TimeChangerAnimation.running)
            return;

        TimeChangerAnimation.update();
    }


    public static void register(){
        MinecraftForge.EVENT_BUS.register(new ClientEventHandler());
        MinecraftForge.EVENT_BUS.register(new fr.ichigo556.lastday.client.SupernovaClientHandler());
        MinecraftForge.EVENT_BUS.register(new fr.ichigo556.lastday.client.DimensionFadeHandler());
    }
}

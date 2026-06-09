package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.dimension.WorldProviderLastDay;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EventHandlerLastDay {
    public static int nbParticules = 80; //80 particules par seconde dans un grand rayon autour du joueur


    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        //Handler éphémère pour tester le monde
        if (event.getWorld().isRemote) return;
        if (event.getItemStack().getItem() != Items.STICK) return;

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();
        int targetDim = (player.dimension == 0) ? LastDay.DIM_ID : 0;
        WorldServer world = player.getServer().getWorld(targetDim);
        player.changeDimension(targetDim, new TeleporterSimple(world));
    }


    /* Event en lien avec l'ambiance de la dimension */

    //Event 1 : Parcticule de cendre dans l'air (meme particule généré que quand on éteint un feu ou quand on transforme de la lave en obsi
    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onClientTick(TickEvent.ClientTickEvent event) {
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







    public static void register() {
        MinecraftForge.EVENT_BUS.register(new EventHandlerLastDay());
    }
}
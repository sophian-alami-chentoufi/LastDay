package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class EventHandlerLastDay {
    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        /*----------Code de téléportation temporaire le temps d'implémenter la mécanique de gameplay ----------*/
        if (event.getWorld().isRemote) return;
        if (event.getItemStack().getItem() != Items.STICK) return;

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();
        int targetDim = (player.dimension == 0) ? LastDay.DIM_ID : 0;
        WorldServer world = player.getServer().getWorld(targetDim);
        player.changeDimension(targetDim, new TeleporterSimple(world));
    }


    public static void register() {
        MinecraftForge.EVENT_BUS.register(new EventHandlerLastDay());
    }


}
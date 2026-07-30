package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.data.LastDayData;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class DebugHandler {

    public static final boolean fastAccess = false; //Booléen permettant d'accéder a LastDay via le stick
    public static final boolean printTicks = true; //Booléen permettant d'afficher les ticks dans LastDay

    //Debug : accès facile a la dimension
    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        //Handler éphémère pour tester le monde
        if(!fastAccess) return;
        if (event.getWorld().isRemote) return;
        if (event.getItemStack().getItem() != Items.STICK) return;

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();
        int targetDim = (player.dimension == 0) ? LastDay.DIM_ID : 0;
        WorldServer world = player.getServer().getWorld(targetDim);
        player.changeDimension(targetDim, new TeleporterSimple(world));
    }


    //Debug : affiche les ticks de la dimension
    @SubscribeEvent
    public void onDebugTick(TickEvent.PlayerTickEvent event) {
        if(!printTicks) return;
        if (event.phase != TickEvent.Phase.END) return;
        //if (event.player.dimension != LastDay.DIM_ID) return;
        LastDayData data = LastDayData.get(event.player.world);
        event.player.sendMessage(new net.minecraft.util.text.TextComponentString("Compteur tick : " + data.time + " LastDay time : " + event.player.world.getWorldTime()));
    }
}

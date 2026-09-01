package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.structures.EternalPlaceGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDestroyBlockEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import javax.swing.text.html.parser.Entity;
import java.util.Iterator;

public class StructureProtectionHandler {

    private static final int WIDTH = 32;
    private static final int HEIGHT = 12;
    private static final int LENGTH = 24;

    private static boolean isInZone(World world, BlockPos pos) {

        if (world.isRemote)
            return false;

        if (world.provider.getDimension() != LastDay.DIM_ID)
            return false;

        LastDayData overworldData = LastDayData.get(world.getMinecraftServer().getWorld(0));
        BlockPos origin = overworldData.eternalPlacePos;

        if (origin == null)
            return false;

        int dx = pos.getX() - origin.getX();
        int dy = pos.getY() - origin.getY();
        int dz = pos.getZ() - origin.getZ();

        return dx >= 0 && dx < WIDTH
                && dy >= 0 && dy < HEIGHT
                && dz >= 0 && dz < LENGTH;
    }

    private void errorMessage(EntityPlayer player){
        player.sendMessage(new TextComponentString(TextFormatting.DARK_GRAY+ "A strange force prevents you from interacting with the area..."));
    }

    // Casse par un joueur (main ou outil)
    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (isInZone(event.getWorld(), event.getPos())) {
            event.setCanceled(true);
            errorMessage(event.getPlayer());
        }
    }

    // Casse par une entité "classique" : zombie défonçant une porte, Wither, Ender Dragon...
    // (Ne couvre PAS les Endermen : Forge ne fournit pas de hook exploitable pour ça,
    @SubscribeEvent
    public void onLivingDestroyBlock(LivingDestroyBlockEvent event) {
        World world = event.getEntity().world;
        if (isInZone(world, event.getPos())) {
            event.setCanceled(true);
        }
    }

    // Explosions : TNT, creepers, météorites, creeper chargé par la foudre...
    @SubscribeEvent
    public void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getWorld().isRemote)
            return;

        Iterator<BlockPos> it = event.getAffectedBlocks().iterator();
        while (it.hasNext()) {
            if (isInZone(event.getWorld(), it.next())) {
                it.remove();
            }
        }
    }
}
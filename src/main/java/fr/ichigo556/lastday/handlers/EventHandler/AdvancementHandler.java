package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.data.LastDayData;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class AdvancementHandler {

    // Même volume que StructureProtectionHandler
    private static final int WIDTH = 32;
    private static final int HEIGHT = 12;
    private static final int LENGTH = 24;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {

        if (event.phase != TickEvent.Phase.END)
            return;

        if (event.player.world.isRemote)
            return;

        if (event.player.dimension != LastDay.DIM_ID)
            return;

        // Inutile de vérifier à chaque tick
        if (event.player.ticksExisted % 10 != 0)
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.player;

        if (AdvancementHelper.isDone(player, AdvancementHelper.ETERNAL_PLACE))
            return;

        LastDayData overworldData = LastDayData.get(player.getServer().getWorld(0));

        if (!overworldData.eternalPlaceGenerated || overworldData.eternalPlacePos == null)
            return;

        BlockPos origin = overworldData.eternalPlacePos;

        AxisAlignedBB zone = new AxisAlignedBB(
                origin.getX(), origin.getY(), origin.getZ(),
                origin.getX() + WIDTH, origin.getY() + HEIGHT, origin.getZ() + LENGTH
        );

        if (zone.contains(player.getPositionVector())) {
            AdvancementHelper.grant(player, AdvancementHelper.ETERNAL_PLACE);
        }
    }
}
package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.init.ModItem;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

public class StonesHandler {





    @SubscribeEvent
    public void getAccelerationStone(PlayerWakeUpEvent event) {

        if (event.updateWorld()) return;

        EntityPlayer player = event.getEntityPlayer();

        if (player.world.isRemote) return;

        ItemStack stack = new ItemStack(ModItem.ACCELERATION_STONE);

        if (!player.inventory.hasItemStack(stack)) {
            player.addItemStackToInventory(stack);
        }
    }






    @SubscribeEvent
    public void getSlowDownStone(BlockEvent.HarvestDropsEvent event) {

        if(event.getWorld().isRemote) return;

        if(!(event.getHarvester() instanceof EntityPlayer))
            return;

        Block block = event.getState().getBlock();
        if(block != Blocks.WHEAT && block != Blocks.POTATOES && block != Blocks.CARROTS && block != Blocks.BEETROOTS)
            return;

        BlockCrops crop = (BlockCrops) event.getState().getBlock();

        if(!crop.isMaxAge(event.getState()))
            return;

        EntityPlayer player = event.getHarvester();

        ItemStack stack = new ItemStack(ModItem.SLOW_DOWN_STONE);

        if(!player.inventory.hasItemStack(stack)) {
            player.addItemStackToInventory(stack);
        }
    }







    @SubscribeEvent
    public void getStopStone1(LivingDeathEvent event) {

        if (!(event.getEntityLiving() instanceof EntityPlayerMP))
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving();

        LastDayData data = LastDayData.get(event.getEntity().world);

        data.candidatStopStone.add(player.getUniqueID());

        data.markDirty();
    }






    @SubscribeEvent
    public void getStopStone2(PlayerEvent.PlayerRespawnEvent event) {

        EntityPlayer player = event.player;

        LastDayData data = LastDayData.get(event.player.world);

        if (!data.candidatStopStone.remove(player.getUniqueID()))
            return;

        ItemStack stack = new ItemStack(ModItem.STOP_STONE);

        if (!player.inventory.hasItemStack(stack)) {
            player.addItemStackToInventory(stack);
        }
    }







    @SubscribeEvent
    public void getSpaceStone(PlayerEvent.PlayerChangedDimensionEvent event) {

        EntityPlayer player = event.player;

        if(player.world.isRemote)
            return;

        if(event.toDim== LastDay.DIM_ID) return;

        ItemStack stack = new ItemStack(ModItem.SPACE_STONE);

        if(!player.inventory.hasItemStack(stack)) {
            player.addItemStackToInventory(stack);
        }
    }





}

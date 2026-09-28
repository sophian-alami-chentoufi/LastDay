package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.blocks.BlockLocalisator;
import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.init.ModItem;
import fr.ichigo556.lastday.network.PacketHandler;
import fr.ichigo556.lastday.network.PacketPlayLastDayMusic;
import fr.ichigo556.lastday.network.PacketSyncLastDayTime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.List;

public class CheckHandler {







    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {

        if(event.phase != TickEvent.Phase.END)
            return;

        if(event.world.isRemote)
            return;

        if(event.world.provider.getDimension() != LastDay.DIM_ID)
            return;

        LastDayData data = LastDayData.get(event.world);

        if(data.lastDayEnded)
            return;

        int worldTime = data.time;

        // Deux minutes restantes : Alerte
        if (worldTime >= 21600 && !data.twoMinutesWarningPlayed) {
            data.twoMinutesWarningPlayed = true;
            data.markDirty();

            MinecraftServer server = event.world.getMinecraftServer();
            for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
                if (player.dimension != LastDay.DIM_ID)
                    continue;
                player.sendMessage(new TextComponentString(
                        TextFormatting.RED + "Two Minutes Remaining..."
                ));
                player.world.playSound(
                        null,
                        player.getPosition(),
                        SoundEvents.BLOCK_COMPARATOR_CLICK,
                        SoundCategory.PLAYERS,
                        5.0F,
                        1.0F
                );
            }
        }

        // Dernière minute : musique reseting, sauf en boucle 5 (gérée par le boss)
        if(worldTime >= 22300 && !data.finalMusicPlayed) {

            data.finalMusicPlayed = true;
            data.markDirty();

            if (data.boucle != 5) {
                MinecraftServer server = event.world.getMinecraftServer();
                for(EntityPlayerMP player : server.getPlayerList().getPlayers()) {
                    if(player.dimension != LastDay.DIM_ID)
                        continue;
                    PacketHandler.INSTANCE.sendTo(
                            new PacketPlayLastDayMusic(),
                            player
                    );
                }
            }
        }

        // Fin de LastDay
        if(worldTime < 24000){
            data.time++;
            if(data.time % 20 == 0) {
                data.markDirty();
            }

            MinecraftServer server = event.world.getMinecraftServer();
            for(EntityPlayerMP player : server.getPlayerList().getPlayers()) {
                if(player.dimension != LastDay.DIM_ID)
                    continue;
                PacketHandler.INSTANCE.sendTo(
                        new PacketSyncLastDayTime(data.time),
                        player);
            }
            return;
        }

        data.lastDayEnded = true;
        data.markDirty();

        MinecraftServer server = event.world.getMinecraftServer();
        WorldServer overworld = server.getWorld(0);
        WorldServer lastDayWorld = (WorldServer) event.world;

        if (data.bossActive) {
            if (BossHandler.INSTANCE != null) {
                BossHandler.INSTANCE.beginDeathSequence(lastDayWorld, data);
            }
            return;
        }

        List<EntityPlayerMP> players = new java.util.ArrayList<>();
        for(EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            if(player.dimension == LastDay.DIM_ID)
                players.add(player);
        }

        for(EntityPlayerMP player : players) {

            player.changeDimension(0, new TeleporterSimple(overworld));

            if (data.trial5Failed) {
                ItemStack skipper = new ItemStack(ModItem.TIME_SKIPPER);
                if (!player.inventory.hasItemStack(skipper)) {
                    player.addItemStackToInventory(skipper);
                }
                player.sendMessage(new TextComponentString(
                        TextFormatting.DARK_RED + "Encounter : FAILURE"
                ));
                player.sendMessage(new TextComponentString(
                        TextFormatting.GRAY + "The phenomenon gives you a chance, try again the next day..."
                ));
            } else {
                player.sendMessage(new TextComponentString(
                        TextFormatting.RED + "The last day has ended."
                ));
            }
        }
    }




    //Vérifie quand doit d'éteindre le Localisator
    @SubscribeEvent
    public void updateLocalisator(TickEvent.WorldTickEvent event) {

        if (event.phase != TickEvent.Phase.END)
            return;

        if (event.world.isRemote)
            return;

        LastDayData data = LastDayData.get(event.world);

        if (data.activatedLocalisator == null)
            return;

        if (event.world.getTotalWorldTime() < data.localisatorDeactivateTick)
            return;

        event.world.setBlockState(
                data.activatedLocalisator,
                event.world.getBlockState(data.activatedLocalisator)
                        .withProperty(BlockLocalisator.ACTIVATED, false)
        );

        data.activatedLocalisator = null;
        data.localisatorDeactivateTick = -1;
        data.markDirty();
    }


}

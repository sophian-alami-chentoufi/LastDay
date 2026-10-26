package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.LastDayText;
import fr.ichigo556.lastday.blocks.BlockLocalisator;
import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.init.ModBlocks;
import fr.ichigo556.lastday.init.ModItem;
import fr.ichigo556.lastday.item.FinalStar;
import fr.ichigo556.lastday.network.PacketHandler;
import fr.ichigo556.lastday.network.PacketStartTimeChanger;
import ibxm.Player;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ItemsHandler {




    //Donne les coos de l'Ancient Observatory quand on clique droit avec l'Observatory Triggerer
    @SubscribeEvent
    public void onUseObservatoryTriggerer(PlayerInteractEvent.RightClickItem event) {

        if (event.getWorld().isRemote)
            return;

        if (event.getItemStack().getItem() != ModItem.OBSERVATORY_TRIGGERER)
            return;

        WorldServer overworld = event.getEntityPlayer().getServer().getWorld(0);

        LastDayData overworldData = LastDayData.get(overworld);
        LastDayData currentWorldData = LastDayData.get(event.getWorld());

        if (overworldData.observatoryPos == null) {
            event.getEntityPlayer().sendMessage(
                    new TextComponentString(LastDayText.getText(6))
            );
            return;
        }

        BlockPos pos = overworldData.observatoryPos;

        event.getEntityPlayer().sendMessage(
                new TextComponentString(LastDayText.forgottenCoordinatesRecovered(pos.getX(), pos.getZ()))
        );

        int x = overworldData.observatoryPos.getX()+16;
        int z = overworldData.observatoryPos.getZ()+18;
        int y = -1;
        for(int i = 0; i<256; i++){
            BlockPos checkPos = new BlockPos(x,i,z);
            if (event.getWorld().getBlockState(checkPos).getBlock() == ModBlocks.LOCALISATOR) {
                y = i;
                break;
            }
        }
        if (y == -1) {
            return;
        }

        BlockPos localisatorPos = new BlockPos(x,y,z);
        //Trouver la pos du localisator
        event.getWorld().setBlockState(
                localisatorPos,
                event.getWorld().getBlockState(localisatorPos)
                        .withProperty(BlockLocalisator.ACTIVATED, true)
        );

        currentWorldData.activatedLocalisator = localisatorPos;
        currentWorldData.localisatorDeactivateTick = event.getWorld().getTotalWorldTime() + 100;
        currentWorldData.markDirty();









        if (event.getEntityPlayer().dimension != LastDay.DIM_ID)
            return;

        BlockPos eternalPlacePos = overworldData.eternalPlacePos;

        if (eternalPlacePos == null) {
            event.getEntityPlayer().sendMessage(
                    new TextComponentString(
                            TextFormatting.RED +
                                    LastDayText.getText(7)
                    )
            );
            return;
        }

        event.getEntityPlayer().sendMessage(
                new TextComponentString(LastDayText.unknowCoordinatesRecovered(eternalPlacePos.getX(), eternalPlacePos.getZ()))
        );

        // boucle vit sur l'instance LastDay, pas Overworld
        LastDayData lastDayData = LastDayData.get(event.getWorld());
        int boucle = lastDayData.boucle;

        int x2;
        int z2;

        if (boucle == 0 || boucle == 5) {
            x2 = eternalPlacePos.getX() + 11 /* offset X structure taille A */;
            z2 = eternalPlacePos.getZ() + 10/* offset Z structure taille A */;
        } else {
            x2 = eternalPlacePos.getX() + 27 /* offset X structure taille B */;
            z2 = eternalPlacePos.getZ() + 15 /* offset Z structure taille B */;
        }

        int y2 = -1;
        for (int i = 0; i < 256; i++) {
            BlockPos checkPos = new BlockPos(x2, i, z2);
            if (event.getWorld().getBlockState(checkPos).getBlock() == ModBlocks.LOCALISATOR) {
                y2 = i;
                break;
            }
        }

        if (y2 == -1) {
            return;
        }

        BlockPos localisatorEternalPlacePos = new BlockPos(x2, y2, z2);

        event.getWorld().setBlockState(
                localisatorEternalPlacePos,
                event.getWorld().getBlockState(localisatorEternalPlacePos)
                        .withProperty(BlockLocalisator.ACTIVATED, true)
        );

        currentWorldData.activatedLocalisator = localisatorEternalPlacePos;
        currentWorldData.localisatorDeactivateTick = event.getWorld().getTotalWorldTime() + 100;
        currentWorldData.markDirty();
    }








    //Activer l'animation de tp, puis tp le joueur vers LastDay (ou l'overworld)
    @SubscribeEvent
    public void onRightClickTimeChanger(PlayerInteractEvent.RightClickBlock event){

        if(event.getHand() != EnumHand.MAIN_HAND)
            return;

        if(event.getWorld().isRemote)
            return;

        if(event.getWorld().getBlockState(event.getPos()).getBlock() != ModBlocks.TIME_CHANGER)
            return;

        // L'étoile finale est gérée par SupernovaHandler
        if (FinalStar.is(event.getItemStack()))
            return;

        // Le joueur doit tenir l'Observatory Triggerer
        if(event.getItemStack().getItem() != ModItem.OBSERVATORY_TRIGGERER){
            event.getEntityPlayer().sendMessage(new TextComponentString(LastDayText.getText(8)));
            return;
        }


        EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();

        WorldServer lastDay =
                player.getServer().getWorld(LastDay.DIM_ID);

        LastDayData data =
                LastDayData.get(lastDay);

        if(player.dimension == 0) {

            if(data.lastDayEnded) {

                player.sendMessage(new TextComponentString(
                        TextFormatting.RED +
                                LastDayText.getText(9)
                ));

                event.setCanceled(true);
                return;
            }

            PacketHandler.INSTANCE.sendTo(
                    new PacketStartTimeChanger(),
                    player);

            event.setCanceled(true);
        }
        else {

            player.changeDimension(
                    0,
                    new TeleporterSimple(player.getServer().getWorld(0))
            );

            player.sendMessage(new TextComponentString(
                    TextFormatting.GRAY +
                            LastDayText.getText(10)
            ));
        }
    }







    @SubscribeEvent
    public void onUseTimeReseter(PlayerInteractEvent.RightClickBlock event) {

        if(event.getHand() != EnumHand.MAIN_HAND)
            return;

        if(event.getWorld().isRemote)
            return;

        if(event.getWorld().getBlockState(event.getPos()).getBlock() != ModBlocks.TIME_CHANGER)
            return;

        if(event.getItemStack().getItem() != ModItem.TIME_RESETER)
            return;

        WorldServer lastDay =
                ((EntityPlayerMP) event.getEntityPlayer())
                        .getServer()
                        .getWorld(LastDay.DIM_ID);

        LastDayData data = LastDayData.get(lastDay);

        if(!data.lastDayEnded) {

            event.getEntityPlayer().sendMessage(new TextComponentString(
                    TextFormatting.RED +
                            LastDayText.getText(11)
            ));

            event.setCanceled(true);
            return;
        }
        if(data.trial5Won){

            EntityPlayer player = event.getEntityPlayer();

            player.sendMessage(new TextComponentString(LastDayText.silentForever()));

            // L'étoile n'est donnée qu'une seule fois
            if (!data.finalStarGiven) {
                data.finalStarGiven = true;
                data.markDirty();

                player.sendMessage(new TextComponentString(LastDayText.lastThingToSee()));

                ItemStack star = FinalStar.create();
                if (!player.addItemStackToInventory(star)) {
                    player.dropItem(star, false);
                }
            }

            event.setCanceled(true);
            return;
        }

        data.time = 0;
        data.lastDayEnded = false;
        data.finalMusicPlayed = false;
        data.twoMinutesWarningPlayed = false;
        data.endSkipOffered = false;

        if (data.trial5Failed) {
            // Retry : la boucle reste à 5, on efface juste l'échec précédent
            data.trial5Failed = false;
        } else {
            data.boucle++;
        }

        data.markDirty();

        // eternalPlaceGenerated vit sur l'instance Overworld, pas LastDay
        WorldServer overworld = event.getEntityPlayer().getServer().getWorld(0);
        LastDayData overworldData = LastDayData.get(overworld);
        overworldData.eternalPlaceGenerated = false;
        overworldData.trial3Solved = false;
        overworldData.markDirty();

        event.getEntityPlayer().sendMessage(new TextComponentString(
                TextFormatting.GREEN + LastDayText.getText(12)));

        event.setCanceled(true);
    }




    @SubscribeEvent
    public void onUseTimeSkipper(PlayerInteractEvent.RightClickItem event) {

        if(event.getHand() != EnumHand.MAIN_HAND)
            return;

        if(event.getWorld().isRemote)
            return;

        if(event.getItemStack().getItem() != ModItem.TIME_SKIPPER)
            return;

        EntityPlayer player = event.getEntityPlayer();

        if(player.dimension != LastDay.DIM_ID) {
            player.sendMessage(new TextComponentString(
                    TextFormatting.RED + LastDayText.getText(13)));
            return;
        }

        LastDayData data = LastDayData.get(event.getWorld());

        if(data.lastDayEnded) {
            player.sendMessage(new TextComponentString(
                    TextFormatting.RED + LastDayText.getText(14)));
            return;
        }

        // Boucle 5 : jusqu'à l'apparition du boss. Sinon : jusqu'à la dernière minute.
        int target = (data.boucle == 5) ? 21840 : 22200;

        if(data.time >= target) {
            player.sendMessage(new TextComponentString(
                    TextFormatting.GRAY + LastDayText.getText(15)));
            return;
        }

        data.time = target;

        if (data.boucle == 5) {
            player.sendMessage(new TextComponentString(
                    TextFormatting.RED + LastDayText.getText(16)));
        } else {
            player.sendMessage(new TextComponentString(
                    TextFormatting.GOLD + LastDayText.getText(17)));
            player.world.playSound(
                    null,
                    player.getPosition(),
                    SoundEvents.ENTITY_WITHER_SPAWN,
                    SoundCategory.PLAYERS,
                    2.5F,
                    1.0F
            );
        }

        // Boucles 1 à 4 : on propose de sauter la fin des temps
        if (data.boucle >= 1 && data.boucle <= 4) {
            data.endSkipOffered = true;
            for (EntityPlayerMP p : player.getServer().getPlayerList().getPlayers()) {
                if (p.dimension == LastDay.DIM_ID) {
                    p.sendMessage(LastDayText.endSkipPrompt());
                }
            }
        }

        data.markDirty();
        event.getItemStack().shrink(1);

        //Dont de la stone a la fin de l'épreuve
        if(data.boucle==0 || data.boucle==5) return;
        player.addItemStackToInventory(TrialZoneHandler.getStone(data.boucle));
    }





}

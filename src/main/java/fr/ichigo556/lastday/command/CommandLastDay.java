package fr.ichigo556.lastday.command;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.LastDayText;
import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.entity.LastEntity;
import fr.ichigo556.lastday.handlers.EventHandler.SupernovaHandler;
import fr.ichigo556.lastday.item.FinalStar;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandLastDay extends CommandBase {

    @Override
    public String getName() {
        return "lastday";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "lastday <setLastDayTime|setLoop|supernova|getFinalStar>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2; // OP uniquement
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {

        if (args.length == 0) {
            sender.sendMessage(new TextComponentString(LastDayText.commandUsage()));
            return;
        }

        // Les données de boucle vivent sur le monde LastDay, pas sur celui de l'exécutant
        WorldServer lastDay = server.getWorld(LastDay.DIM_ID);
        LastDayData data = LastDayData.get(lastDay);

        switch (args[0]) {

            case "setLastDayTime": {
                if (args.length < 2) {
                    sender.sendMessage(new TextComponentString(LastDayText.commandUsageTime()));
                    return;
                }
                int time = parseInt(args[1], 0, 23999);

                data.time = time;
                data.lastDayEnded = false;
                // Évite de rater (ou de rejouer) l'alerte et la musique selon le tick choisi
                data.twoMinutesWarningPlayed = time >= 21600;
                data.finalMusicPlayed = time >= 22300;
                data.markDirty();

                sender.sendMessage(new TextComponentString(LastDayText.commandTimeSet(time)));
                break;
            }

            case "setLoop": {
                if (args.length < 2) {
                    sender.sendMessage(new TextComponentString(LastDayText.commandUsageLoop()));
                    return;
                }
                int loop = parseInt(args[1], 0, 5);

                applyLoop(server, lastDay, data, loop);

                sender.sendMessage(new TextComponentString(LastDayText.commandLoopSet(loop)));
                break;
            }

            case "supernova": {
                EntityPlayerMP player = getCommandSenderAsPlayer(sender);
                if (!SupernovaHandler.INSTANCE.begin(player)) {
                    sender.sendMessage(new TextComponentString(LastDayText.commandSupernovaBusy()));
                }
                break;
            }

            case "getFinalStar":{
                EntityPlayerMP player = getCommandSenderAsPlayer(sender);
                ItemStack star = FinalStar.create();
                if (!player.addItemStackToInventory(star)) {
                    player.dropItem(star, false);
                }
                break;
            }

            default:
                sender.sendMessage(new TextComponentString(LastDayText.commandUnknown()));
        }
    }

    private void applyLoop(MinecraftServer server, WorldServer lastDay, LastDayData data, int loop) {

        data.boucle = loop;

        // État du combat / des épreuves de la boucle précédente
        data.trial5Failed = false;
        data.trial5Won = false;
        data.bossActive = false;
        data.endSkipOffered = false;
        data.finalStarGiven = false;

        // Retire les effets des joueurs qui étaient dans une zone d'épreuve
        for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
            if (data.playersInTrial1.remove(p.getUniqueID())) {
                p.removePotionEffect(MobEffects.SPEED);
                p.removePotionEffect(MobEffects.NIGHT_VISION);
            }
            if (data.playersInTrial2.remove(p.getUniqueID())) {
                p.removePotionEffect(MobEffects.BLINDNESS);
                p.removePotionEffect(MobEffects.SLOWNESS);
            }
        }
        data.playersInTrial1.clear();
        data.playersInTrial2.clear();
        data.markDirty();

        for (LastEntity boss : lastDay.getEntities(LastEntity.class, e -> true)) {
            boss.setDead();
        }

        // Structure : reconstruite par StructuresHandler avec la nouvelle boucle
        LastDayData overworldData = LastDayData.get(server.getWorld(0));
        overworldData.eternalPlaceGenerated = false;
        overworldData.trial3Solved = false;
        overworldData.markDirty();
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender,
                                          String[] args, @Nullable BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "setLastDayTime", "setLoop", "supernova", "getFinalStar");
        }
        return Collections.emptyList();
    }
}
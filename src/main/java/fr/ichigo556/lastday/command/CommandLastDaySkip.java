package fr.ichigo556.lastday.command;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.LastDayText;
import fr.ichigo556.lastday.data.LastDayData;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandLastDaySkip extends CommandBase {

    @Override
    public String getName() {
        return "lastdayskip";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "lastdayskip <yes|no>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0; // cliquable par tous les joueurs
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {

        if (args.length != 1)
            throw new WrongUsageException(getUsage(sender));

        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        LastDayData data = LastDayData.get(server.getWorld(LastDay.DIM_ID));

        if (player.dimension != LastDay.DIM_ID || !data.endSkipOffered || data.lastDayEnded) {
            player.sendMessage(new TextComponentString(LastDayText.endSkipNothing()));
            return;
        }

        switch (args[0]) {

            case "yes":
                data.endSkipOffered = false;
                // Pas d'alerte ni de musique : on saute directement à la fin
                data.twoMinutesWarningPlayed = true;
                data.finalMusicPlayed = true;
                data.time = 23999; // CheckHandler termine le cycle au tick suivant
                data.markDirty();
                for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
                    if (p.dimension == LastDay.DIM_ID)
                        p.sendMessage(new TextComponentString(LastDayText.endSkipAccepted()));
                }
                break;

            case "no":
                data.endSkipOffered = false;
                data.markDirty();
                player.sendMessage(new TextComponentString(LastDayText.endSkipDeclined()));
                break;

            default:
                throw new WrongUsageException(getUsage(sender));
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender,
                                          String[] args, @Nullable BlockPos pos) {
        if (args.length == 1)
            return getListOfStringsMatchingLastWord(args, "yes", "no");
        return Collections.emptyList();
    }
}
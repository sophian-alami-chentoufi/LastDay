package fr.ichigo556.lastday.command;

import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.structures.EternalPlaceGenerator;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.Collections;
import java.util.List;

public class CommandLastDay extends CommandBase {
    public CommandLastDay() {}

    @Override
    public String getName() {
        return "lastday";
    }

    @Override
    public String getUsage(ICommandSender iCommandSender) {
        return "lastday <setLastDayTime|setLoop>";
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) {

        if(args.length == 0){
            sender.sendMessage(new TextComponentString("Usage: /lastday <setLastDayTime|setLoop>"));
            return;
        }

        World world = sender.getEntityWorld();
        LastDayData data = LastDayData.get(world);

        switch (args[0]) {

            case "setLastDayTime":
                if(args.length < 2){
                    sender.sendMessage(new TextComponentString("Usage: /lastday setLastDayTime <number> between 0 - 23999"));
                    return;
                }
                int newValue = Integer.parseInt(args[1]);
                if(newValue < 0 || newValue > 23999){
                    sender.sendMessage(new TextComponentString(TextFormatting.RED+"Error: The value must to be between 0 - 23999"));
                    return;
                }
                data.time = newValue;
                data.markDirty();
                sender.sendMessage(new TextComponentString("LastDay time was set to "+ newValue));
                break;


            case "setLoop":
                if(args.length < 2){
                    sender.sendMessage(new TextComponentString("Usage: /lastday setLoop <number> between 0 - 5"));
                    sender.sendMessage(new TextComponentString("WARNING : This command does not modify the structures."));
                    return;
                }
                int newLoop = Integer.parseInt(args[1]);
                if(newLoop < 0 || newLoop > 5){
                    sender.sendMessage(new TextComponentString(TextFormatting.RED+"Error: The value must to be between 0 - 5"));
                    return;
                }
                data.boucle = newLoop;
                data.markDirty();
                sender.sendMessage(new TextComponentString("LastDay loop was set to "+ newLoop));
                break;


            default:
                sender.sendMessage(new TextComponentString("Unknown argument."));
        }

        data.markDirty();
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server,
                                          ICommandSender sender,
                                          String[] args,
                                          BlockPos pos) {

        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "setLastDayTime", "setLoop");
        }

        return Collections.emptyList();
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2; //OP uniquement
    }

}


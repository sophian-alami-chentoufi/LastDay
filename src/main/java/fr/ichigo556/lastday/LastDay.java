package fr.ichigo556.lastday;

import fr.ichigo556.lastday.command.CommandLastDay;
import fr.ichigo556.lastday.dimension.ModDimensions;
import fr.ichigo556.lastday.entity.EntityRegisters;
import fr.ichigo556.lastday.handlers.EventHandler.ClientEventHandler;
import fr.ichigo556.lastday.handlers.EventHandler.EventHandlerLastDay;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import org.apache.logging.log4j.Logger;

@Mod(modid = LastDay.MODID, name = LastDay.NAME, version = LastDay.VERSION)
public class LastDay
{
    public static final String MODID = "lastday";
    public static final String NAME = "LastDay";
    public static final String VERSION = "1.0";
    public static final int DIM_ID = 8;

    @SidedProxy(
            clientSide = "fr.ichigo556.lastday.client.ClientProxy",
            serverSide = "fr.ichigo556.lastday.CommonProxy")
    public static CommonProxy proxy;

    @Mod.Instance
    public static LastDay instance;
    public static Logger logger;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event)
    {
        logger = event.getModLog();
        if (event.getSide().isClient()) {
            proxy.registerEntityRenders();
        }
    }

    //Handler pour gérer les commandes
    @EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandLastDay());
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        EventHandlerLastDay.register();
        if(event.getSide().isClient()) {
            ClientEventHandler.register();
        }
        ModDimensions.registerDimensions();
        EntityRegisters.register();
        proxy.registerMessages();
    }
}
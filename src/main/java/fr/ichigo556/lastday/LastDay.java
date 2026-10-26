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
import fr.ichigo556.lastday.command.CommandLastDaySkip;

@Mod(modid = LastDay.MODID, name = LastDay.NAME, version = LastDay.VERSION)
public class LastDay
{
    public static final String MODID = "lastday";
    public static final String NAME = "LastDay";
    public static final String VERSION = "1.0";
    public static final int DIM_ID = 8;
    public static final int SPACE_DIM_ID = 9;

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
        event.registerServerCommand(new CommandLastDaySkip());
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

/*
private static final SpaceSkyRenderer.Body[] PLANETS = {
            new SpaceSkyRenderer.Body("neptun", 72F, -6F, 4F),     // plus proche du soleil que nous : petite
            new SpaceSkyRenderer.Body("pluto", 200F, -4F, 25F),     // à notre distance du soleil : grande
            new SpaceSkyRenderer.Body("eris", 50F, 40F, 20F)       // à notre distance du soleil : grande
    };
 */
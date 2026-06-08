/*
Handlers :
- 1/2 que tous les mobs qui pop exposé a la surface (canSeeSky()) soit mise en feu
- Parcticule de cendre dans l'air (meme particule généré que quand on éteint un feu ou quand on transforme de la lave en obsi
- Incendie aléatoire autour du joueur
- Eclaire aléatoire autour du joueur
- exploion aléatoire autour du joueur (si possible etre cumulé avec des météorites)
(- un effet de brume)
 */
package fr.ichigo556.lastday;

import fr.ichigo556.lastday.dimension.ModDimensions;
import fr.ichigo556.lastday.handlers.EventHandler.EventHandlerLastDay;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.Logger;

@Mod(modid = LastDay.MODID, name = LastDay.NAME, version = LastDay.VERSION)
public class LastDay
{
    public static final String MODID = "lastday";
    public static final String NAME = "LastDay";
    public static final String VERSION = "1.0";
    public static final int DIM_ID = 8;

    private static Logger logger;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event)
    {
        logger = event.getModLog();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        EventHandlerLastDay.register();
        ModDimensions.registerDimensions();
    }
}
package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDayText;
import fr.ichigo556.lastday.init.ModItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class TimeControllerHandler {

    /**
     * Temps du monde avant le tick actuel.
     * Utilisé pour maintenir le temps immobile en mode FREEZE.
     */
    private long frozenWorldTime = -1;

    @SubscribeEvent
    public void onUseTimeController(PlayerInteractEvent.RightClickItem event) {

        if (event.getWorld().isRemote)
            return;

        if (event.getItemStack().getItem() != ModItem.TIME_CONTROLLER)
            return;

        EntityPlayer player = event.getEntityPlayer();

        /*
         * Si on est déjà dans un mode spécial,
         * le clic suivant revient TOUJOURS en NORMAL.
         *
         * Peu importe :
         * - si le joueur bouge
         * - s'il sneake
         * - s'il reste immobile
         */
        if (TimeControlState.mode != TimeControlState.MODE_NORMAL) {

            TimeControlState.mode = TimeControlState.MODE_NORMAL;
            frozenWorldTime = -1;

            player.sendMessage(new TextComponentString(
                    TextFormatting.GOLD + LastDayText.getText(19)
            ));

            return;
        }

        /*
         * On était en NORMAL.
         * Le clic va donc déterminer le nouveau mode.
         */

        // Sneak = ralentissement
        if (player.isSneaking()) {

            TimeControlState.mode = TimeControlState.MODE_SLOW;

            player.sendMessage(new TextComponentString(
                    TextFormatting.AQUA + LastDayText.getText(20)
            ));

        }

        // En mouvement = accélération
        else if (player.isSprinting()) {

            TimeControlState.mode = TimeControlState.MODE_FAST;

            player.sendMessage(new TextComponentString(
                    TextFormatting.YELLOW + LastDayText.getText(21)
            ));

        }

        // Immobile = arrêt
        else {
            TimeControlState.mode = TimeControlState.MODE_FROZEN;

            // On mémorise immédiatement le temps actuel
            frozenWorldTime = event.getWorld().getWorldTime();

            player.sendMessage(new TextComponentString(
                    TextFormatting.RED + LastDayText.getText(22)
            ));
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {

        if (event.phase != TickEvent.Phase.END)
            return;

        if (event.world.isRemote)
            return;

        switch (TimeControlState.mode) {

            case TimeControlState.MODE_FROZEN:

                /*
                 * Le monde Minecraft avance normalement son temps
                 * pendant le tick.
                 *
                 * On remet donc constamment le temps à la valeur
                 * mémorisée.
                 */
                if (frozenWorldTime == -1) {
                    frozenWorldTime = event.world.getWorldTime();
                }

                event.world.setWorldTime(frozenWorldTime);

                break;


            case TimeControlState.MODE_SLOW:

                /*
                 * Le temps normal avance de +1 par tick.
                 *
                 * Tous les 3 ticks, on retire 1 tick :
                 *
                 * 3 ticks normaux = +3
                 * compensation = -1
                 * résultat = +2
                 *
                 * Le temps passe donc à environ 2/3 de sa vitesse normale.
                 */
                if (event.world.getTotalWorldTime() % 3 == 0) {

                    long slowTime = event.world.getWorldTime();

                    event.world.setWorldTime(slowTime - 1);
                }

                break;


            case TimeControlState.MODE_FAST:

                /*
                 * Le monde avance déjà normalement de +1.
                 *
                 * On ajoute 10 ticks supplémentaires.
                 *
                 * Résultat :
                 * +1 normal +10 supplémentaires = +11 ticks/tick
                 */
                event.world.setWorldTime(
                        event.world.getWorldTime() + 10
                );

                break;


            case TimeControlState.MODE_NORMAL:

            default:

                /*
                 * Rien à faire.
                 * Minecraft gère normalement son temps.
                 */

                frozenWorldTime = -1;

                break;
        }
    }
}
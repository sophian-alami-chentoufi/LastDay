package fr.ichigo556.lastday.handlers.EventHandler;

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
                    TextFormatting.GOLD + "Time returns to normal."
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
                    TextFormatting.AQUA + "Time slows down..."
            ));

        }

        // En mouvement = accélération
        else if (player.isSprinting()
                || Math.abs(player.moveForward) > 0.01F
                || Math.abs(player.moveStrafing) > 0.01F) {

            TimeControlState.mode = TimeControlState.MODE_FAST;

            player.sendMessage(new TextComponentString(
                    TextFormatting.YELLOW + "Time accelerates..."
            ));
        }

        // Immobile = arrêt
        else {

            TimeControlState.mode = TimeControlState.MODE_FROZEN;

            // On mémorise immédiatement le temps actuel
            frozenWorldTime = event.getWorld().getWorldTime();

            player.sendMessage(new TextComponentString(
                    TextFormatting.RED + "Time freezes."
            ));
        }
    }

    
}
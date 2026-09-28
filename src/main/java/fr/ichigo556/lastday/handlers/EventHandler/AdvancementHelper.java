package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import net.minecraft.advancements.Advancement;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;

public class AdvancementHelper {

    public static final ResourceLocation ETERNAL_PLACE =
            new ResourceLocation(LastDay.MODID, "story/eternal_place");

    public static final ResourceLocation LAST_ENTITY =
            new ResourceLocation(LastDay.MODID, "story/last_entity");

    private static Advancement find(EntityPlayerMP player, ResourceLocation id) {
        MinecraftServer server = player.getServer();
        if (server == null)
            return null;
        return server.getAdvancementManager().getAdvancement(id);
    }

    public static boolean isDone(EntityPlayerMP player, ResourceLocation id) {
        Advancement adv = find(player, id);
        return adv == null || player.getAdvancements().getProgress(adv).isDone();
    }

    public static void grant(EntityPlayerMP player, ResourceLocation id) {
        Advancement adv = find(player, id);
        if (adv == null)
            return;
        // "trigger" = nom du critère défini dans les JSON
        player.getAdvancements().grantCriterion(adv, "trigger");
    }
}
package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.LastDayText;
import fr.ichigo556.lastday.SupernovaTimeline;
import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.dimension.ChunkGeneratorSpace;
import fr.ichigo556.lastday.init.ModBlocks;
import fr.ichigo556.lastday.item.FinalStar;
import fr.ichigo556.lastday.network.PacketHandler;
import fr.ichigo556.lastday.network.PacketStartTimeChanger;
import fr.ichigo556.lastday.network.PacketSupernova;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SupernovaHandler {

    public static SupernovaHandler INSTANCE;

    private enum Phase { IDLE, PRELUDE, SPACE }

    private static class Visitor {
        final int dimension;
        final double x, y, z;
        final float yaw, pitch;

        Visitor(EntityPlayerMP p) {
            this.dimension = p.dimension;
            this.x = p.posX;
            this.y = p.posY;
            this.z = p.posZ;
            this.yaw = p.rotationYaw;
            this.pitch = p.rotationPitch;
        }
    }

    private Phase phase = Phase.IDLE;
    private UUID viewer = null;
    private Visitor origin = null;
    private int ticks = 0;

    // Joueurs envoyés dans l'espace : on les rend à leur point d'origine même après une reconnexion
    private final Map<UUID, Visitor> inSpace = new HashMap<>();

    // Volume global des bruitages du show (1.0 = maximum possible)
    private static final float SFX_VOLUME = 0.6F;

    // Envoi direct au joueur : ne dépend d'aucun tracking de dimension
    private void sfx(EntityPlayerMP p, SoundEvent sound, float volume, float pitch) {
        p.connection.sendPacket(new SPacketSoundEffect(
                sound, SoundCategory.AMBIENT, p.posX, p.posY, p.posZ,
                Math.min(1F, volume) * SFX_VOLUME, pitch));
    }

    public SupernovaHandler() {
        INSTANCE = this;
    }

    // ── Déclencheur : la Fading Star sur le Time Changer ─────────────────

    @SubscribeEvent
    public void onUseFinalStar(PlayerInteractEvent.RightClickBlock event) {

        if (event.getWorld().isRemote)
            return;

        if (event.getHand() != EnumHand.MAIN_HAND)
            return;

        if (event.getWorld().getBlockState(event.getPos()).getBlock() != ModBlocks.TIME_CHANGER)
            return;

        if (!FinalStar.is(event.getItemStack()))
            return;

        event.setCanceled(true);

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();
        MinecraftServer server = player.getServer();

        if (player.dimension != 0 || phase != Phase.IDLE)
            return;

        if (!LastDayData.get(server.getWorld(LastDay.DIM_ID)).trial5Won)
            return;

        if (!player.isCreative())
            event.getItemStack().shrink(1);

        origin = new Visitor(player);
        viewer = player.getUniqueID();
        ticks = 0;
        phase = Phase.PRELUDE;

        // Même animation que le Time Changer, en version "finale"
        PacketHandler.INSTANCE.sendTo(new PacketStartTimeChanger(true), player);
    }

    /** Pour la commande /lastday supernova : saute le prélude. */
    public boolean begin(EntityPlayerMP player) {

        if (phase != Phase.IDLE || player.dimension == LastDay.SPACE_DIM_ID)
            return false;

        origin = new Visitor(player);
        viewer = player.getUniqueID();
        enterSpace(player);
        return true;
    }

    // ── Déroulé ──────────────────────────────────────────────────────────

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {

        if (event.phase != TickEvent.Phase.END || phase == Phase.IDLE)
            return;

        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        EntityPlayerMP player = server.getPlayerList().getPlayerByUUID(viewer);

        if (player == null || !player.isEntityAlive()) {
            abort(player);
            return;
        }

        ticks++;

        if (phase == Phase.PRELUDE) {
            if (ticks >= SupernovaTimeline.PRELUDE_TOTAL)
                enterSpace(player);
            return;
        }

        // Phase SPACE
        if (player.dimension != LastDay.SPACE_DIM_ID) {
            abort(player);
            return;
        }

        int t = ticks - SupernovaTimeline.START_DELAY; // temps depuis le début de la musique

        // La musique et l'animation démarrent ensemble, côté client
        if (t == 0) {
            PacketHandler.INSTANCE.sendTo(new PacketSupernova(), player);
            // 🔊 À remplacer par ton propre son
            sfx(player, SoundEvents.ENTITY_ENDERDRAGON_GROWL, 1.0F, 0.5F);
        }

        // 🔊 Grondements pendant le gonflement
        if (t > SupernovaTimeline.SWELL_START && t < SupernovaTimeline.COLLAPSE_START
                && (t - SupernovaTimeline.SWELL_START) % 60 == 0) {
            sfx(player, SoundEvents.ENTITY_GENERIC_EXPLODE, 0.7F, 0.5F);
        }

        // 🔊 Début de l'effondrement
        if (t == SupernovaTimeline.COLLAPSE_START) {
            sfx(player, SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, 1.0F, 0.5F);
        }

        // 🔊 La supernova bleue
        if (t == SupernovaTimeline.BLAST_START) {
            sfx(player, SoundEvents.ENTITY_GENERIC_EXPLODE, 1.0F, 0.4F);
            sfx(player, SoundEvents.ENTITY_LIGHTNING_THUNDER, 1.0F, 0.5F);
        }
        if (t == SupernovaTimeline.BLAST_START + 10) {
            sfx(player, SoundEvents.ENTITY_WITHER_DEATH, 0.8F, 0.6F);
        }

        if (t >= SupernovaTimeline.TOTAL)
            leaveSpace(player, server);
    }

    private void enterSpace(EntityPlayerMP player) {

        MinecraftServer server = player.getServer();

        inSpace.put(player.getUniqueID(), origin);

        // yaw 90 = plein ouest, face au soleil ; pitch -10 = légèrement vers le haut
        teleport(player, server.getWorld(LastDay.SPACE_DIM_ID), LastDay.SPACE_DIM_ID,
                ChunkGeneratorSpace.SPAWN_X, ChunkGeneratorSpace.SPAWN_Y, ChunkGeneratorSpace.SPAWN_Z,
                90.0F, -10.0F);

        player.sendMessage(new TextComponentString(LastDayText.supernovaAfter()));

        phase = Phase.SPACE;
        ticks = 0;
    }

    private void leaveSpace(EntityPlayerMP player, MinecraftServer server) {

        Visitor v = inSpace.remove(player.getUniqueID());
        if (v == null)
            v = origin;

        if (v != null) {
            teleport(player, server.getWorld(v.dimension), v.dimension,
                    v.x, v.y, v.z, v.yaw, v.pitch);
        }

        reset();
    }

    private void abort(@Nullable EntityPlayerMP player) {
        // Mort ou départ pendant le show : on oublie l'aller-retour si le joueur n'est plus dans l'espace
        if (player != null && player.dimension != LastDay.SPACE_DIM_ID)
            inSpace.remove(player.getUniqueID());
        reset();
    }

    private void reset() {
        phase = Phase.IDLE;
        viewer = null;
        origin = null;
        ticks = 0;
    }

    private void teleport(EntityPlayerMP player, WorldServer target, int dimension,
                          double x, double y, double z, float yaw, float pitch) {

        player.changeDimension(dimension, new TeleporterFixed(target, x, y, z, yaw, pitch));
        player.connection.setPlayerLocation(x, y, z, yaw, pitch);
        player.fallDistance = 0F;
    }

    // ── Sécurités ────────────────────────────────────────────────────────

    // Reconnexion dans l'espace : on ne laisse personne bloqué dans la cage
    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {

        if (event.player.world.isRemote)
            return;

        if (event.player.dimension != LastDay.SPACE_DIM_ID)
            return;

        UUID uuid = event.player.getUniqueID();

        if (phase == Phase.SPACE && uuid.equals(viewer))
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.player;
        MinecraftServer server = player.getServer();

        server.addScheduledTask(() -> {
            Visitor v = inSpace.remove(uuid);
            if (v != null) {
                teleport(player, server.getWorld(v.dimension), v.dimension,
                        v.x, v.y, v.z, v.yaw, v.pitch);
            } else {
                WorldServer overworld = server.getWorld(0);
                BlockPos spawn = overworld.getTopSolidOrLiquidBlock(overworld.getSpawnPoint());
                teleport(player, overworld, 0,
                        spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5,
                        player.rotationYaw, 0F);
            }
        });
    }

    // La cage est en barrier : on empêche de la casser (créatif)
    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        if (!event.getWorld().isRemote
                && event.getWorld().provider.getDimension() == LastDay.SPACE_DIM_ID) {
            event.setCanceled(true);
        }
    }
}
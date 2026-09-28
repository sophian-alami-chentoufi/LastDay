package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.entity.LastEntity;
import fr.ichigo556.lastday.init.ModItem;
import fr.ichigo556.lastday.network.PacketHandler;
import fr.ichigo556.lastday.network.PacketPlayBossMusic;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BossHandler {

    public static BossHandler INSTANCE;

    private static final int SPAWN_TICK = 21840;
    private static final int SPAWN_RADIUS = 25;

    private static final int SPAWN_SEQUENCE_DURATION = 60;
    private static final int DEATH_SEQUENCE_DURATION = 100;
    private static final int EXPLOSION_INTERVAL = 5;

    private boolean spawnSequenceActive = false;
    private int spawnTicksLeft = 0;

    private boolean deathSequenceActive = false;
    private int deathTicksLeft = 0;
    private LastEntity dyingBoss = null;
    private double deathX, deathY, deathZ;

    private final Map<UUID, BlockPos> pendingBossRespawn = new HashMap<>();

    public BossHandler() {
        INSTANCE = this;
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {

        if (event.phase != TickEvent.Phase.END)
            return;

        if (event.world.isRemote)
            return;

        if (event.world.provider.getDimension() != LastDay.DIM_ID)
            return;

        WorldServer world = (WorldServer) event.world;
        LastDayData data = LastDayData.get(world);

        if (deathSequenceActive) {
            advanceDeathSequence(world, data);
            return;
        }

        if (spawnSequenceActive) {
            advanceSpawnSequence(world, data);
            return;
        }

        if (data.bossActive)
            return;

        if (data.boucle != 5)
            return;

        if (data.trial5Failed || data.trial5Won)
            return;

        if (data.time < SPAWN_TICK)
            return;

        List<EntityPlayerMP> playersHere = getPlayersInLastDay(world);
        boolean stonesOk = !playersHere.isEmpty() && allPlayersHaveStones(playersHere);
        boolean someoneClose = false;

        for (EntityPlayerMP player : playersHere) {
            double dx = player.posX;
            double dz = player.posZ;
            if (dx * dx + dz * dz <= SPAWN_RADIUS * SPAWN_RADIUS) {
                someoneClose = true;
                break;
            }
        }

        if (stonesOk && someoneClose) {
            spawnSequenceActive = true;
            spawnTicksLeft = SPAWN_SEQUENCE_DURATION;
        } else {
            data.trial5Failed = true;
            data.markDirty();
        }
    }

    private List<EntityPlayerMP> getPlayersInLastDay(WorldServer world) {
        List<EntityPlayerMP> playersHere = new ArrayList<>();
        for (EntityPlayerMP player : world.getMinecraftServer().getPlayerList().getPlayers()) {
            if (player.dimension == LastDay.DIM_ID) {
                playersHere.add(player);
            }
        }
        return playersHere;
    }

    private boolean allPlayersHaveStones(List<EntityPlayerMP> players) {
        for (EntityPlayerMP player : players) {
            if (!player.inventory.hasItemStack(new ItemStack(ModItem.ACCELERATION_STONE))) return false;
            if (!player.inventory.hasItemStack(new ItemStack(ModItem.SLOW_DOWN_STONE))) return false;
            if (!player.inventory.hasItemStack(new ItemStack(ModItem.STOP_STONE))) return false;
            if (!player.inventory.hasItemStack(new ItemStack(ModItem.SPACE_STONE))) return false;
        }
        return true;
    }

    private void advanceSpawnSequence(WorldServer world, LastDayData data) {

        if (spawnTicksLeft % EXPLOSION_INTERVAL == 0) {
            spawnExplosionFx(world, 0, 0, 8);
        }

        spawnTicksLeft--;

        if (spawnTicksLeft <= 0) {
            spawnSequenceActive = false;
            spawnBoss(world, data);
        }
    }

    private void spawnBoss(WorldServer world, LastDayData data) {

        BlockPos spawnPos = world.getTopSolidOrLiquidBlock(new BlockPos(0, 0, 0));

        LastEntity boss = new LastEntity(world);
        boss.setPosition(spawnPos.getX() + 0.5, spawnPos.getY() + 3, spawnPos.getZ() + 0.5);
        world.spawnEntity(boss);

        data.bossActive = true;
        data.markDirty();

        for (EntityPlayerMP player : getPlayersInLastDay(world)) {
            PacketHandler.INSTANCE.sendTo(new PacketPlayBossMusic(), player);
            AdvancementHelper.grant(player, AdvancementHelper.LAST_ENTITY);
        }
    }

    private void spawnExplosionFx(WorldServer world, double centerX, double centerZ, int spread) {
        double x = centerX + (world.rand.nextDouble() - 0.5) * spread * 2;
        double z = centerZ + (world.rand.nextDouble() - 0.5) * spread * 2;
        BlockPos ground = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));

        world.playSound(
                null,
                x, ground.getY(), z,
                SoundEvents.ENTITY_GENERIC_EXPLODE,
                SoundCategory.HOSTILE,
                3.0F, 1.0F
        );

        world.spawnParticle(
                EnumParticleTypes.EXPLOSION_HUGE,
                x, ground.getY() + 1, z,
                1, 0.0, 0.0, 0.0, 0.0
        );
    }

    public void beginDeathSequence(WorldServer world, LastDayData data) {

        if (deathSequenceActive)
            return;

        List<LastEntity> found = world.getEntities(LastEntity.class, e -> true);
        dyingBoss = found.isEmpty() ? null : found.get(0);

        if (dyingBoss != null) {
            dyingBoss.setDying();
            deathX = dyingBoss.posX;
            deathY = dyingBoss.posY;
            deathZ = dyingBoss.posZ;
        } else {
            BlockPos fallback = world.getTopSolidOrLiquidBlock(new BlockPos(0, 0, 0));
            deathX = 0;
            deathY = fallback.getY();
            deathZ = 0;
        }

        deathSequenceActive = true;
        deathTicksLeft = DEATH_SEQUENCE_DURATION;
    }

    private void advanceDeathSequence(WorldServer world, LastDayData data) {

        if (dyingBoss != null) {
            deathX = dyingBoss.posX;
            deathY = dyingBoss.posY;
            deathZ = dyingBoss.posZ;
        }

        if (deathTicksLeft % EXPLOSION_INTERVAL == 0) {
            spawnExplosionFx(world, deathX, deathZ, 4);
            spawnWhiteParticles(world, deathX, deathY, deathZ);
        }

        deathTicksLeft--;

        if (deathTicksLeft <= 0) {

            if (dyingBoss != null) {
                dyingBoss.setDead();
                dyingBoss = null;
            }

            deathSequenceActive = false;
            finishDeathSequence(world, data);
        }
    }

    private void finishDeathSequence(WorldServer world, LastDayData data) {

        data.bossActive = false;
        data.trial5Won = true;
        data.markDirty();

        WorldServer overworld = world.getMinecraftServer().getWorld(0);

        for (EntityPlayerMP player : getPlayersInLastDay(world)) {
            player.changeDimension(0, new TeleporterSimple(overworld));

            ItemStack controller = new ItemStack(ModItem.TIME_CONTROLLER);
            if (!player.inventory.hasItemStack(controller)) {
                player.addItemStackToInventory(controller);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerDeath(LivingDeathEvent event) {

        if (!(event.getEntityLiving() instanceof EntityPlayerMP))
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving();

        if (player.world.isRemote)
            return;

        if (player.dimension != LastDay.DIM_ID)
            return;

        LastDayData data = LastDayData.get(player.world);
        if (!data.bossActive)
            return;

        pendingBossRespawn.put(player.getUniqueID(), player.getPosition());
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {

        if (event.player.world.isRemote)
            return;

        UUID uuid = event.player.getUniqueID();
        BlockPos pos = pendingBossRespawn.remove(uuid);

        if (pos == null)
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.player;

        for (LastEntity boss : player.getServer().getWorld(LastDay.DIM_ID).getEntities(LastEntity.class, e -> true)) {
            boss.removeFromBossBar(player);
        }

        player.changeDimension(LastDay.DIM_ID,
                new TeleporterSimple(player.getServer().getWorld(LastDay.DIM_ID)));
        player.connection.setPlayerLocation(
                pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                player.rotationYaw, player.rotationPitch);
    }

    private void spawnWhiteParticles(WorldServer world, double x, double y, double z) {
        world.spawnParticle(
                EnumParticleTypes.CLOUD,
                x, y + 1, z,
                25, 1.2, 1.2, 1.2, 0.05
        );
    }
}
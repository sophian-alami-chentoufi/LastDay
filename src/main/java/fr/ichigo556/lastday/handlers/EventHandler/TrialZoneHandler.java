package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.init.ModItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TrialZoneHandler {

    public static ItemStack getStone(int numBoucle){
        if(numBoucle==1) return new ItemStack(ModItem.ACCELERATION_STONE);
        if(numBoucle==2) return new ItemStack(ModItem.SLOW_DOWN_STONE);
        if(numBoucle==3) return new ItemStack(ModItem.STOP_STONE);
        return new ItemStack(ModItem.SPACE_STONE);
    }

    // Joueurs à téléporter à leur position de mort au prochain respawn (non persisté, éphémère)
    private final Map<UUID, BlockPos> pendingTrial3Respawn = new HashMap<>();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {

        if (event.phase != TickEvent.Phase.END)
            return;

        if (event.player.world.isRemote)
            return;

        if (event.player.dimension != LastDay.DIM_ID)
            return;

        processPendingTrial4Teleport((EntityPlayerMP) event.player);

        LastDayData lastDayData = LastDayData.get(event.player.world);
        int boucle = lastDayData.boucle;

        LastDayData overworldData = LastDayData.get(
                event.player.getServer().getWorld(0)
        );
        BlockPos eternalPlacePos = overworldData.eternalPlacePos;

        if (eternalPlacePos == null)
            return;

        switch (boucle) {
            case 1:
                handleTrial1(event.player, eternalPlacePos);
                break;
            case 2:
                handleTrial2(event.player, eternalPlacePos);
                break;
            case 4:
                handleTrial4((EntityPlayerMP) event.player, eternalPlacePos);
                break;
            default:
                break;
        }
    }







    // ── Épreuve 1 : Speed max ──────────────────────────────────
    private void handleTrial1(EntityPlayer player, BlockPos eternalPlacePos) {

        LastDayData data = LastDayData.get(player.world);

        AxisAlignedBB trialZone = new AxisAlignedBB(
                eternalPlacePos.getX() + 4,
                eternalPlacePos.getY(),
                eternalPlacePos.getZ() + 3,
                eternalPlacePos.getX() + 14,
                eternalPlacePos.getY() + 5,
                eternalPlacePos.getZ() + 22
        );

        UUID uuid = player.getUniqueID();
        boolean isInside = trialZone.contains(player.getPositionVector());
        boolean wasInside = data.playersInTrial1.contains(uuid);

        if (isInside && !wasInside) {
            data.playersInTrial1.add(uuid);
            data.markDirty();
            player.addPotionEffect(new PotionEffect(
                    MobEffects.SPEED,
                    Integer.MAX_VALUE,
                    99,
                    false,
                    false
            ));
            player.addPotionEffect(new PotionEffect(
                    MobEffects.NIGHT_VISION,
                    Integer.MAX_VALUE,
                    1,
                    false,
                    false
            ));
            player.world.playSound(
                    null,
                    player.getPosition(),
                    SoundEvents.BLOCK_BREWING_STAND_BREW,
                    SoundCategory.PLAYERS,
                    5.0F,
                    1.0F
            );
        }
        else if (!isInside && wasInside) {
            data.playersInTrial1.remove(uuid);
            data.markDirty();
            player.removePotionEffect(MobEffects.SPEED);
            player.removePotionEffect(MobEffects.NIGHT_VISION);
        }
    }











    // ── Épreuve 2 : Slowness + Blindness ──────────────────────────────────
    private void handleTrial2(EntityPlayer player, BlockPos eternalPlacePos) {

        LastDayData data = LastDayData.get(player.world);

        AxisAlignedBB trialZone = new AxisAlignedBB(
                eternalPlacePos.getX() + 4,
                eternalPlacePos.getY(),
                eternalPlacePos.getZ() + 3,
                eternalPlacePos.getX() + 14,
                eternalPlacePos.getY() + 5,
                eternalPlacePos.getZ() + 22
        );

        UUID uuid = player.getUniqueID();
        boolean isInside = trialZone.contains(player.getPositionVector());
        boolean wasInside = data.playersInTrial2.contains(uuid);

        if (isInside && !wasInside) {
            data.playersInTrial2.add(uuid);
            data.markDirty();
            player.addPotionEffect(new PotionEffect(
                    MobEffects.BLINDNESS,
                    Integer.MAX_VALUE,
                    0,
                    false,
                    false
            ));
            player.addPotionEffect(new PotionEffect(
                    MobEffects.SLOWNESS,
                    Integer.MAX_VALUE,
                    3,
                    false,
                    false
            ));

            player.world.playSound(
                    null,
                    player.getPosition(),
                    SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE,
                    SoundCategory.PLAYERS,
                    5.0F,
                    1.0F
            );
        }
        else if (!isInside && wasInside) {
            data.playersInTrial2.remove(uuid);
            data.markDirty();
            player.removePotionEffect(MobEffects.BLINDNESS);
            player.removePotionEffect(MobEffects.SLOWNESS);
        }
    }









    // ── Épreuve 3 : vérification à la mort ──────────────────────────────────

    @SubscribeEvent
    public void onPlayerDeath(LivingDeathEvent event) {

        if (!(event.getEntityLiving() instanceof EntityPlayerMP))
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving();

        if (player.world.isRemote)
            return;

        if (player.dimension != LastDay.DIM_ID)
            return;

        LastDayData lastDayData = LastDayData.get(player.world);

        if (lastDayData.boucle != 3)
            return;

        LastDayData overworldData = LastDayData.get(player.getServer().getWorld(0));
        BlockPos eternalPlacePos = overworldData.eternalPlacePos;

        if (eternalPlacePos == null)
            return;

        AxisAlignedBB trialZone = new AxisAlignedBB(
                eternalPlacePos.getX() + 4,
                eternalPlacePos.getY(),
                eternalPlacePos.getZ() + 3,
                eternalPlacePos.getX() + 14,
                eternalPlacePos.getY() + 5,
                eternalPlacePos.getZ() + 22
        );

        BlockPos deathPos = player.getPosition();

        if (!trialZone.contains(player.getPositionVector()))
            return;

        List<EntityLivingBase> others = player.world.getEntitiesWithinAABB(
                EntityLivingBase.class,
                trialZone,
                e -> e != player && e.isEntityAlive()
        );

        if (others.isEmpty()) {
            // Aucune autre entité vivante dans la zone : on casse les deux blocs
            BlockPos block1 = new BlockPos(
                    eternalPlacePos.getX() + 17,
                    eternalPlacePos.getY() + 1,
                    eternalPlacePos.getZ() + 12
            );
            BlockPos block2 = new BlockPos(
                    eternalPlacePos.getX() + 17,
                    eternalPlacePos.getY() + 2,
                    eternalPlacePos.getZ() + 12
            );

            player.world.setBlockToAir(block1);
            player.world.setBlockToAir(block2);

            overworldData.trial3Solved = true;
            overworldData.markDirty();

        }
        // Une autre entité est encore vivante : le joueur devra respawn ici
        pendingTrial3Respawn.put(player.getUniqueID(), deathPos);
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {

        if (event.player.world.isRemote)
            return;

        UUID uuid = event.player.getUniqueID();
        BlockPos pos = pendingTrial3Respawn.remove(uuid);

        if (pos == null)
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.player;
        player.changeDimension(LastDay.DIM_ID, new TeleporterSimple(((EntityPlayerMP) event.player).getServerWorld()));
        player.connection.setPlayerLocation(
                pos.getX() + 0.5,
                pos.getY(),
                pos.getZ() + 0.5,
                player.rotationYaw,
                player.rotationPitch
        );
    }




    // ── Épreuve 4 : 3 portes ──────────────────────────────────
    private void handleTrial4(EntityPlayerMP player, BlockPos eternalPlacePos) {

        if (pendingTrial4Teleport.containsKey(player.getUniqueID()))
            return; // téléportation déjà programmée, on ignore les zones

        AxisAlignedBB doorLeft = new AxisAlignedBB(
                eternalPlacePos.getX() + /* offset X min porte gauche */ 8,
                eternalPlacePos.getY() /* offset Y min */,
                eternalPlacePos.getZ() + /* offset Z min */ 6,

                eternalPlacePos.getX() + /* offset X max */ 11,
                eternalPlacePos.getY() + /* offset Y max */ 4,
                eternalPlacePos.getZ() + /* offset Z max */ 3
        );

        AxisAlignedBB doorRight = new AxisAlignedBB(
                eternalPlacePos.getX() + /* offset X min porte droite */ 8,
                eternalPlacePos.getY()/* offset Y min */,
                eternalPlacePos.getZ() + /* offset Z min */ 19,

                eternalPlacePos.getX() + /* offset X max */ 11,
                eternalPlacePos.getY() + /* offset Y max */ 4,
                eternalPlacePos.getZ() + /* offset Z max */ 21
        );

        AxisAlignedBB doorFront = new AxisAlignedBB(
                eternalPlacePos.getX() + /* offset X min porte face (la vraie) */ 14,
                eternalPlacePos.getY() /* offset Y min */,
                eternalPlacePos.getZ() + /* offset Z min */ 14,

                eternalPlacePos.getX() + /* offset X max */ 17,
                eternalPlacePos.getY() + /* offset Y max */ 4,
                eternalPlacePos.getZ() + /* offset Z max */ 11
        );

        // Position de retour en cas de mauvaise porte (entrée de la structure)
        BlockPos structureEntrance = new BlockPos(
                eternalPlacePos.getX() + /* offset X entrée */ 4,
                eternalPlacePos.getY() + /* offset Y entrée */ 1,
                eternalPlacePos.getZ() + /* offset Z entrée */ 12
        );

        // Position d'arrivée en cas de bonne porte (chambre finale Eternal Place)
        BlockPos eternalPlaceChamber = new BlockPos(
                eternalPlacePos.getX() + /* offset X chambre finale */ 19,
                eternalPlacePos.getY() + /* offset Y chambre finale */ 1,
                eternalPlacePos.getZ() + /* offset Z chambre finale */ 12
        );


        Vec3d playerPos = player.getPositionVector();

        if (doorFront.contains(playerPos) || doorRight.contains(playerPos)) {
            startDelayedTeleport(player, structureEntrance);
            player.world.playSound(
                    null,
                    player.getPosition(),
                    SoundEvents.BLOCK_COMPARATOR_CLICK,
                    SoundCategory.PLAYERS,
                    5.0F,
                    1.0F
            );
        }
        else if (doorLeft.contains(playerPos)) {
            startDelayedTeleport(player, eternalPlaceChamber);
            player.world.playSound(
                    null,
                    player.getPosition(),
                    SoundEvents.BLOCK_COMPARATOR_CLICK,
                    SoundCategory.PLAYERS,
                    5.0F,
                    1.0F
            );
        }
    }

    private void teleportPlayer(EntityPlayerMP player, BlockPos pos) {
        player.connection.setPlayerLocation(
                pos.getX() + 0.5,
                pos.getY(),
                pos.getZ() + 0.5,
                player.rotationYaw,
                player.rotationPitch
        );
    }

    private final Map<UUID, PendingTeleport> pendingTrial4Teleport = new HashMap<>();

    private static class PendingTeleport {
        final BlockPos target;
        int ticksLeft;
        PendingTeleport(BlockPos target, int ticksLeft) {
            this.target = target;
            this.ticksLeft = ticksLeft;
        }
    }

    private void processPendingTrial4Teleport(EntityPlayerMP player) {
        UUID uuid = player.getUniqueID();
        PendingTeleport pending = pendingTrial4Teleport.get(uuid);
        if (pending == null)
            return;

        pending.ticksLeft--;
        if (pending.ticksLeft <= 0) {
            pendingTrial4Teleport.remove(uuid);
            teleportPlayer(player, pending.target);
            player.world.playSound(
                    null,
                    player.getPosition(),
                    SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE,
                    SoundCategory.PLAYERS,
                    5.0F,
                    1.0F
            );
        }
    }

    private void startDelayedTeleport(EntityPlayerMP player, BlockPos target) {
        pendingTrial4Teleport.put(player.getUniqueID(), new PendingTeleport(target, 40));
        player.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 60, 0, false, false));
        player.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 40, 9, false, false));
    }
}
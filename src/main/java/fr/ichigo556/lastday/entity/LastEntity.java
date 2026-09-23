package fr.ichigo556.lastday.entity;

import fr.ichigo556.lastday.LastDay;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.World;

import java.util.*;

public class LastEntity extends EntityLiving {

    public static final byte POSE_IDLE = 0;
    public static final byte POSE_LEFT_ARM = 1;
    public static final byte POSE_RIGHT_ARM = 2;
    public static final byte POSE_BOTH_ARMS = 3;

    private static final DataParameter<Byte> POSE =
            EntityDataManager.createKey(LastEntity.class, DataSerializers.BYTE);

    private static final int TELEGRAPH_TICKS = 10;
    private static final int WAVE_COOLDOWN_MIN = 8;
    private static final int WAVE_COOLDOWN_MAX = 20;
    private static final int WAVE_COUNT_MIN = 5;
    private static final int WAVE_COUNT_MAX = 10;
    private static final int SHOT_INTERVAL = 2;

    private static final int ROLLBACK_BLINDNESS_TICKS = 60;
    private static final int ROLLBACK_SLOWNESS_TICKS = 40;
    private static final int ROLLBACK_DELAY_TICKS = 40;
    private static final int ROLLBACK_HISTORY_TICKS = 100;

    private static final double FOLLOW_DISTANCE = 10.0;
    private static final double FOLLOW_SPEED = 0.18;
    private static final double HOVER_ABOVE_TARGET = 4.0;

    private final BossInfoServer bossInfo = new BossInfoServer(
            new TextComponentString(TextFormatting.DARK_RED + "Last Entity"),
            BossInfo.Color.RED,
            BossInfo.Overlay.PROGRESS
    );

    private int attackCooldown = WAVE_COOLDOWN_MIN;
    private int telegraphTicksLeft = 0;
    private byte pendingAttack = POSE_IDLE;
    private int waveShotsLeft = 0;
    private int waveTickCounter = 0;

    private double hoverY = Double.NaN;

    private final Map<UUID, Deque<Vec3d>> positionHistory = new HashMap<>();
    private final Map<UUID, Integer> pendingRollback = new HashMap<>();

    public LastEntity(World world) {
        super(world);
        this.setSize(0.6F, 1.8F);
        this.experienceValue = 0;
        this.isImmuneToFire = true;
        this.setNoAI(true);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(POSE, POSE_IDLE);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(200.0D);
        this.setHealth(200.0F);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isEntityInvulnerable(DamageSource source) {
        return true;
    }

    public byte getPose() {
        return this.dataManager.get(POSE);
    }

    private void setPose(byte pose) {
        this.dataManager.set(POSE, pose);
    }

    private EntityPlayer pickTarget() {
        List<EntityPlayer> candidates = new ArrayList<>();
        for (EntityPlayer player : world.playerEntities) {
            if (player.dimension == LastDay.DIM_ID
                    && !player.isCreative()
                    && !player.isSpectator()) {
                candidates.add(player);
            }
        }
        if (candidates.isEmpty())
            return null;
        return candidates.get(this.rand.nextInt(candidates.size()));
    }

    private void updateMovement() {
        EntityPlayer target = pickTarget();

        if (target == null) {
            this.motionX *= 0.9;
            this.motionZ *= 0.9;
            return;
        }

        double dx = target.posX - this.posX;
        double dz = target.posZ - this.posZ;
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);

        if (horizontalDist > 0.01) {
            if (horizontalDist > FOLLOW_DISTANCE + 1.0) {
                this.motionX = (dx / horizontalDist) * FOLLOW_SPEED;
                this.motionZ = (dz / horizontalDist) * FOLLOW_SPEED;
            } else if (horizontalDist < FOLLOW_DISTANCE - 1.0) {
                this.motionX = -(dx / horizontalDist) * FOLLOW_SPEED * 0.5;
                this.motionZ = -(dz / horizontalDist) * FOLLOW_SPEED * 0.5;
            } else {
                this.motionX *= 0.8;
                this.motionZ *= 0.8;
            }

            float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            this.rotationYaw = targetYaw;
            this.rotationYawHead = targetYaw;
            this.renderYawOffset = targetYaw;
        }

        double desiredY = target.posY + HOVER_ABOVE_TARGET;
        if (Double.isNaN(hoverY)) {
            hoverY = desiredY;
        } else {
            hoverY += (desiredY - hoverY) * 0.03;
        }
    }

    @Override
    public void onUpdate() {
        updateMovement();

        super.onUpdate();

        if (!Double.isNaN(hoverY)) {
            this.posY = hoverY;
            this.lastTickPosY = hoverY;
        }
        this.motionY = 0;
        this.fallDistance = 0;

        if (world.isRemote)
            return;

        recordPositions();
        processPendingRollbacks();
        updateBossBarViewers();

        if (telegraphTicksLeft > 0) {
            telegraphTicksLeft--;
            if (telegraphTicksLeft == 0) {
                if (pendingAttack == POSE_BOTH_ARMS) {
                    fireRollback();
                    setPose(POSE_IDLE);
                } else {
                    startWave();
                }
            }
            return;
        }

        if (waveShotsLeft > 0) {
            waveTickCounter--;
            if (waveTickCounter <= 0) {
                fireSingleShot(pendingAttack);
                waveShotsLeft--;
                waveTickCounter = SHOT_INTERVAL;
                if (waveShotsLeft <= 0) {
                    setPose(POSE_IDLE);
                    attackCooldown = WAVE_COOLDOWN_MIN + this.rand.nextInt(WAVE_COOLDOWN_MAX - WAVE_COOLDOWN_MIN);
                }
            }
            return;
        }

        if (attackCooldown > 0) {
            attackCooldown--;
            return;
        }

        EntityPlayer target = pickTarget();
        if (target == null) {
            attackCooldown = WAVE_COOLDOWN_MIN;
            return;
        }

        boolean special = this.rand.nextInt(6) == 0;
        pendingAttack = special
                ? POSE_BOTH_ARMS
                : (this.rand.nextBoolean() ? POSE_LEFT_ARM : POSE_RIGHT_ARM);
        setPose(pendingAttack);
        telegraphTicksLeft = TELEGRAPH_TICKS;
    }

    private void startWave() {
        waveShotsLeft = WAVE_COUNT_MIN + this.rand.nextInt(WAVE_COUNT_MAX - WAVE_COUNT_MIN + 1);
        waveTickCounter = 0;
    }

    private void fireSingleShot(byte pose) {
        EntityPlayer target = pickTarget();
        if (target == null)
            return;

        if (pose == POSE_RIGHT_ARM) {
            world.spawnEntity(new MeteoriteEntity(
                    world, target.posX, target.posY + 20, target.posZ));
        } else if (pose == POSE_LEFT_ARM) {
            world.addWeatherEffect(new EntityLightningBolt(
                    world, target.posX, target.posY, target.posZ, false));
        }
    }

    private void fireRollback() {
        EntityPlayer target = pickTarget();
        if (target == null)
            return;
        startRollback((EntityPlayerMP) target);
    }

    private void recordPositions() {
        for (EntityPlayer player : world.playerEntities) {
            if (player.dimension != LastDay.DIM_ID)
                continue;
            Deque<Vec3d> history = positionHistory.computeIfAbsent(
                    player.getUniqueID(), k -> new ArrayDeque<>());
            history.addLast(player.getPositionVector());
            if (history.size() > ROLLBACK_HISTORY_TICKS)
                history.removeFirst();
        }
    }

    private void startRollback(EntityPlayerMP player) {
        UUID uuid = player.getUniqueID();
        player.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, ROLLBACK_BLINDNESS_TICKS, 0, false, false));
        player.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, ROLLBACK_SLOWNESS_TICKS, 9, false, false));
        pendingRollback.put(uuid, ROLLBACK_DELAY_TICKS);
    }

    private void processPendingRollbacks() {
        Iterator<Map.Entry<UUID, Integer>> it = pendingRollback.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> entry = it.next();
            int ticksLeft = entry.getValue() - 1;

            if (ticksLeft <= 0) {
                it.remove();
                EntityPlayerMP player = (EntityPlayerMP) world.getPlayerEntityByUUID(entry.getKey());
                if (player != null) {
                    Deque<Vec3d> history = positionHistory.get(entry.getKey());
                    if (history != null && !history.isEmpty()) {
                        Vec3d oldPos = history.peekFirst();
                        player.connection.setPlayerLocation(
                                oldPos.x, oldPos.y, oldPos.z,
                                player.rotationYaw, player.rotationPitch);
                    }
                    player.sendMessage(new TextComponentString(
                            TextFormatting.DARK_RED + "...the flow of time has been manipulated..."));
                }
            } else {
                entry.setValue(ticksLeft);
            }
        }
    }

    private void updateBossBarViewers() {
        for (EntityPlayer player : world.playerEntities) {
            if (player.dimension == LastDay.DIM_ID) {
                bossInfo.addPlayer((EntityPlayerMP) player);
            } else {
                bossInfo.removePlayer((EntityPlayerMP) player);
            }
        }
    }

    @Override
    public void setDead() {
        for (EntityPlayerMP player : bossInfo.getPlayers().toArray(new EntityPlayerMP[0])) {
            bossInfo.removePlayer(player);
        }
        super.setDead();
    }
}
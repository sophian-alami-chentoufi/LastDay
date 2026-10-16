package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.LastDayText;
import fr.ichigo556.lastday.dimension.WorldProviderLastDay;
import fr.ichigo556.lastday.entity.MeteoriteEntity;
import fr.ichigo556.lastday.data.LastDayData;

import fr.ichigo556.lastday.init.ModItem;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DimensionHandler {

    // ============================================================
    // FEU
    // ============================================================

    public static int nbFlammes = 3;

    // ============================================================
    // ÉCLAIRS
    // ============================================================

    public static int LIGHTNING_FREQUENCY_MIN = 60;
    public static int LIGHTNING_FREQUENCY_MAX = 120;

    public static int LIGHTNING_COUNT_MIN = 4;
    public static int LIGHTNING_COUNT_MAX = 8;

    public static int LIGHTNING_RANGE = 40;

    // ============================================================
    // DÉLAI INITIAL
    // ============================================================

    public static int INITIAL_DELAY = 200;

    // ============================================================
    // TIMERS PAR MONDE
    // ============================================================

    private static final Map<Integer, Long> nextLightningTick = new HashMap<>();
    private static final Map<Integer, Long> nextFireTick = new HashMap<>();
    private static final Map<Integer, Long> nextMeteoriteTick = new HashMap<>();
    private final Map<UUID, Long> finalMessageTimers = new HashMap<>();

    // ============================================================
    // BOUCLE
    // ============================================================

    /**
     * Retourne l'intensité des événements selon la boucle.
     *
     * 0 = 100%
     * 1 = 80%
     * 2 = 60%
     * 3 = 40%
     * 4 = 20%
     * 5 = 0%
     */
    private static float getIntensity(int boucle) {

        switch (boucle) {
            case 0:
                return 1.0F;

            case 1:
                return 0.8F;

            case 2:
                return 0.6F;

            case 3:
                return 0.4F;

            case 4:
                return 0.2F;

            case 5:
                return 0.0F;

            default:
                return 1.0F;
        }
    }

    /**
     * Récupère la boucle actuelle.
     */
    private static int getBoucle(World world) {

        LastDayData data = LastDayData.get(world);

        if (data == null)
            return 0;

        return Math.max(0, Math.min(5, data.boucle));
    }

    // ============================================================
    // TICK PRINCIPAL
    // ============================================================

    @SubscribeEvent
    public void onServerTick(TickEvent.PlayerTickEvent event) {

        if (event.phase != TickEvent.Phase.END)
            return;

        if (event.player.world.isRemote)
            return;

        if (!(event.player.world.provider instanceof WorldProviderLastDay))
            return;

        EntityPlayer player = event.player;
        World world = player.world;

        int boucle = getBoucle(world);
        float intensity = getIntensity(boucle);

        // --------------------------------------------------------
        // BOUCLE 5
        // --------------------------------------------------------
        // Plus aucun éclair / météorite / événement météo.
        // --------------------------------------------------------

        if (boucle == 5) {
            return;
        }

        long now = world.getTotalWorldTime();

        // ========================================================
        // FEU
        // ========================================================

        int dimensionId = world.provider.getDimension();

        Long fireTimer = nextFireTick.get(dimensionId);

        if (fireTimer == null) {

            nextFireTick.put(
                    dimensionId,
                    now + INITIAL_DELAY + world.rand.nextInt(100)
            );

        } else if (now >= fireTimer) {

            // Fréquence de base
            int baseMin = 20;
            int baseMax = 80;

            // Plus la boucle avance, plus les événements sont espacés.
            int min = scaleDelay(baseMin, intensity);
            int max = scaleDelay(baseMax, intensity);

            nextFireTick.put(
                    dimensionId,
                    now + randomBetween(world, min, max)
            );

            // Probabilité d'apparition
            // 100% boucle 0
            // 80% boucle 1
            // etc.
            if (world.rand.nextFloat() <= intensity) {

                int range = 50;

                for (int i = 0; i < nbFlammes; i++) {

                    int x = (int) player.posX
                            + world.rand.nextInt(range * 2)
                            - range;

                    int z = (int) player.posZ
                            + world.rand.nextInt(range * 2)
                            - range;

                    BlockPos ground =
                            world.getTopSolidOrLiquidBlock(
                                    new BlockPos(x, 0, z)
                            );

                    if (world.isAirBlock(ground)) {

                        world.setBlockState(
                                ground,
                                Blocks.FIRE.getDefaultState(),
                                3
                        );
                    }
                }
            }
        }

        // ========================================================
        // ÉCLAIRS
        // ========================================================

        Long lightningTimer = nextLightningTick.get(dimensionId);

        if (lightningTimer == null) {

            nextLightningTick.put(
                    dimensionId,
                    now + INITIAL_DELAY + world.rand.nextInt(100)
            );

        } else if (now >= lightningTimer) {

            int min = scaleDelay(
                    LIGHTNING_FREQUENCY_MIN,
                    intensity
            );

            int max = scaleDelay(
                    LIGHTNING_FREQUENCY_MAX,
                    intensity
            );

            nextLightningTick.put(
                    dimensionId,
                    now + randomBetween(world, min, max)
            );

            // Plus on avance dans les boucles,
            // moins les éclairs ont de chances d'apparaître.

            if (world.rand.nextFloat() <= intensity) {

                int countMin =
                        Math.max(
                                1,
                                Math.round(
                                        LIGHTNING_COUNT_MIN * intensity
                                )
                        );

                int countMax =
                        Math.max(
                                countMin,
                                Math.round(
                                        LIGHTNING_COUNT_MAX * intensity
                                )
                        );

                int count = randomBetween(
                        world,
                        countMin,
                        countMax
                );

                for (int i = 0; i < count; i++) {

                    int x =
                            (int) player.posX
                                    + world.rand.nextInt(
                                    LIGHTNING_RANGE * 2
                            )
                                    - LIGHTNING_RANGE;

                    int z =
                            (int) player.posZ
                                    + world.rand.nextInt(
                                    LIGHTNING_RANGE * 2
                            )
                                    - LIGHTNING_RANGE;

                    BlockPos pos =
                            world.getTopSolidOrLiquidBlock(
                                    new BlockPos(x, 0, z)
                            );

                    world.addWeatherEffect(
                            new EntityLightningBolt(
                                    world,
                                    pos.getX(),
                                    pos.getY(),
                                    pos.getZ(),
                                    false
                            )
                    );
                }
            }
        }

        // ========================================================
        // MÉTÉORITES
        // ========================================================

        Long meteoriteTimer = nextMeteoriteTick.get(dimensionId);

        if (meteoriteTimer == null) {

            nextMeteoriteTick.put(
                    dimensionId,
                    now + INITIAL_DELAY + world.rand.nextInt(100)
            );

        } else if (now >= meteoriteTimer) {

            int min = scaleDelay(
                    MeteoriteEntity.FREQUENCY_MIN,
                    intensity
            );

            int max = scaleDelay(
                    MeteoriteEntity.FREQUENCY_MAX,
                    intensity
            );

            nextMeteoriteTick.put(
                    dimensionId,
                    now + randomBetween(world, min, max)
            );

            // Chance de déclencher la vague.
            if (world.rand.nextFloat() <= intensity) {

                int countMin =
                        Math.max(
                                1,
                                Math.round(
                                        MeteoriteEntity.COUNT_MIN
                                                * intensity
                                )
                        );

                int countMax =
                        Math.max(
                                countMin,
                                Math.round(
                                        MeteoriteEntity.COUNT_MAX
                                                * intensity
                                )
                        );

                int count = randomBetween(
                        world,
                        countMin,
                        countMax
                );

                int range = 30;

                for (int i = 0; i < count; i++) {

                    double x =
                            player.posX
                                    + world.rand.nextInt(range * 2)
                                    - range;

                    double z =
                            player.posZ
                                    + world.rand.nextInt(range * 2)
                                    - range;

                    double y =
                            player.posY
                                    + 60
                                    + world.rand.nextInt(20);

                    world.spawnEntity(
                            new MeteoriteEntity(
                                    world,
                                    x,
                                    y,
                                    z
                            )
                    );
                }
            }
        }
    }


    // Lors de l'arrivée dans LastDay en boucle 5
    @SubscribeEvent
    public void sendFinalMessage(PlayerEvent.PlayerChangedDimensionEvent event) {

        EntityPlayer player = event.player;

        if (player.world.isRemote)
            return;

        if (event.toDim != LastDay.DIM_ID)
            return;

        if (getBoucle(player.world) != 5)
            return;

        // On mémorise le moment où le joueur est arrivé.
        finalMessageTimers.put(
                player.getUniqueID(),
                player.world.getTotalWorldTime() + 100
        );
    }

    @SubscribeEvent
    public void finalMessageTick(TickEvent.PlayerTickEvent event) {

        if (event.phase != TickEvent.Phase.END)
            return;

        EntityPlayer player = event.player;

        if (player.world.isRemote)
            return;

        if (!(player.world.provider instanceof WorldProviderLastDay))
            return;

        Long targetTick = finalMessageTimers.get(player.getUniqueID());

        if (targetTick == null)
            return;

        long now = player.world.getTotalWorldTime();

        if (now < targetTick)
            return;

        // On supprime le timer pour que le message ne soit joué qu'une fois.
        finalMessageTimers.remove(player.getUniqueID());

        player.world.playSound(
                null,
                player.getPosition(),
                SoundEvents.BLOCK_COMPARATOR_CLICK,
                SoundCategory.PLAYERS,
                5.0F,
                1.0F
        );

        player.sendMessage(
                new TextComponentString(
                        TextFormatting.GRAY +
                                LastDayText.getText(5)
                )
        );
    }

    // ============================================================
    // UTILITAIRES
    // ============================================================

    private static int scaleDelay(int base, float intensity) {

        if (intensity <= 0.0F)
            return base;

        /*
         * Plus l'intensité diminue,
         * plus le délai augmente.
         *
         * 100% -> x1
         * 80%  -> x1.25
         * 60%  -> x1.67
         * 40%  -> x2.5
         * 20%  -> x5
         */

        return Math.max(
                1,
                Math.round(base / intensity)
        );
    }

    private static int randomBetween(
            World world,
            int min,
            int max
    ) {

        if (max <= min)
            return min;

        return min + world.rand.nextInt(max - min + 1);
    }
}
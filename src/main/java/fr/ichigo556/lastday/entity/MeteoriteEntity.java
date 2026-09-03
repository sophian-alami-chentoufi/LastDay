package fr.ichigo556.lastday.entity;

import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class MeteoriteEntity extends EntityLargeFireball {

    // ============================================================
    // PHYSIQUE
    // ============================================================

    public static float SPEED = 0.1f;

    public static float EXPLOSION_POWER = 4.0f;

    // ============================================================
    // SPAWN
    // ============================================================

    public static int FREQUENCY_MIN = 60;
    public static int FREQUENCY_MAX = 80;

    public static int COUNT_MIN = 2;
    public static int COUNT_MAX = 6;

    // ============================================================

    public MeteoriteEntity(World world) {
        super(world);
    }

    public MeteoriteEntity(
            World world,
            double x,
            double y,
            double z
    ) {

        super(world);

        this.setPosition(x, y, z);

        this.motionX =
                (world.rand.nextDouble() - 0.5)
                        * SPEED;

        this.motionY =
                -SPEED
                        - world.rand.nextDouble()
                        * (SPEED * 0.5);

        this.motionZ =
                (world.rand.nextDouble() - 0.5)
                        * SPEED;

        this.accelerationX =
                this.motionX * 0.1;

        this.accelerationY =
                this.motionY * 0.1;

        this.accelerationZ =
                this.motionZ * 0.1;
    }

    @Override
    public void onUpdate() {

        this.accelerationX =
                this.motionX * 0.1;

        this.accelerationY =
                this.motionY * 0.1;

        this.accelerationZ =
                this.motionZ * 0.1;

        super.onUpdate();
    }

    @Override
    protected void onImpact(RayTraceResult result) {

        if (!this.world.isRemote) {

            this.world.createExplosion(
                    this,
                    this.posX,
                    this.posY,
                    this.posZ,
                    EXPLOSION_POWER,
                    true
            );

            this.setDead();
        }
    }
}
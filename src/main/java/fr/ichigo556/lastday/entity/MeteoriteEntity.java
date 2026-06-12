package fr.ichigo556.lastday.entity;

import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class MeteoriteEntity extends EntityLargeFireball {

    // ── Paramètres configurables ─────────────────────────────────────────────
    public static float SPEED = 0.1f;        // vitesse globale (0.1 = lent, 1.0 = rapide)
    public static float EXPLOSION_POWER = 4.0f; // puissance explosion à l'impact (4.0 = tnt/creeper)

    // Fréquence dans EventHandlerLastDay (en ticks)
    public static int FREQUENCY_MIN = 60;   // délai minimum entre vagues (3s)
    public static int FREQUENCY_MAX = 80;   // délai maximum entre vagues (3s)
    public static int COUNT_MIN = 1;         // nombre minimum de météorites par vague
    public static int COUNT_MAX = 3;         // nombre maximum de météorites par vague
    // ─────────────────────────────────────────────────────────────────────────


    public MeteoriteEntity(World world) {
        super(world);
    }

    public MeteoriteEntity(World world, double x, double y, double z) {
        super(world);
        this.setPosition(x, y, z);

        this.motionX = (world.rand.nextDouble() - 0.5) * SPEED;
        this.motionY = -SPEED - world.rand.nextDouble() * (SPEED * 0.5);
        this.motionZ = (world.rand.nextDouble() - 0.5) * SPEED;

        this.accelerationX = this.motionX * 0.1;
        this.accelerationY = this.motionY * 0.1;
        this.accelerationZ = this.motionZ * 0.1;
    }

    @Override
    public void onUpdate() {
        this.accelerationX = this.motionX * 0.1;
        this.accelerationY = this.motionY * 0.1;
        this.accelerationZ = this.motionZ * 0.1;
        super.onUpdate();
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        if (!this.world.isRemote) {
            this.world.createExplosion(this,
                    this.posX, this.posY, this.posZ,
                    EXPLOSION_POWER, true);
            this.setDead();
        }
    }
}
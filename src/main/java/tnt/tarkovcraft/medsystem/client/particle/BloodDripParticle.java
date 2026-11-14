package tnt.tarkovcraft.medsystem.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleLimit;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;
import tnt.tarkovcraft.medsystem.MedicalSystem;
import tnt.tarkovcraft.medsystem.client.MedicalSystemClient;
import tnt.tarkovcraft.medsystem.client.config.BloodDecalConfig;
import tnt.tarkovcraft.medsystem.common.init.MedSystemParticleTypes;

import java.util.Optional;

public final class BloodDripParticle extends SingleQuadParticle {

    private final int decalAge;

    public BloodDripParticle(ClientLevel level, BloodDripParticleOptions options, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, TextureAtlasSprite sprite) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, sprite);
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        int color = getParticleColor(options.color());
        this.rCol = ARGB.redFloat(color);
        this.gCol = ARGB.greenFloat(color);
        this.bCol = ARGB.blueFloat(color);
        this.gravity = 0.4F;
        this.quadSize = 0.075F;
        this.setLifetime(300);
        this.decalAge = options.decalAge();
    }

    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }

    @Override
    public void move(double x, double y, double z) {
        if (!this.stoppedByCollision) {
            if (this.hasPhysics && (x != 0.0 || y != 0.0 || z != 0.0) && x * x + y * y + z * z < MAXIMUM_COLLISION_VELOCITY_SQUARED) {
                Vec3 from = this.getPos();
                Vec3 to = from.add(x, y, z);
                boolean colliderCollision = this.tryCollide(from, to, ClipContext.Block.COLLIDER); // first try colliders - works for transparent blocks such as glass
                if (!colliderCollision) {
                    this.tryCollide(from, to, ClipContext.Block.VISUAL); // and then visual covers passable blocks such as snow layers etc
                }
            }
            this.setBoundingBox(this.getBoundingBox().move(x, y, z));
            this.setLocationFromBoundingbox();
        }
    }

    @Override
    public Optional<ParticleLimit> getParticleLimit() {
        return Optional.of(MedicalSystemClient.BLOOD_PARTICLES_LIMIT);
    }

    private boolean tryCollide(Vec3 from, Vec3 to, ClipContext.Block blockClipContext) {
        ClipContext context = new ClipContext(from, to, blockClipContext, ClipContext.Fluid.NONE, CollisionContext.empty());
        BlockHitResult result = this.level.clip(context);
        if (result.getType() != HitResult.Type.MISS) {
            Vec3 hit = result.getLocation();
            Direction direction = result.getDirection();
            BlockPos hitPos = result.getBlockPos();
            this.onCollision(hit.x, hit.y, hit.z, direction, hitPos);
            return true;
        }
        return false;
    }

    private void onCollision(double x, double y, double z, Direction direction, BlockPos position) {
        int color = ARGB.colorFromFloat(1.0F, this.rCol, this.gCol, this.bCol);
        BloodDecalParticleOptions options = new BloodDecalParticleOptions(MedSystemParticleTypes.BLOOD_DECAL, direction, position, color, this.decalAge);
        this.level.addParticle(options, true, true, x, y, z, 0, 0, 0);
        this.remove();
    }

    public static int getParticleColor(int input) {
        BloodDecalConfig config = MedicalSystem.getConfig().bloodDecals;
        return config.getDecalColor(input);
    }

    public static final class Provider implements ParticleProvider<BloodDripParticleOptions> {

        private final SpriteSet spriteSet;

        public Provider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public @Nullable Particle createParticle(BloodDripParticleOptions options, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new BloodDripParticle(level, options, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet.get(random));
        }
    }
}

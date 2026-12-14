package com.rzc.marker;

import com.rzc.mixin.client.ParticleManagerAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The whole marker column as a single particle that draws many redstone-dust-like dots. Vanilla dust can't be
 * see-through, and a column of it needs hundreds of new particles every tick.
 */
@Environment(EnvType.CLIENT)
public class NodeMarkerParticle extends Particle {
    private static final int BOTTOM = 40;
    private static final int TOP = 255;
    private static final int DOTS_PER_BLOCK = 8;
    private static final int DOTS = (TOP - BOTTOM) * DOTS_PER_BLOCK;

    /** Dust sprites are numbered 0 to 7 by size. The small ones are left out because they make gaps in the column. */
    private static final int SMALLEST_SPRITE = 4;
    private static final int SPRITES = 4;
    private static final int MIN_LIFETIME = 8;
    private static final int MAX_LIFETIME = 40;
    private static final float HALF_SIZE = 0.15F;
    private static final double SPREAD = 0.1;
    private static final int FULL_BRIGHT = 0xF000F0;

    /** Horizontal distances, in blocks, between which the marker fades. */
    private static final double FADE_END = 4.0;
    private static final double FADE_START = 16.0;
    private static final float MIN_OPACITY = 0.25F;

    private final Dot[] dots = new Dot[DOTS];
    private final Sprite[] sprites = new Sprite[SPRITES];

    public NodeMarkerParticle(ClientWorld world, double x, double z) {
        super(world, x, BOTTOM, z);
        for (int i = 0; i < DOTS; i++) {
            this.dots[i] = new Dot();
            this.dots[i].restart();
            // Start at a random age, or the whole column would pulse in step.
            this.dots[i].age = this.random.nextInt(this.dots[i].lifetime);
        }
        this.loadSprites();
    }

    public boolean isAt(ClientWorld world, double x, double z) {
        return this.isAlive() && this.world == world && this.x == x && this.z == z;
    }

    public void setColor(int rgb) {
        this.setColor((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F);
    }

    /** Never expires by itself. NodeMarkerClient removes it. */
    @Override
    public void tick() {
        this.loadSprites();
        for (Dot dot : this.dots) {
            if (++dot.age >= dot.lifetime) {
                dot.restart();
            }
        }
    }

    /** Looked up every tick because reloading resource packs replaces them. */
    private void loadSprites() {
        SpriteAtlasTexture atlas = ((ParticleManagerAccessor) MinecraftClient.getInstance().particleManager).rzc$getAtlas();
        for (int i = 0; i < SPRITES; i++) {
            this.sprites[i] = atlas.getSprite(new Identifier("particle/generic_" + (SMALLEST_SPRITE + i)));
        }
    }

    @Override
    public void buildGeometry(VertexConsumer vertices, Camera camera, float tickDelta) {
        Vec3d cameraPos = camera.getPos();
        double columnX = this.x - cameraPos.x;
        double columnZ = this.z - cameraPos.z;
        float opacity = opacityAt(Math.sqrt(columnX * columnX + columnZ * columnZ));

        // Half the width and height of a dot that faces the camera.
        Vector3f right = new Vector3f(HALF_SIZE, 0.0F, 0.0F);
        right.rotate(camera.getRotation());
        Vector3f up = new Vector3f(0.0F, HALF_SIZE, 0.0F);
        up.rotate(camera.getRotation());

        for (int i = 0; i < DOTS; i++) {
            Dot dot = this.dots[i];
            // Like vanilla dust, dots shrink from the largest sprite to the smallest over their life.
            Sprite sprite = this.sprites[SPRITES - 1 - dot.age * SPRITES / dot.lifetime];
            float x = (float) (columnX + dot.offsetX);
            float y = (float) (BOTTOM + (double) i / DOTS_PER_BLOCK - cameraPos.y);
            float z = (float) (columnZ + dot.offsetZ);

            this.corner(vertices, x, y, z, right, up, -1, -1, sprite.getMaxU(), sprite.getMaxV(), dot.brightness, opacity);
            this.corner(vertices, x, y, z, right, up, -1, 1, sprite.getMaxU(), sprite.getMinV(), dot.brightness, opacity);
            this.corner(vertices, x, y, z, right, up, 1, 1, sprite.getMinU(), sprite.getMinV(), dot.brightness, opacity);
            this.corner(vertices, x, y, z, right, up, 1, -1, sprite.getMinU(), sprite.getMaxV(), dot.brightness, opacity);
        }
    }

    private void corner(VertexConsumer vertices, float x, float y, float z, Vector3f right, Vector3f up,
                        int sideways, int upwards, float u, float v, float brightness, float opacity) {
        vertices
            .vertex(
                x + right.getX() * sideways + up.getX() * upwards,
                y + right.getY() * sideways + up.getY() * upwards,
                z + right.getZ() * sideways + up.getZ() * upwards
            )
            .texture(u, v)
            .color(this.colorRed * brightness, this.colorGreen * brightness, this.colorBlue * brightness, opacity)
            .light(FULL_BRIGHT)
            .next();
    }

    private static float opacityAt(double distance) {
        double fade = MathHelper.clamp((distance - FADE_END) / (FADE_START - FADE_END), 0.0, 1.0);
        return (float) MathHelper.lerp(fade, MIN_OPACITY, 1.0);
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    private class Dot {
        int age;
        int lifetime;
        double offsetX;
        double offsetZ;
        float brightness;

        void restart() {
            this.age = 0;
            this.lifetime = MIN_LIFETIME + random.nextInt(MAX_LIFETIME - MIN_LIFETIME);
            this.offsetX = (random.nextDouble() - 0.5) * SPREAD;
            this.offsetZ = (random.nextDouble() - 0.5) * SPREAD;
            this.brightness = 0.7F + random.nextFloat() * 0.3F;
        }
    }
}

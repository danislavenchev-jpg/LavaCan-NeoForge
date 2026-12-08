package tapm.lavacan.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import tapm.lavacan.client.mixin.ParticleEngineAccessor;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Small animated fire/smoke effects drawn over the inventory slot being used by LavaCan. */
public final class LavaCanParticles {
    private static final List<Particle> PARTICLES = new ArrayList<>();
    private static final long TICK_MS = 50L;
    private static final ResourceLocation FLAME_ID = ResourceLocation.withDefaultNamespace("flame");
    private static final ResourceLocation[] SMOKE_IDS = new ResourceLocation[8];

    private static TextureAtlasSprite flameSprite;
    private static TextureAtlasSprite[] smokeSprites;

    static {
        for (int i = 0; i < SMOKE_IDS.length; i++) {
            SMOKE_IDS[i] = ResourceLocation.withDefaultNamespace("smoke_" + (7 - i));
        }
    }

    private LavaCanParticles() { }

    public static void spawn(float x, float y, boolean fire, int count) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        long now = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            float vx = (random.nextFloat() - 0.5f) * 0.7f;
            float vy = -(0.4f + random.nextFloat() * 0.8f);
            float offsetX = (random.nextFloat() - 0.5f) * 6.0f;
            float offsetY = (random.nextFloat() - 0.5f) * 6.0f;
            int maxAge = 25 + random.nextInt(15);
            float size = fire
                    ? 5.0f + random.nextFloat() * 2.0f
                    : 6.0f + random.nextFloat() * 3.0f;
            PARTICLES.add(new Particle(x + offsetX, y + offsetY, vx, vy, size, maxAge, fire, now));
        }
    }

    public static void render(GuiGraphics graphics) {
        if (PARTICLES.isEmpty()) return;
        ensureSprites();

        long now = System.currentTimeMillis();
        Iterator<Particle> iterator = PARTICLES.iterator();
        while (iterator.hasNext()) {
            Particle particle = iterator.next();
            float ageTicks = (now - particle.born) / (float) TICK_MS;
            if (ageTicks >= particle.maxAge) {
                iterator.remove();
                continue;
            }

            float life = ageTicks / particle.maxAge;
            float alpha = life < 0.1f ? life / 0.1f : Math.max(0.0f, 1.0f - (life - 0.1f) / 0.9f);
            float x = particle.x + particle.vx * ageTicks + (float) Math.sin(ageTicks * 0.5f) * 0.3f;
            float y = particle.y + particle.vy * ageTicks;
            int size = Math.max(3, Math.round(particle.size * (particle.fire ? 1.0f : 1.0f + life * 0.45f)));

            TextureAtlasSprite sprite;
            if (particle.fire) {
                // Vanilla's flame sprite animates on Minecraft's particle texture atlas.
                sprite = flameSprite;
            } else {
                int frame = Math.min(smokeSprites.length - 1, (int) (life * smokeSprites.length));
                sprite = smokeSprites[frame];
            }

            graphics.blit(Math.round(x - size / 2.0f), Math.round(y - size / 2.0f), 0,
                    size, size, sprite, 1.0f, 1.0f, 1.0f, alpha);
        }
    }

    public static void clear() {
        PARTICLES.clear();
        flameSprite = null;
        smokeSprites = null;
    }

    private static void ensureSprites() {
        if (flameSprite != null && smokeSprites != null) return;

        // The particle atlas belongs to ParticleEngine, not ModelManager/AtlasSet.
        // Querying Minecraft.getTextureAtlas(LOCATION_PARTICLES) returns no AtlasSet
        // entry in 1.21.1 and crashes when the first inventory effect is rendered.
        TextureAtlas particleAtlas = ((ParticleEngineAccessor) Minecraft.getInstance().particleEngine)
                .lavacan$getTextureAtlas();

        flameSprite = particleAtlas.getSprite(FLAME_ID);
        smokeSprites = new TextureAtlasSprite[SMOKE_IDS.length];
        for (int i = 0; i < SMOKE_IDS.length; i++) {
            smokeSprites[i] = particleAtlas.getSprite(SMOKE_IDS[i]);
        }
    }

    private record Particle(float x, float y, float vx, float vy, float size,
                            int maxAge, boolean fire, long born) { }
}

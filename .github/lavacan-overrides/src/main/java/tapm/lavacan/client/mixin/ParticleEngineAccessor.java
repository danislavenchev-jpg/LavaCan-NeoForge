package tapm.lavacan.client.mixin;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the particle atlas owned by ParticleEngine in Minecraft 1.21.1. */
@Mixin(ParticleEngine.class)
public interface ParticleEngineAccessor {
    @Accessor("textureAtlas")
    TextureAtlas lavacan$getTextureAtlas();
}

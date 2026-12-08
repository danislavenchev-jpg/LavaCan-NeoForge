package tapm.lavacan.client.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
    @Accessor(value = "leftPos", remap = false) int lavacan$getLeftPos();
    @Accessor(value = "topPos", remap = false) int lavacan$getTopPos();
}

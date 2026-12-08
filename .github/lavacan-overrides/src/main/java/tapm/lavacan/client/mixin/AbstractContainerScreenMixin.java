package tapm.lavacan.client.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tapm.lavacan.client.LavaCanParticles;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Inject(method = "render", at = @At("TAIL"), remap = false)
    private void lavacan$renderEffects(GuiGraphics graphics, int mouseX, int mouseY,
                                       float partialTick, CallbackInfo callback) {
        LavaCanParticles.render(graphics);
    }
}

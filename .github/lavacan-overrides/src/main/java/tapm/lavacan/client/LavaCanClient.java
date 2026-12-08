package tapm.lavacan.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import tapm.lavacan.LavaCan;
import tapm.lavacan.LavaCanFx;
import tapm.lavacan.client.config.LavaCanConfigScreen;

/** Client-only setup. NeoForge permits a separate client @Mod entry point for the same mod id. */
@Mod(value = LavaCan.MOD_ID, dist = Dist.CLIENT)
public final class LavaCanClient {
    public LavaCanClient(ModContainer container) {
        LavaCanFx.set(new LavaCanClientFX());
        IConfigScreenFactory configScreenFactory =
                (modContainer, parent) -> new LavaCanConfigScreen(parent);
        container.registerExtensionPoint(IConfigScreenFactory.class, configScreenFactory);
    }
}

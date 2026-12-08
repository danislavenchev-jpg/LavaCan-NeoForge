package tapm.lavacan.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tapm.lavacan.LavaCanFx;
import tapm.lavacan.LavaCanRules;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
    @Shadow(remap = false) public abstract void setCarried(ItemStack stack);

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true, remap = false)
    private void lavacan$handleClick(int slotIndex, int button, ClickType clickType,
                                     Player player, CallbackInfo callback) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        LavaCanRules.Outcome outcome = LavaCanRules.decide(menu, slotIndex, button, clickType, player);
        if (outcome == LavaCanRules.Outcome.NO_ACTION) return;

        switch (outcome) {
            case CRAFT_OBSIDIAN_CURSOR -> {
                setCarried(Items.BUCKET.getDefaultInstance());
                menu.slots.get(slotIndex).set(Items.BUCKET.getDefaultInstance());
                giveObsidian(player);
            }
            case CRAFT_OBSIDIAN_SLOT -> {
                player.getInventory().setItem(button, Items.BUCKET.getDefaultInstance());
                menu.slots.get(slotIndex).set(Items.BUCKET.getDefaultInstance());
                giveObsidian(player);
            }
            case DELETE_CURSOR -> setCarried(ItemStack.EMPTY);
            case DELETE_TARGET_SLOT -> menu.slots.get(slotIndex).set(ItemStack.EMPTY);
            case NO_ACTION -> { return; }
        }

        if (player.level().isClientSide) {
            LavaCanFx.get().onLavaCan(menu, slotIndex, button, outcome);
        }
        callback.cancel();
    }

    @Unique
    private static void giveObsidian(Player player) {
        ItemStack obsidian = Items.OBSIDIAN.getDefaultInstance();
        if (!player.getInventory().add(obsidian)) {
            player.drop(obsidian, false);
        }
    }
}

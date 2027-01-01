package vectorwing.farmersdelight.common.block.entity.container;

import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;

/** Opens the vanilla chest-shaped menu for clients without FD registries. */
public final class CookingPotVanillaMenuProvider implements MenuProvider {
    private final CookingPotBlockEntity pot;

    public CookingPotVanillaMenuProvider(CookingPotBlockEntity pot) {
        this.pot = pot;
    }

    @Override
    public Component getDisplayName() {
        return pot.getDisplayName();
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CookingPotVanillaChestMenu(containerId, playerInventory, pot);
    }
}

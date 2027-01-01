package vectorwing.farmersdelight.common.block.entity.container;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.tag.ModTags;
import vectorwing.farmersdelight.refabricated.inventory.ItemHandlerSlot;
import vectorwing.farmersdelight.refabricated.inventory.ItemStackHandler;

/**
 * One-row vanilla ChestMenu that preserves FD's nine real cooking-pot slots.
 * The normal FD menu stays in use for registry-compatible clients.
 */
public final class CookingPotVanillaChestMenu extends ChestMenu {
    public CookingPotVanillaChestMenu(int containerId, Inventory playerInventory, CookingPotBlockEntity pot) {
        super(MenuType.GENERIC_9x1, containerId, playerInventory, new PotContainer(pot), 1);

        ItemStackHandler inventory = pot.getInventory();
        replaceSlot(0, new ItemHandlerSlot(inventory, 0, 8, 18));
        replaceSlot(1, new ItemHandlerSlot(inventory, 1, 26, 18));
        replaceSlot(2, new ItemHandlerSlot(inventory, 2, 44, 18));
        replaceSlot(3, new ItemHandlerSlot(inventory, 3, 62, 18));
        replaceSlot(4, new ItemHandlerSlot(inventory, 4, 80, 18));
        replaceSlot(5, new ItemHandlerSlot(inventory, 5, 98, 18));
        replaceSlot(6, new CookingPotMealSlot(inventory, CookingPotBlockEntity.MEAL_DISPLAY_SLOT, 116, 18));
        replaceSlot(7, new ItemHandlerSlot(inventory, CookingPotBlockEntity.CONTAINER_SLOT, 134, 18) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                if (stack.isEmpty() || !stack.is(ModTags.Items.SERVING_CONTAINERS)) {
                    return false;
                }
                ItemStack expected = pot.getContainer();
                return expected.isEmpty() || ItemStack.isSameItem(expected, stack);
            }
        });
        replaceSlot(8, new CookingPotResultSlot(playerInventory.player, pot, inventory,
                CookingPotBlockEntity.OUTPUT_SLOT, 152, 18));
    }

    private void replaceSlot(int index, Slot slot) {
        slot.index = index;
        this.slots.set(index, slot);
    }

    private static final class PotContainer implements Container {
        private final CookingPotBlockEntity pot;

        private PotContainer(CookingPotBlockEntity pot) {
            this.pot = pot;
        }

        @Override
        public int getContainerSize() {
            return CookingPotBlockEntity.INVENTORY_SIZE;
        }

        @Override
        public boolean isEmpty() {
            for (int slot = 0; slot < getContainerSize(); slot++) {
                if (!pot.getInventory().getStackInSlot(slot).isEmpty()) return false;
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return pot.getInventory().getStackInSlot(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return pot.getInventory().extractItem(slot, amount, false);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack current = getItem(slot);
            return current.isEmpty()
                    ? ItemStack.EMPTY
                    : pot.getInventory().extractItem(slot, current.getCount(), false);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            pot.getInventory().setStackInSlot(slot, stack);
        }

        @Override
        public void setChanged() {
            // FD's ItemStackHandler invokes CookingPotBlockEntity.inventoryChanged
            // for every direct slot mutation; this view adds no separate state.
        }

        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(pot, player);
        }

        @Override
        public void clearContent() {
            for (int slot = 0; slot < getContainerSize(); slot++) {
                pot.getInventory().setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
    }
}

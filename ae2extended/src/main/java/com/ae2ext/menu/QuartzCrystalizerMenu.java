package com.ae2ext.menu;

import appeng.api.inventories.InternalInventory;
import appeng.api.upgrades.IUpgradeInventory;
import com.ae2ext.block.entity.QuartzCrystalizerBlockEntity;
import com.ae2ext.init.ModBlocks;
import com.ae2ext.init.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * Menu for the Quartz Crystalizer.
 * Slots:
 *  0     - input
 *  1, 2  - outputs
 *  3..6  - upgrade slots (Acceleration Cards)
 *  7..33 - player inventory + hotbar
 */
public class QuartzCrystalizerMenu extends AbstractContainerMenu {
    private final QuartzCrystalizerBlockEntity blockEntity;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    public QuartzCrystalizerMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, playerInv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(5));
    }

    public QuartzCrystalizerMenu(int id, Inventory playerInv, BlockEntity be, ContainerData data) {
        super(ModMenus.QUARTZ_CRYSTALIZER.get(), id);
        this.blockEntity = (QuartzCrystalizerBlockEntity) be;
        this.data = data;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

        // Machine slots
        addSlot(new SlotItemHandler(blockEntity.getInventory(), 0, 50, 35)); // input
        addSlot(new SlotItemHandler(blockEntity.getInventory(), 1, 112, 35) { // cluster out
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getInventory(), 2, 134, 35) { // block out
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // Upgrade slots (Acceleration Cards)
        IUpgradeInventory upgrades = blockEntity.getUpgrades();
        for (int i = 0; i < 4; i++) {
            addSlot(new UpgradeSlot(upgrades, i, 152, 8 + i * 18));
        }

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }

        addDataSlots(data);
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getMaxProgress() {
        return data.get(1);
    }

    public int getEnergy() {
        return data.get(2);
    }

    public int getMaxEnergy() {
        return data.get(3);
    }

    public int getSpeedCards() {
        return data.get(4);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();

            // Machine slots (0-2) + upgrade slots (3-6)
            if (index < 7) {
                if (!moveItemStackTo(stack, 7, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // From player inventory
                if (QuartzCrystalizerBlockEntity.isBuddingQuartz(stack)) {
                    if (!moveItemStackTo(stack, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (blockEntity.getUpgrades().isItemValid(0, stack)) {
                    // Try to place into upgrade slots
                    if (!moveItemStackTo(stack, 3, 7, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.QUARTZ_CRYSTALIZER.get());
    }

    /**
     * Simple Slot adapter for AE2 InternalInventory / IUpgradeInventory.
     */
    private static class UpgradeSlot extends Slot {
        private final InternalInventory inv;
        private final int invIndex;

        public UpgradeSlot(InternalInventory inv, int index, int x, int y) {
            super(new net.minecraft.world.SimpleContainer(0), 0, x, y); // dummy container
            this.inv = inv;
            this.invIndex = index;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return inv.isItemValid(invIndex, stack);
        }

        @Override
        public ItemStack getItem() {
            return inv.getStackInSlot(invIndex);
        }

        @Override
        public void set(ItemStack stack) {
            inv.setItemDirect(invIndex, stack);
            setChanged();
        }

        @Override
        public void setChanged() {
            // InternalInventory handles its own change notification via the callback
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public ItemStack remove(int amount) {
            ItemStack stack = inv.getStackInSlot(invIndex);
            if (stack.isEmpty()) return ItemStack.EMPTY;
            ItemStack result = stack.split(amount);
            inv.setItemDirect(invIndex, stack);
            return result;
        }

        @Override
        public boolean hasItem() {
            return !inv.getStackInSlot(invIndex).isEmpty();
        }
    }
}

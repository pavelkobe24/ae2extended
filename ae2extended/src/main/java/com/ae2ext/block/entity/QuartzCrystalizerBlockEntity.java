package com.ae2ext.block.entity;

import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import com.ae2ext.init.ModBlockEntities;
import com.ae2ext.init.ModItems;
import com.ae2ext.menu.QuartzCrystalizerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Machine that consumes energy and converts any AE2 budding quartz block
 * into Certus Quartz Clusters + Certus Quartz Blocks ("true quartz").
 *
 * Supports AE2 Acceleration Cards (up to 4) and auto-export of outputs
 * into adjacent inventories.
 *
 * Slots:
 *  0 - input (budding quartz variants)
 *  1 - output cluster
 *  2 - output block
 */
public class QuartzCrystalizerBlockEntity extends BlockEntity implements MenuProvider, IUpgradeableObject {

    public static final int ENERGY_CAPACITY = 100_000;
    public static final int ENERGY_PER_OPERATION = 2_000;
    public static final int PROCESS_TIME = 100; // ticks at 0 speed cards

    private final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == 0) {
                return isBuddingQuartz(stack);
            }
            return false; // outputs are extract-only
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }
    };

    private final EnergyStorage energy = new EnergyStorage(ENERGY_CAPACITY, 2000, 2000) {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int r = super.receiveEnergy(maxReceive, simulate);
            if (r > 0 && !simulate) setChanged();
            return r;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            int e = super.extractEnergy(maxExtract, simulate);
            if (e > 0 && !simulate) setChanged();
            return e;
        }
    };

    /** AE2 upgrade inventory – accepts Speed Cards (registered via Upgrades.add). */
    private final IUpgradeInventory upgrades;

    private int progress = 0;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> getCurrentProcessTime();
                case 2 -> energy.getEnergyStored();
                case 3 -> ENERGY_CAPACITY;
                case 4 -> upgrades.getInstalledUpgrades(AEItems.SPEED_CARD);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) progress = value;
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public QuartzCrystalizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.QUARTZ_CRYSTALIZER.get(), pos, state);
        // 4 upgrade slots, only Speed Cards are accepted (via Upgrades.add registration)
        this.upgrades = UpgradeInventories.forMachine(ModItems.QUARTZ_CRYSTALIZER, 4, this::setChanged);
    }

    // ─── IUpgradeableObject ───────────────────────────────────────────────────

    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    // ─── Accessors ────────────────────────────────────────────────────────────

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public ContainerData getData() {
        return data;
    }

    /**
     * Speed factor based on installed Acceleration Cards.
     * Mirrors AE2 Inscriber scaling (roughly):
     * 0 cards → 1×, 1 → 2×, 2 → 3×, 3 → 5×, 4 → 10×
     */
    public int getSpeedFactor() {
        return switch (upgrades.getInstalledUpgrades(AEItems.SPEED_CARD)) {
            case 1 -> 2;
            case 2 -> 3;
            case 3 -> 5;
            case 4 -> 10;
            default -> 1;
        };
    }

    /**
     * Max progress value. Progress increases by speedFactor each tick,
     * so effective duration ≈ PROCESS_TIME / speedFactor ticks.
     */
    public int getCurrentProcessTime() {
        return PROCESS_TIME;
    }

    // ─── Tick ─────────────────────────────────────────────────────────────────

    public static void serverTick(Level level, BlockPos pos, BlockState state, QuartzCrystalizerBlockEntity be) {
        be.tick();
    }

    private void tick() {
        if (level == null || level.isClientSide) return;

        // 1. Auto-export outputs into adjacent inventories
        tryAutoExport();

        // 2. Processing
        ItemStack input = inventory.getStackInSlot(0);
        ItemStack clusterResult = getClusterOutput(input);

        if (input.isEmpty() || clusterResult.isEmpty()) {
            if (progress > 0) {
                progress = 0;
                setChanged();
            }
            return;
        }

        ItemStack clusterOut = inventory.getStackInSlot(1);
        ItemStack blockOut = inventory.getStackInSlot(2);
        ItemStack blockResult = new ItemStack(AEBlocks.QUARTZ_BLOCK.asItem(), 1);

        if (!canInsertClusterOutput(clusterResult) || !canInsert(blockOut, blockResult)) {
            return;
        }

        int processTime = getCurrentProcessTime();
        int speedFactor = getSpeedFactor();

        // Energy cost scales with speed so faster processing costs more FE per tick
        int energyStep = Math.max(1, (ENERGY_PER_OPERATION * speedFactor) / PROCESS_TIME);
        if (energy.getEnergyStored() < energyStep) {
            return;
        }

        energy.extractEnergy(energyStep, false);
        progress += speedFactor;

        if (progress >= processTime) {
            progress = 0;
            inventory.extractItem(0, 1, false);

            if (clusterOut.isEmpty()) {
                inventory.setStackInSlot(1, clusterResult.copy());
            } else {
                clusterOut.grow(clusterResult.getCount());
                inventory.setStackInSlot(1, clusterOut);
            }

            if (blockOut.isEmpty()) {
                inventory.setStackInSlot(2, blockResult.copy());
            } else {
                blockOut.grow(blockResult.getCount());
                inventory.setStackInSlot(2, blockOut);
            }
        }
        setChanged();
    }

    /**
     * Pushes items from output slots (1 & 2) into any adjacent inventory.
     * Runs every tick when there is something to export.
     */
    private void tryAutoExport() {
        for (int slot : new int[]{1, 2}) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;

            for (Direction dir : Direction.values()) {
                BlockPos neighbor = worldPosition.relative(dir);
                IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, neighbor, dir.getOpposite());
                if (target == null) continue;

                ItemStack remaining = ItemHandlerHelper.insertItem(target, stack.copy(), false);
                if (remaining.getCount() < stack.getCount()) {
                    inventory.setStackInSlot(slot, remaining);
                    setChanged();
                    if (remaining.isEmpty()) break;
                    stack = remaining;
                }
            }
        }
    }

    // ─── Recipe helpers ───────────────────────────────────────────────────────

    private ItemStack getClusterOutput(ItemStack input) {
        if (input.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Item item = input.getItem();
        if (item == AEBlocks.FLAWLESS_BUDDING_QUARTZ.asItem()) {
            return AEBlocks.QUARTZ_CLUSTER.stack(16);
        }
        if (item == AEBlocks.FLAWED_BUDDING_QUARTZ.asItem()) {
            return AEBlocks.QUARTZ_CLUSTER.stack(12);
        }
        if (item == AEBlocks.CHIPPED_BUDDING_QUARTZ.asItem()) {
            return AEBlocks.QUARTZ_CLUSTER.stack(8);
        }
        if (item == AEBlocks.DAMAGED_BUDDING_QUARTZ.asItem()) {
            return AEBlocks.QUARTZ_CLUSTER.stack(4);
        }
        return ItemStack.EMPTY;
    }

    private boolean canInsertClusterOutput(ItemStack result) {
        if (result.isEmpty()) {
            return false;
        }
        ItemStack currentOutput = inventory.getStackInSlot(1);
        if (currentOutput.isEmpty()) {
            return result.getCount() <= 64;
        }
        return ItemStack.isSameItemSameComponents(currentOutput, result)
                && currentOutput.getCount() + result.getCount() <= 64;
    }

    private static boolean canInsert(ItemStack existing, ItemStack toInsert) {
        if (existing.isEmpty()) return true;
        if (!ItemStack.isSameItemSameComponents(existing, toInsert)) return false;
        return existing.getCount() + toInsert.getCount() <= existing.getMaxStackSize();
    }

    /**
     * Accepts any AE2 budding quartz variant (flawless, flawed, chipped, damaged).
     */
    public static boolean isBuddingQuartz(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Block block = Block.byItem(stack.getItem());
        return block == AEBlocks.FLAWLESS_BUDDING_QUARTZ.block()
                || block == AEBlocks.FLAWED_BUDDING_QUARTZ.block()
                || block == AEBlocks.CHIPPED_BUDDING_QUARTZ.block()
                || block == AEBlocks.DAMAGED_BUDDING_QUARTZ.block();
    }

    // ─── NBT ──────────────────────────────────────────────────────────────────

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Progress", progress);
        upgrades.writeToNBT(tag, "upgrades", registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        if (tag.contains("Energy")) {
            int target = tag.getInt("Energy");
            energy.extractEnergy(energy.getEnergyStored(), false);
            energy.receiveEnergy(target, false);
        }
        progress = tag.getInt("Progress");
        upgrades.readFromNBT(tag, "upgrades", registries);
    }

    // ─── Menu / drops ─────────────────────────────────────────────────────────

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.ae2ext.quartz_crystalizer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new QuartzCrystalizerMenu(id, playerInv, this, data);
    }

    /** Called by the block when broken so upgrade cards drop. */
    public void addDrops(List<ItemStack> drops) {
        for (ItemStack upgrade : upgrades) {
            if (!upgrade.isEmpty()) {
                drops.add(upgrade.copy());
            }
        }
    }

    public void clearUpgrades() {
        upgrades.clear();
    }

    // Capability helpers for energy & items
    public IEnergyStorage getEnergyCapability(@Nullable Direction side) {
        return energy;
    }

    public ItemStackHandler getItemCapability(@Nullable Direction side) {
        return inventory;
    }
}

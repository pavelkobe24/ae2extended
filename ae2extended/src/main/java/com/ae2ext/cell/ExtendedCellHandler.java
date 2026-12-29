package com.ae2ext.cell;

import appeng.api.config.Actionable;
import appeng.api.config.FuzzyMode;
import appeng.api.config.IncludeExclude;
import appeng.api.ids.AEComponents;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.core.definitions.AEItems;
import appeng.core.localization.Tooltips;
import appeng.items.storage.StorageCellTooltipComponent;
import appeng.util.ConfigInventory;
import appeng.util.prioritylist.FuzzyPriorityList;
import appeng.util.prioritylist.IPartitionList;
import appeng.util.prioritylist.PrecisePriorityList;
import it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ExtendedCellHandler implements ICellHandler {
    public static final ExtendedCellHandler INSTANCE = new ExtendedCellHandler();

    @Override
    public boolean isCell(ItemStack is) {
        return !is.isEmpty() && is.getItem() instanceof ExtendedStorageCell;
    }

    @Override
    public @Nullable StorageCell getCellInventory(ItemStack is, @Nullable ISaveProvider container) {
        if (is.getItem() instanceof ExtendedStorageCell cellItem) {
            return new ExtendedCellInventory(cellItem, is, container);
        }
        return null;
    }

    public void addCellInformationToTooltip(ItemStack is, List<Component> lines) {
        if (getCellInventory(is, null) instanceof ExtendedCellInventory inv) {
            lines.add(Tooltips.bytesUsed(inv.getUsedBytes(), inv.getTotalBytes()));
            lines.add(Tooltips.typesUsed(inv.getStoredTypes(), inv.getMaxTypes()));
        }
    }

    public Optional<TooltipComponent> getTooltipImage(ItemStack is) {
        if (getCellInventory(is, null) instanceof ExtendedCellInventory inv) {
            List<GenericStack> content = new ArrayList<>();
            int count = 0;
            for (Object2LongMap.Entry<AEKey> entry : inv.storedAmounts.object2LongEntrySet()) {
                if (count++ >= 5) break;
                content.add(new GenericStack(entry.getKey(), entry.getLongValue()));
            }
            boolean hasMore = inv.storedAmounts.size() > 5;
            return Optional.of(new StorageCellTooltipComponent(
                    Collections.emptyList(),
                    content,
                    hasMore,
                    true
            ));
        }
        return Optional.empty();
    }

    private static class ExtendedCellInventory implements StorageCell {
        private final ExtendedStorageCell cellType;
        private final ItemStack stack;
        @Nullable
        private final ISaveProvider container;
        private final Object2LongMap<AEKey> storedAmounts = new Object2LongLinkedOpenHashMap<>();
        private final IPartitionList partitionList;
        private final IncludeExclude partitionMode;
        private boolean isPersisted = true;

        public ExtendedCellInventory(ExtendedStorageCell cellType, ItemStack stack, @Nullable ISaveProvider container) {
            this.cellType = cellType;
            this.stack = stack;
            this.container = container;

            List<GenericStack> content = stack.get(AEComponents.STORAGE_CELL_INV);
            if (content != null) {
                for (GenericStack gs : content) {
                    if (gs != null && gs.what() != null && gs.amount() > 0) {
                        storedAmounts.put(gs.what(), gs.amount());
                    }
                }
            }

            ConfigInventory config = cellType.getConfigInventory(stack);
            IUpgradeInventory upgrades = cellType.getUpgrades(stack);
            boolean hasInverter = upgrades.isInstalled(AEItems.INVERTER_CARD);
            boolean hasFuzzy = upgrades.isInstalled(AEItems.FUZZY_CARD);

            this.partitionMode = hasInverter ? IncludeExclude.BLACKLIST : IncludeExclude.WHITELIST;
            KeyCounter configList = new KeyCounter();
            for (int i = 0; i < config.size(); i++) {
                AEKey key = config.getKey(i);
                if (key != null) {
                    configList.add(key, 1);
                }
            }

            if (configList.isEmpty()) {
                this.partitionList = null;
            } else if (hasFuzzy) {
                FuzzyMode fuzzyMode = cellType.getFuzzyMode(stack);
                this.partitionList = new FuzzyPriorityList(configList, fuzzyMode);
            } else {
                this.partitionList = new PrecisePriorityList(configList);
            }
        }

        public long getTotalBytes() {
            return (long) cellType.getBytes(stack);
        }

        public int getBytesPerType() {
            return cellType.getBytesPerType(stack);
        }

        public int getMaxTypes() {
            return cellType.getTotalTypes(stack);
        }

        public int getStoredTypes() {
            return storedAmounts.size();
        }

        private AEKeyType getKeyType() {
            return cellType.getKeyType();
        }

        public long getUsedBytes() {
            long itemBytes = 0;
            int amountPerByte = getKeyType().getAmountPerByte();
            for (long amount : storedAmounts.values()) {
                itemBytes += (amount + amountPerByte - 1) / amountPerByte;
            }
            return itemBytes + (long) storedAmounts.size() * getBytesPerType();
        }

        private long getRemainingItemCountForKey(AEKey key) {
            long totalBytes = getTotalBytes();
            long usedBytes = getUsedBytes();
            boolean isNewType = !storedAmounts.containsKey(key);

            if (isNewType) {
                if (storedAmounts.size() >= getMaxTypes()) {
                    return 0;
                }
                usedBytes += getBytesPerType();
            }

            long freeBytes = totalBytes - usedBytes;
            if (freeBytes <= 0) {
                return 0;
            }

            int amountPerByte = getKeyType().getAmountPerByte();
            long currentAmount = storedAmounts.getLong(key);
            long currentAllocatedBytes = (currentAmount + amountPerByte - 1) / amountPerByte;
            long maxAmountInFreeBytes = (freeBytes + currentAllocatedBytes) * amountPerByte;
            return Math.max(0, maxAmountInFreeBytes - currentAmount);
        }

        @Override
        public CellState getStatus() {
            if (storedAmounts.isEmpty()) {
                return CellState.EMPTY;
            }
            if (getUsedBytes() >= getTotalBytes()) {
                return CellState.FULL;
            }
            if (storedAmounts.size() >= getMaxTypes()) {
                return CellState.TYPES_FULL;
            }
            return CellState.NOT_EMPTY;
        }

        @Override
        public double getIdleDrain() {
            return cellType.getIdleDrain();
        }

        @Override
        public void persist() {
            if (isPersisted) return;
            if (storedAmounts.isEmpty()) {
                stack.remove(AEComponents.STORAGE_CELL_INV);
            } else {
                List<GenericStack> list = new ArrayList<>(storedAmounts.size());
                for (Object2LongMap.Entry<AEKey> entry : storedAmounts.object2LongEntrySet()) {
                    list.add(new GenericStack(entry.getKey(), entry.getLongValue()));
                }
                stack.set(AEComponents.STORAGE_CELL_INV, list);
            }
            isPersisted = true;
        }

        private void saveChanges() {
            isPersisted = false;
            if (container != null) {
                container.saveChanges();
            } else {
                persist();
            }
        }

        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (amount <= 0 || what.getType() != getKeyType()) {
                return 0;
            }
            if (partitionList != null && !partitionList.matchesFilter(what, partitionMode)) {
                return 0;
            }

            long canInsert = getRemainingItemCountForKey(what);
            if (canInsert <= 0) {
                return 0;
            }

            long toInsert = Math.min(amount, canInsert);
            if (mode == Actionable.MODULATE) {
                storedAmounts.put(what, storedAmounts.getLong(what) + toInsert);
                saveChanges();
            }
            return toInsert;
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            long current = storedAmounts.getLong(what);
            if (current <= 0 || amount <= 0) {
                return 0;
            }

            long toExtract = Math.min(amount, current);
            if (mode == Actionable.MODULATE) {
                if (toExtract >= current) {
                    storedAmounts.removeLong(what);
                } else {
                    storedAmounts.put(what, current - toExtract);
                }
                saveChanges();
            }
            return toExtract;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            for (Object2LongMap.Entry<AEKey> entry : storedAmounts.object2LongEntrySet()) {

                out.add(entry.getKey(), entry.getLongValue());
            }
        }

        @Override
        public Component getDescription() {
            return stack.getHoverName();
        }
    }
}

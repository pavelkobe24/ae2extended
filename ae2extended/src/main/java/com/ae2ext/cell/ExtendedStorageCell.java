package com.ae2ext.cell;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import java.util.Optional;
import appeng.api.config.FuzzyMode;
import appeng.api.ids.AEComponents;
import appeng.api.stacks.AEKeyType;
import appeng.api.storage.cells.IBasicCellItem;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.items.AEBaseItem;
import appeng.items.contents.CellConfig;
import appeng.util.ConfigInventory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.Set;

public class ExtendedStorageCell extends AEBaseItem implements IBasicCellItem {
    private final double idleDrain;
    private final int totalBytes;
    private final int bytesPerType;
    private final int totalTypes;
    private final AEKeyType keyType;

    public ExtendedStorageCell(Properties properties, double idleDrain, int kilobytes, int bytesPerType, int totalTypes, AEKeyType keyType) {
        super(properties.stacksTo(1));
        this.idleDrain = idleDrain;
        this.totalBytes = kilobytes * 1024;
        this.bytesPerType = bytesPerType;
        this.totalTypes = totalTypes;
        this.keyType = keyType;
    }

    @Override
    public AEKeyType getKeyType() {
        return this.keyType;
    }

    @Override
    public int getBytes(ItemStack cellItem) {
        return this.totalBytes;
    }

    @Override
    public int getBytesPerType(ItemStack cellItem) {
        return this.bytesPerType;
    }

    @Override
    public int getTotalTypes(ItemStack cellItem) {
        return this.totalTypes; // 127
    }

    @Override
    public double getIdleDrain() {
        return this.idleDrain;
    }

    /**
     * Важно: возвращаем false, чтобы стандартный BasicCellHandler AE2
     * не перехватывал наши ячейки. Обработкой занимается только ExtendedCellHandler,
     * а LED в драйве берёт статус из нашего getStatus().
     */
    @Override
    public boolean isStorageCell(ItemStack i) {
        return false;
    }

    @Override
    public boolean isEditable(ItemStack is) {
        return true;
    }

    @Override
    public ConfigInventory getConfigInventory(ItemStack is) {
        // Верстак ячеек AE2 поддерживает максимум 63 слота разметки (от 1 до 63)
        return CellConfig.create(Set.of(this.keyType), is, Math.min(this.totalTypes, 63));
    }

    @Override
    public FuzzyMode getFuzzyMode(ItemStack is) {
        return is.getOrDefault(AEComponents.STORAGE_CELL_FUZZY_MODE, FuzzyMode.IGNORE_ALL);
    }

    @Override
    public void setFuzzyMode(ItemStack is, FuzzyMode fzMode) {
        is.set(AEComponents.STORAGE_CELL_FUZZY_MODE, fzMode);
    }

    @Override
    public IUpgradeInventory getUpgrades(ItemStack is) {
        return UpgradeInventories.forItem(is, 4);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ExtendedCellHandler.INSTANCE.addCellInformationToTooltip(stack, lines);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return ExtendedCellHandler.INSTANCE.getTooltipImage(stack);
    }
}

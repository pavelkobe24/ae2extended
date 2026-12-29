package com.ae2ext.cell;

import appeng.api.storage.StorageCells;

public final class CellRegistration {
    private CellRegistration() {}

    public static void register() {
        StorageCells.addCellHandler(ExtendedCellHandler.INSTANCE);
    }
}

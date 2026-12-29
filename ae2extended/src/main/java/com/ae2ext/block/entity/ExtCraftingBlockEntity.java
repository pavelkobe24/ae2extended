package com.ae2ext.block.entity;

import java.lang.reflect.Field;
import java.util.EnumSet;
import java.util.Set;

import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.orientation.BlockOrientation;
import appeng.blockentity.crafting.CraftingBlockEntity;
import com.google.common.collect.Multimap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Crafting unit that always exposes all sides and actively merges into
 * neighboring powered grids via {@link GridHelper#createConnection}.
 */
public class ExtCraftingBlockEntity extends CraftingBlockEntity {

    private static final EnumSet<Direction> ALL = EnumSet.allOf(Direction.class);
    private static Field machinesField;

    static {
        try {
            Class<?> gridClass = Class.forName("appeng.me.Grid");
            machinesField = gridClass.getDeclaredField("machines");
            machinesField.setAccessible(true);
        } catch (Exception e) {
            machinesField = null;
        }
    }

    public ExtCraftingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
        return ALL;
    }

    @Override
    public void onReady() {
        super.onReady();
        getMainNode().setExposedOnSides(ALL);
        tryConnectNeighbors();
        registerUnderParentClass();
    }

    private void registerUnderParentClass() {
        if (machinesField == null) return;
        var node = getMainNode().getNode();
        if (node == null) return;
        var grid = node.getGrid();
        if (grid == null) return;
        try {
            @SuppressWarnings("unchecked")
            Multimap<Class<?>, IGridNode> machines =
                    (Multimap<Class<?>, IGridNode>) machinesField.get(grid);
            if (!machines.containsEntry(CraftingBlockEntity.class, node)) {
                machines.put(CraftingBlockEntity.class, node);
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Directly connect our node to any adjacent CraftingBlockEntity node
     * that is already online. Uses GridHelper.createConnection so we don't
     * depend on InWorldGridNode.findConnections side-exposure quirks.
     */
    private void tryConnectNeighbors() {
        if (!(level instanceof ServerLevel)) return;
        var ourNode = getMainNode().getNode();
        if (ourNode == null) return;

        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = worldPosition.relative(dir);
            BlockEntity be = level.getBlockEntity(neighborPos);
            if (!(be instanceof CraftingBlockEntity other)) continue;

            var otherManaged = other.getMainNode();
            if (!otherManaged.isReady()) continue;
            var otherNode = otherManaged.getNode();
            if (otherNode == null) continue;

            // Only try if one side is online and the other isn't, or both offline
            // (merge into same grid). Skip if already same grid.
            var ourGrid = ourNode.getGrid();
            var otherGrid = otherNode.getGrid();
            if (ourGrid != null && ourGrid == otherGrid) continue;

            try {
                GridHelper.createConnection(ourNode, otherNode);
            } catch (IllegalStateException alreadyConnected) {
                // already linked — fine
            } catch (Exception ignored) {
            }
        }

        // Also try connecting to any adjacent in-world ME node (cables, etc.)
        // by ensuring sides are exposed so findConnections can reach them
        getMainNode().setExposedOnSides(ALL);
    }

    public void tickConnect() {
        if (level == null || level.isClientSide()) return;
        var managed = getMainNode();
        if (!managed.isReady()) return;

        managed.setExposedOnSides(ALL);

        if (!managed.isOnline()) {
            tryConnectNeighbors();
        } else {
            registerUnderParentClass();
        }
    }
}

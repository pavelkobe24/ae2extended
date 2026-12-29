# AE2 Extended Cells

**Addon for Applied Energistics 2 (AE2) 19.2.x on Minecraft 1.21.1 (NeoForge)**

Extends AE2 with higher-capacity storage cells (including 127-type item cells), larger crafting CPU components, multi-threaded co-processors, and a new machine — the **Quartz Crystalizer**.

**Mod ID:** `ae2ext`  
**Version:** 1.0.0  
**License:** MIT  
**Authors:** AE2 Extended

---

## Dependencies

| Mod          | Version          | Required |
|--------------|------------------|----------|
| Minecraft    | 1.21.1           | Yes      |
| NeoForge     | ≥ 21.1.169       | Yes      |
| Applied Energistics 2 | ≥ 19.2.0 | Yes      |
| JEI          | ≥ 19.21.0        | Optional (client) |

Place the mod JAR in the `mods` folder together with AE2 (and JEI if desired).

---

## Features

### 1. Storage Components

Reimplemented standard tiers + new high-end tiers for consistency and compatibility:

| Component              | Size   |
|------------------------|--------|
| 1k ME Storage Component   | 1k  |
| 4k ME Storage Component   | 4k  |
| 16k ME Storage Component  | 16k |
| 64k ME Storage Component  | 64k |
| 256k ME Storage Component | 256k |
| **1024k ME Storage Component** | **1024k** |

**Crafting (1024k example):**  
Same pattern as vanilla AE2 higher tiers — previous component + Calculation Processor + Quartz Glass / Sky Stone Dust.

Conversion recipes allow free conversion between AE2 and AE2 Extended components of the same size (shapeless).

### 2. Item Storage Cells (127 types)

| Cell                          | Capacity | Types | Idle Drain |
|-------------------------------|----------|-------|------------|
| 1k ME Item Storage Cell       | 1k       | 127   | 0.5        |
| 4k ME Item Storage Cell       | 4k       | 127   | 1.0        |
| 16k ME Item Storage Cell      | 16k      | 127   | 1.5        |
| 64k ME Item Storage Cell      | 64k      | 127   | 2.0        |
| 256k ME Item Storage Cell     | 256k     | 127   | 2.5        |
| 1024k ME Item Storage Cell    | 1024k    | 127   | 3.5        |
| 1024k ME Item Storage Cell (63 types) | 1024k | 63 | — |

**Crafting (shapeless):**  
`Item Cell Housing` + **2×** matching Storage Component (+ Engineering Processor on some tiers).

These cells use a custom handler (`ExtendedStorageCell` + `ExtendedCellHandler`) so they correctly support **127 item types** while remaining fully compatible with AE2 drives, cell workbench, and auto-crafting.

### 3. Fluid Storage Cells (36 types)

| Cell                          | Capacity | Types | Idle Drain |
|-------------------------------|----------|-------|------------|
| 1k ME Fluid Storage Cell      | 1k       | 36    | 0.5        |
| 4k ME Fluid Storage Cell      | 4k       | 36    | 1.0        |
| 16k ME Fluid Storage Cell     | 16k      | 36    | 1.5        |
| 64k ME Fluid Storage Cell     | 64k      | 36    | 2.0        |
| 256k ME Fluid Storage Cell    | 256k     | 36    | 2.5        |
| 1024k ME Fluid Storage Cell   | 1024k    | 36    | 3.5        |

**Crafting (shapeless):**  
`Fluid Cell Housing` + **2×** matching Storage Component.

### 4. Crafting CPU Components

| Block                         | Function                          |
|-------------------------------|-----------------------------------|
| **1024k Crafting Storage**    | 1024k bytes of crafting storage   |
| **2× Crafting Co-Processing Unit** | 2 accelerator threads          |
| **4× Crafting Co-Processing Unit** | 4 accelerator threads          |
| **8× Crafting Co-Processing Unit** | 8 accelerator threads          |

- Crafting Storage: `Crafting Unit` + `1024k ME Storage Component` (shapeless)
- Accelerators use the same multiblock system as vanilla AE2 (max 16 threads per block is respected by AE2)

### 5. Quartz Crystalizer

A machine that processes **any AE2 Budding Quartz** block into Certus Quartz resources using Forge Energy (FE).

**Recipe (shaped):**
```
Q E Q
F A F
I I I
```
- `Q` = Quartz Glass  
- `E` = Engineering Processor  
- `F` = Fluix Block  
- `A` = Energy Acceptor  
- `I` = Iron Ingot  

**Operation:**
- **Input:** Any Budding Quartz (Flawless / Flawed / Chipped / Damaged)
- **Output:** 4× Certus Quartz Cluster + 1× Certus Quartz Block
- **Energy:** 2 000 FE per operation
- **Base time:** 100 ticks (~5 seconds)
- **Energy capacity:** 100 000 FE
- **Upgrades:** Up to **4 Acceleration Cards** (Speed Cards)

**Speed scaling (Acceleration Cards):**

| Cards | Speed Factor | Approx. time |
|-------|--------------|--------------|
| 0     | 1×           | ~5.0 s       |
| 1     | 2×           | ~2.5 s       |
| 2     | 3×           | ~1.7 s       |
| 3     | 5×           | ~1.0 s       |
| 4     | 10×          | ~0.5 s       |

- Automatically exports outputs to adjacent inventories.
- Right-click to open GUI (input, two output slots, energy bar, upgrade slots).
- Supports AE2 upgrade system.

---

## Auto-Crafting with AE2

All cell and component recipes are standard Minecraft JSON recipes (shapeless / shaped).

1. Open a **Pattern Encoding Terminal**.
2. Place the finished cell (or ingredients) and encode a **Crafting Pattern**.
3. Insert the pattern into a Molecular Assembler or Pattern Provider.

To fully automate the chain, also encode the component upgrade recipes (`1k → 4k → 16k → … → 1024k`).

---

## JEI Integration

- All crafting recipes appear automatically.
- Custom JEI plugin (`AE2ExtJeiPlugin`) adds informational entries for:
  - Quartz Crystalizer
  - 127-type item cells
  - 63-type item cell
  - Fluid cells
- JEI is optional.

---

## Building from Source

**Requirements:**
- JDK 21
- ≥ 8 GB RAM recommended for the first NeoGradle run

```bash
cd ae2extended   # or the folder containing build.gradle
./gradlew build
```

Output JAR:
```
build/libs/ae2extended-1.0.0.jar
```

---

## Project Structure (overview)

```
com.ae2ext
├── AE2Extended.java              # Main mod class
├── block/
│   ├── QuartzCrystalizerBlock
│   └── crafting/ExtCraftingUnitType
├── block/entity/
│   ├── QuartzCrystalizerBlockEntity
│   └── ExtCraftingBlockEntity
├── cell/
│   ├── ExtendedStorageCell       # 127-type item cells
│   ├── ExtendedCellHandler
│   └── CellRegistration
├── client/                       # Models, client setup
├── init/                         # Registries (blocks, items, BEs, menus, tabs)
├── menu/                         # Quartz Crystalizer GUI
└── jei/                          # JEI plugin & categories
```

---

## Notes & Compatibility

- Item cells with 127 types intentionally return `isStorageCell() = false` so AE2’s default handler does not interfere; the custom `ExtendedCellHandler` takes over.
- Cell Workbench supports up to 63 partition slots (AE2 limit); the extra types beyond 63 still work for storage.
- Fully compatible with AE2 auto-crafting, drives, and upgrades.
- Creative tab: **AE2 Extended**.

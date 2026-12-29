package com.ae2ext.menu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class QuartzCrystalizerScreen extends AbstractContainerScreen<QuartzCrystalizerMenu> {

    public QuartzCrystalizerScreen(QuartzCrystalizerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        // 1. Объёмная панель GUI в стиле Minecraft
        drawPanel(graphics, x, y, imageWidth, imageHeight);

        // 2. Слоты машины (вход + 2 выхода)
        drawSlotBox(graphics, x + 50, y + 35);
        drawSlotBox(graphics, x + 112, y + 35);
        drawSlotBox(graphics, x + 134, y + 35);

        // 3. Слоты апгрейдов (Acceleration Cards) справа
        for (int i = 0; i < 4; i++) {
            drawSlotBox(graphics, x + 152, y + 8 + i * 18);
        }

        // 4. Сетка инвентаря игрока (3x9) и хотбар (1x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 8 + col * 18, y + 84 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 8 + col * 18, y + 142);
        }

        // 5. Стрелка прогресса между слотами (x+76, y+36)
        int arrowX = x + 76;
        int arrowY = y + 36;
        drawArrow(graphics, arrowX, arrowY, 0xFF8B8B8B);

        int progress = menu.getProgress();
        int max = Math.max(1, menu.getMaxProgress());
        if (progress > 0) {
            int fillWidth = Math.min(24, (int) (24f * progress / max));
            graphics.enableScissor(arrowX, arrowY, arrowX + fillWidth, arrowY + 15);
            drawArrow(graphics, arrowX, arrowY, 0xFF00AAFF);
            graphics.disableScissor();
        }

        // 6. Шкала энергии слева (x+12, y+17, размер 12x52)
        int energyX = x + 12;
        int energyY = y + 17;
        int energyW = 12;
        int energyH = 52;
        graphics.fill(energyX - 1, energyY - 1, energyX + energyW + 1, energyY + energyH + 1, 0xFF373737);
        graphics.fill(energyX, energyY, energyX + energyW + 1, energyY + energyH + 1, 0xFFFFFFFF);
        graphics.fill(energyX, energyY, energyX + energyW, energyY + energyH, 0xFF222222);

        int energy = menu.getEnergy();
        int maxEnergy = Math.max(1, menu.getMaxEnergy());
        int filledHeight = (int) ((float) energyH * energy / maxEnergy);
        if (filledHeight > 0) {
            graphics.fillGradient(
                    energyX,
                    energyY + (energyH - filledHeight),
                    energyX + energyW,
                    energyY + energyH,
                    0xFFFF4444,
                    0xFFAA0000
            );
        }
    }

    private void drawPanel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 1, y, x + w - 1, y + h, 0xFF000000);
        g.fill(x, y + 1, x + w, y + h - 1, 0xFF000000);
        g.fill(x + 1, y + 1, x + w - 2, y + h - 2, 0xFFFFFFFF);
        g.fill(x + 2, y + 2, x + w - 1, y + h - 1, 0xFF555555);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFFC6C6C6);
    }

    private void drawSlotBox(GuiGraphics g, int slotX, int slotY) {
        int bx = slotX - 1;
        int by = slotY - 1;
        g.fill(bx, by, bx + 18, by + 18, 0xFF373737);
        g.fill(bx + 1, by + 1, bx + 18, by + 18, 0xFFFFFFFF);
        g.fill(bx + 1, by + 1, bx + 17, by + 17, 0xFF8B8B8B);
    }

    private void drawArrow(GuiGraphics g, int x, int y, int color) {
        g.fill(x, y + 5, x + 16, y + 10, color);
        for (int i = 0; i < 8; i++) {
            g.fill(x + 16 + i, y + i, x + 17 + i, y + 15 - i, color);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        if (mouseX >= x + 11 && mouseX <= x + 25 && mouseY >= y + 16 && mouseY <= y + 70) {
            graphics.renderTooltip(font,
                    Component.literal(String.format("%,d / %,d FE", menu.getEnergy(), menu.getMaxEnergy())),
                    mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }
}

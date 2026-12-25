
package net.nilas.testmod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.nilas.testmod.menu.SolariumAltarMenu;

public class SolariumAltarScreen extends AbstractContainerScreen<SolariumAltarMenu> {

    public SolariumAltarScreen(
            SolariumAltarMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);

        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        int left = (width - imageWidth) / 2;
        int top = (height - imageHeight) / 2;

        // Main background
        graphics.fill(
                left, top,
                left + 176, top + 166,
                0xFF20252B
        );

        graphics.fill(
                left + 3, top + 3,
                left + 173, top + 163,
                0xFF343B43
        );

        // Machine section
        graphics.fill(
                left + 7, top + 24,
                left + 169, top + 60,
                0xFF252B32
        );

        // Inventory section
        graphics.fill(
                left + 7, top + 76,
                left + 169, top + 158,
                0xFF252B32
        );

        // Machine slots
        drawSlot(graphics, left + 43, top + 34);
        drawSlot(graphics, left + 79, top + 34);
        drawSlot(graphics, left + 133, top + 34);

        // Player inventory slots (3 rows)
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                drawSlot(
                        graphics,
                        left + 7 + column * 18,
                        top + 83 + row * 18
                );
            }
        }

        // Hotbar slots
        for (int column = 0; column < 9; column++) {
            drawSlot(
                    graphics,
                    left + 7 + column * 18,
                    top + 141
            );
        }

        // Progress bar background
        int barX = left + 102;
        int barY = top + 35;
        int barWidth = 24;
        int barHeight = 16;

        graphics.fill(
                barX, barY,
                barX + barWidth, barY + barHeight,
                0xFF15191E
        );

        // Progress bar fill
        int progress = menu.getProgress();
        int maxProgress = menu.getMaxProgress();

        if (maxProgress > 0) {
            int fillWidth = Math.min(
                    barWidth,
                    progress * barWidth / maxProgress
            );

            if (fillWidth > 0) {
                graphics.fill(
                        barX, barY,
                        barX + fillWidth, barY + barHeight,
                        0xFFFFC533
                );
            }
        }
    }

    // Draws a visible inventory slot
    private void drawSlot(GuiGraphics graphics, int x, int y) {
        graphics.fill(
                x, y,
                x + 18, y + 18,
                0xFF15191E
        );

        graphics.fill(
                x + 1, y + 1,
                x + 17, y + 17,
                0xFF777F89
        );
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        graphics.drawString(
                font,
                title,
                8, 6,
                0xFFFFFF,
                false
        );

        graphics.drawString(
                font,
                "Inventory",
                8, 65,
                0xFFFFFF,
                false
        );
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}

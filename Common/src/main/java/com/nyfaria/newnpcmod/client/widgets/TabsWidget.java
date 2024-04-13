package com.nyfaria.newnpcmod.client.widgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class TabsWidget extends AbstractWidget {
    private OnClickTab onClickTab;
    private int tabSize;
    private int tabCount;
    private String[] tabNames;
    private int selectedTab = 0;

    public TabsWidget(int pX, int pY, int tabWidth, int pHeight, Component pMessage, OnClickTab onClickTab, String... tabNames) {
        super(pX, pY, tabWidth * tabNames.length, pHeight, pMessage);
        this.onClickTab = onClickTab;
        this.tabSize = tabWidth;
        this.tabCount = tabNames.length;
        this.tabNames = tabNames;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int i, int i1, float v) {
        for (int j = 0; j < this.width; j += tabSize) {
            int color = j/tabSize == selectedTab ? -1 : -6250336;
            guiGraphics.fill(j, 0, j + tabSize, this.height, color);
            guiGraphics.fill(j + 1, 1, j + tabSize - 1, this.height + (j/tabSize == selectedTab ? 3 : 0) , 0xFF000000);
        }
        for (int j = 0; j < tabCount; j++) {
            int color = j == selectedTab ? -1 : -6250336;
            guiGraphics.drawCenteredString(Minecraft.getInstance().font, tabNames[j], j * tabSize + tabSize / 2, this.height / 2 - 4, color);
        }

    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        int i = (int) mouseX;
        if (i < this.width && i > 0) {
            int j = i / tabSize;
            if (j != selectedTab) {
                selectedTab = j;
                onClickTab.onClick(j);
            }
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {

    }

    public interface OnClickTab {
        void onClick(int tab);
    }
}

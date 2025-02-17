package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class FlexButtonLayout<T extends GuiEventListener> extends ParentWidget<T> {
   private List<Row> rows = new ArrayList();

   public FlexButtonLayout(@Nullable T parent, int pX, int pY, int pWidth, int pHeight, Component pMessage) {
      super(parent, pX, pY, pWidth, pHeight, pMessage);
   }

   public List<FlexButtonLayout.Row> getButtons() {
      return this.rows;
   }

   public void init(boolean rebuild) {
   }

   public void addButton(Button button) {
      this.addRenderableWidget(button);

      for(int i = 0; i < this.rows.size(); ++i) {
         FlexButtonLayout.Row row = (FlexButtonLayout.Row)this.rows.get(i);
         if (row.getCurrentWidth() + button.getWidth() < this.width) {
            button.setY(this.getY() + i * 19);
            button.setX(this.getX() + row.getCurrentWidth());
            row.buttons.add(button);
            return;
         }
      }

      FlexButtonLayout.Row row = new FlexButtonLayout.Row(new ArrayList());
      button.setY(this.getY() + this.rows.size() * 19);
      button.setX(this.getX());
      row.buttons.add(button);
      this.rows.add(row);
      this.height = this.rows.size() * 19;
   }

   public void clearButtons() {
      this.rows.clear();
      this.clearWidgets();
   }

   protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
   }

   protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
   }

   static record Row(List<Button> buttons) {
      Row(List<Button> buttons) {
         this.buttons = buttons;
      }

      int getCurrentWidth() {
         return (Integer)this.buttons.stream().map((button) -> {
            return button.getWidth() + 1;
         }).reduce(0, Integer::sum);
      }

      public List<Button> buttons() {
         return this.buttons;
      }
   }
}
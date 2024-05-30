package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

public class InventorySelectorWidget<T extends GuiEventListener> extends ParentWidget<T> {

    private EditBox searchBox = null;
    public FakeSlotWidget attachedFakeSlot;
    private NonNullList<ItemStack> items = NonNullList.create();
    private Function<String, Boolean> filter = null;
    private int scrollYOffset = 0;
    private int listSize = 0;

    public InventorySelectorWidget(@Nullable T parent, int pX, int pY, int pWidth, int pHeight, FakeSlotWidget attachedFakeSlot) {
        super(parent, pX, pY, pWidth, pHeight, Component.empty());
        this.attachedFakeSlot = attachedFakeSlot;
    }

    @Override
    public boolean doesScissor() {
        return true;
    }

    @Override
    public void init(boolean rebuild) {
        clearWidgets();
        int yO = 0;
        int i = 0;
        if (items == null) return;
        if (rebuild) {
            this.searchBox.setX(getX() + 1);
            this.searchBox.setY(getY() + 1);
        } else {
            searchBox = new EditBox(Minecraft.getInstance().font, getX() + 1, getY() + 1, width - 2, 10, searchBox, Component.literal("Search"));
            searchBox.setResponder(string -> {
                if (string.isEmpty()) {
                    filter = null;
                } else {
                    filter = s -> {
                        return s.toLowerCase().contains(string.toLowerCase());
                    };
                }
                init(true);
            });
            scrollYOffset = 0;
        }
        this.addRenderableNoScissorWidget(searchBox);
        if (items.size() > 30) {
            searchBox.visible = true;
            yO = 12;
            setScissorsTopYOffset(12);
        } else {
            searchBox.visible = false;
            filter = null;
            yO = 0;
            setScissorsTopYOffset(0);
        }

        NonNullList<ItemStack> filtered = NonNullList.create();
        if (filter != null) {
            for (ItemStack stack : items) {
                if (filter.apply(stack.getHoverName().getString())) {
                    filtered.add(stack);
                }
            }
        } else {
            filtered = items.stream().filter(stack -> !stack.isEmpty()).collect(NonNullList::create, NonNullList::add, NonNullList::addAll);
        }
        filtered.add(ItemStack.EMPTY);
        listSize = filtered.size();
        for (ItemStack stack : filtered) {
            FakeSlotWidget fakeSlot;
            this.addRenderableWidget(fakeSlot = new FakeSlotWidget(stack.copy(), getX() + ((i % 6) * 20), getY() + scrollYOffset + yO + ((i / 6) * 20), 20, 20, null, stack1 -> {
                if (attachedFakeSlot.getStack().isEmpty() || !ItemStack.isSameItemSameTags(attachedFakeSlot.getStack(), stack1.getStack())) {
                    attachedFakeSlot.setStack(stack1.getStack().copyWithCount(1));
                } else if (attachedFakeSlot.getStack().getCount() < attachedFakeSlot.getStack().getMaxStackSize()) {
                    ItemStack copy = attachedFakeSlot.getStack().copy();
                    copy.setCount(attachedFakeSlot.getStack().getCount() + 1);
                    attachedFakeSlot.setStack(copy);
                }
            }, null, true));
            i++;
            if(fakeSlot.getY() < getY() - fakeSlot.getHeight()){
                fakeSlot.visible = false;
            } else if (fakeSlot.getY() > getScissorsBottomYOffset()){
                fakeSlot.visible = true;
            }
        }
    }

    @Override
    public boolean mouseScrolled(double pMouseX, double pMouseY, double pDelta) {
        if (isMouseOver(pMouseX, pMouseY) && (listSize > 30)) {
            int og = scrollYOffset;
            scrollYOffset += pDelta * 10;
            if (scrollYOffset > 0) {
                scrollYOffset = 0;
            }
            var max = -((((listSize) / 6) * 20)) + 68;

            if (scrollYOffset < max) {
                scrollYOffset = max;
            }
            int scrollAmount = og - scrollYOffset;
            for (FakeSlotWidget widget : (List<FakeSlotWidget>)children().stream().filter(w->w instanceof FakeSlotWidget).toList()) {
                widget.setY(widget.getY() - scrollAmount);
                if(widget.getY() < getY() - widget.getHeight()){
                    widget.visible = false;
                } else if (widget.getY() > getScissorsBottomYOffset()){
                    widget.visible = true;
                }
            }
            return super.mouseScrolled(pMouseX, pMouseY, pDelta);
        }
        return false;
    }

    public void setItems(NonNullList<ItemStack> items) {
        this.items = items;
        this.clearWidgets();
        this.init(false);
    }

    private Player getPlayer() {
        return Minecraft.getInstance().player;
    }



    @Override
    protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }

    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        if(isMouseOver(pMouseX, pMouseY)){
            return super.mouseClicked(pMouseX, pMouseY, pButton);
        }
        return false;
    }
}

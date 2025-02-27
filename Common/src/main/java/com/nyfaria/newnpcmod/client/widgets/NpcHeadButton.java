package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * An extension of mod button which displays a preview of the NPC's head
 */
public class NpcHeadButton extends ModButton {
	private final NPCData data;

	protected NpcHeadButton(int pX, int pY, int pWidth, int pHeight, Component pMessage, OnPress pOnPress, CreateNarration pCreateNarration, NPCData data) {
		super(pX, pY, pWidth, pHeight, pMessage, pOnPress, pCreateNarration);

		this.data = data;
	}

	public static Builder builder(Component pMessage, OnPress pOnPress, NPCData npc) {
		return new Builder(pMessage, pOnPress, npc);
	}

	@Override
	protected void renderWidget(GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick) {
		super.renderWidget(graphics, pMouseX, pMouseY, pPartialTick);

		// Draw the NPC's head
		PlayerFaceRenderer.draw(graphics, this.getTextureLocation(), this.getX() + (this.getWidth() / 4), this.getY() + 4, 12);
	}

	public ResourceLocation getTextureLocation() {
		if (data.getCachedSkinData() != null) {
			return data.getFileSkin();
		}
		return new ResourceLocation("textures/entity/player/wide/steve.png");
	}


	public static class Builder extends ModButton.Builder {
		private final NPCData data;

		public Builder(Component pMessage, OnPress pOnPress, NPCData npc) {
			super(pMessage, pOnPress);
			this.data = npc;
		}

		@Override
		public ModButton build() {
			NpcHeadButton button = new NpcHeadButton(this.x, this.y, this.width, this.height, this.message, this.onPress, this.createNarration, this.data);
			button.setTooltip(this.tooltip);
			return button;
		}

		public NpcHeadButton buildNpc() {
			return (NpcHeadButton) this.build();
		}
	}
}

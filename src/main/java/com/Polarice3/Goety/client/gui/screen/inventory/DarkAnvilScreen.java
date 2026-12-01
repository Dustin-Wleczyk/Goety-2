package com.Polarice3.Goety.client.gui.screen.inventory;

import com.Polarice3.Goety.client.inventory.container.DarkAnvilMenu;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class DarkAnvilScreen extends ItemCombinerScreen<DarkAnvilMenu> {
   private static final Identifier ANVIL_LOCATION = Identifier.parse("textures/gui/container/anvil.png");
   private static final Component TOO_EXPENSIVE_TEXT = Component.translatable("container.repair.expensive");
   private EditBox name;
   private final Player player;

   public DarkAnvilScreen(DarkAnvilMenu p_97874_, Inventory p_97875_, Component p_97876_) {
      super(p_97874_, p_97875_, p_97876_, ANVIL_LOCATION);
      this.player = p_97875_.player;
      this.titleLabelX = 60;
   }

   @Override
   protected void subInit() {
      int i = (this.width - this.imageWidth) / 2;
      int j = (this.height - this.imageHeight) / 2;
      this.name = new EditBox(this.font, i + 62, j + 24, 103, 12, Component.translatable("container.repair"));
      this.name.setCanLoseFocus(false);
      this.name.setTextColor(-1);
      this.name.setTextColorUneditable(-1);
      this.name.setBordered(false);
      this.name.setMaxLength(50);
      this.name.setResponder(this::onNameChanged);
      this.name.setValue("");
      this.addRenderableWidget(this.name);
      this.name.setEditable(this.menu.getSlot(0).hasItem());
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.name);
   }

   @Override
   public void resize(int width, int height) {
      String currentName = this.name.getValue();
      super.resize(width, height);
      this.name.setValue(currentName);
   }

   @Override
   public boolean keyPressed(KeyEvent event) {
      if (event.isEscape()) {
         this.minecraft.player.closeContainer();
         return true;
      }
      return this.name.keyPressed(event) || this.name.canConsumeInput() || super.keyPressed(event);
   }

   private void onNameChanged(String p_97899_) {
      Slot slot = this.menu.getSlot(0);
      if (slot.hasItem()) {
         String s = p_97899_;
         if (!slot.getItem().has(DataComponents.CUSTOM_NAME) && p_97899_.equals(slot.getItem().getHoverName().getString())) {
            s = "";
         }

         if (this.menu.setItemName(s)) {
            this.minecraft.player.connection.send(new ServerboundRenameItemPacket(s));
         }

      }
   }

   @Override
   protected void extractLabels(GuiGraphicsExtractor p_281442_, int p_282417_, int p_283022_) {
      super.extractLabels(p_281442_, p_282417_, p_283022_);
      int i = this.menu.getCost();
      if (i > 0) {
         int j = 0xFF80FF20;
         Component component;
         if (i >= 40 && !this.minecraft.player.getAbilities().instabuild) {
            component = TOO_EXPENSIVE_TEXT;
            j = 0xFFFF6060;
         } else if (!this.menu.getSlot(2).hasItem()) {
            component = null;
         } else {
            component = Component.translatable("container.repair.cost", i);
            if (!this.menu.getSlot(2).mayPickup(this.player)) {
               j = 0xFFFF6060;
            }
         }

         if (component != null) {
            int k = this.imageWidth - 8 - this.font.width(component) - 2;
            p_281442_.fill(k - 2, 67, this.imageWidth - 8, 79, 1325400064);
            p_281442_.text(this.font, component, k, 69, j);
         }
      }

   }

   @Override
   public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      super.extractBackground(graphics, mouseX, mouseY, partialTick);
      Identifier field = Identifier.withDefaultNamespace(this.menu.getSlot(0).hasItem()
              ? "container/anvil/text_field" : "container/anvil/text_field_disabled");
      graphics.blitSprite(RenderPipelines.GUI_TEXTURED, field, this.leftPos + 59, this.topPos + 20, 110, 16);
   }

   @Override
   protected void extractErrorIcon(GuiGraphicsExtractor graphics, int x, int y) {
      if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem())
              && !this.menu.getSlot(this.menu.getResultSlot()).hasItem()) {
         graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("container/anvil/error"),
                 x + 99, y + 45, 28, 21);
      }
   }

   @Override
   public void slotChanged(AbstractContainerMenu p_97882_, int p_97883_, ItemStack p_97884_) {
      if (p_97883_ == 0) {
         this.name.setValue(p_97884_.isEmpty() ? "" : p_97884_.getHoverName().getString());
         this.name.setEditable(!p_97884_.isEmpty());
         this.setFocused(this.name);
      }

   }
}
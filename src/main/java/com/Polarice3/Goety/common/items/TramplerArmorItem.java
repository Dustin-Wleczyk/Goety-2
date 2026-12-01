package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.Goety;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public class TramplerArmorItem extends Item {
   private final int protection;
   private final Identifier texture;

   public TramplerArmorItem(int protection, String material, Properties properties) {
      this(protection, Goety.location("textures/entity/illagers/trampler/armor/" + material + ".png"), properties);
   }

   public TramplerArmorItem(int protection, Identifier texture, Properties properties) {
      super(properties.stacksTo(1).enchantable(1));
      this.protection = protection;
      this.texture = texture;
   }

   public Identifier getTexture() {
      return texture;
   }

   public int getProtection() {
      return this.protection;
   }
}

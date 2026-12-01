package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.Goety;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public class RavagerArmorItem extends Item {
   private final int protection;
   private final Identifier texture;

   public RavagerArmorItem(int protection, String material, Properties properties) {
      this(protection, Goety.location("textures/entity/servants/ravager/armor/ravager_armor_" + material + ".png"), properties);
   }

   public RavagerArmorItem(int protection, Identifier texture, Properties properties) {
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

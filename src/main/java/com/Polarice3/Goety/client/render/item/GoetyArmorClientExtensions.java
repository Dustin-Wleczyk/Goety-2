package com.Polarice3.Goety.client.render.item;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.*;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.common.entities.ally.undead.bound.AbstractBoundIllager;
import com.Polarice3.Goety.common.entities.ally.illager.cultist.CultistServant;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.SkeletonPillagerServant;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieVillagerServant;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieVindicatorServant;
import com.Polarice3.Goety.common.entities.hostile.cultists.Cultist;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.armor.*;
import com.google.common.reflect.TypeToken;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class GoetyArmorClientExtensions implements IClientItemExtensions {
    public static final ContextKey<Boolean> VILLAGER_HEAD = new ContextKey<>(Goety.location("armor_villager_head"));

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        var clientExtensions = new GoetyArmorClientExtensions();
        for (var entry : ModItems.ITEMS.getEntries()) {
            if (entry.get() instanceof GoetyArmorItem item) {
                event.registerItem(clientExtensions, item);
            }
        }
    }

    @SubscribeEvent
    public static void registerRenderState(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {},
                (entity, state) -> state.setRenderData(VILLAGER_HEAD, hasVillagerHead(entity)));
    }

    private static boolean hasVillagerHead(LivingEntity entity) {
        return entity instanceof AbstractVillager || entity instanceof AbstractIllager || entity instanceof AbstractIllagerServant
                || entity instanceof AbstractBoundIllager || entity instanceof ZombieVillager || entity instanceof Witch
                || entity instanceof ZombieVillagerServant
                || entity instanceof ZombieVindicatorServant
                || entity instanceof SkeletonPillagerServant
                || entity instanceof Cultist
                || entity instanceof CultistServant;
    }

    @Override
    public Model<?> getGenericArmorModel(ItemStack stack, EquipmentClientInfo.LayerType layer, Model original) {
        if (!(stack.getItem() instanceof GoetyArmorItem armor) || !(original instanceof HumanoidModel<?>)) {
            return original;
        }

        EquipmentSlot slot = armor.armorSlot();
        boolean inner = slot == EquipmentSlot.LEGS;
        var layers = Minecraft.getInstance().getEntityModels();
        HumanoidModel<?> model = switch (armor) {
            case DarkArmor item -> new DarkArmorModel(layers.bakeLayer(inner ? ModModelLayer.DARK_ARMOR_INNER : ModModelLayer.DARK_ARMOR_OUTER));
            case BlackIronArmor item -> new BlackIronArmorModel(layers.bakeLayer(inner ? ModModelLayer.BLACK_IRON_ARMOR_INNER : ModModelLayer.BLACK_IRON_ARMOR_OUTER));
            case CursedKnightArmor item -> new CursedKnightArmorModel(layers.bakeLayer(inner ? ModModelLayer.CURSED_KNIGHT_ARMOR_INNER : ModModelLayer.CURSED_KNIGHT_ARMOR_OUTER));
            case CursedPaladinArmor item -> new CursedPaladinArmorModel(layers.bakeLayer(inner ? ModModelLayer.CURSED_PALADIN_ARMOR_INNER : ModModelLayer.CURSED_PALADIN_ARMOR_OUTER));
            case MaleficHelm item -> new MaleficHelmModel(layers.bakeLayer(ModModelLayer.MALEFIC_HELM));
            default -> throw new IllegalArgumentException("Unknown Goety armor model for " + stack.getItem());
        };
        model.head.visible = slot == EquipmentSlot.HEAD;
        model.hat.visible = model.head.visible;
        model.body.visible = slot == EquipmentSlot.CHEST || inner;
        model.rightArm.visible = slot == EquipmentSlot.CHEST;
        model.leftArm.visible = model.rightArm.visible;
        model.rightLeg.visible = slot == EquipmentSlot.FEET || inner;
        model.leftLeg.visible = model.rightLeg.visible;
        if (model instanceof DarkArmorModel dark) {
            dark.bottom.visible = inner;
            dark.body.skipDraw = inner;
            dark.body.getChild("cloth").visible = !inner;
            dark.rightLeg.visible = slot == EquipmentSlot.FEET;
            dark.leftLeg.visible = dark.rightLeg.visible;
        }
        return model;
    }
}

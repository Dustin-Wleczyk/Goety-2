package com.Polarice3.Goety.compat.iron;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CurioAttributeModifiers;

import java.util.ArrayList;
import java.util.List;

public class IronAttributes {
    public static final Holder<Attribute> FIRE_MAGIC_RESIST = getResistanceAttribute("fire");
    public static final Holder<Attribute> ICE_MAGIC_RESIST = getResistanceAttribute("ice");
    public static final Holder<Attribute> LIGHTNING_MAGIC_RESIST = getResistanceAttribute("lightning");
    public static final Holder<Attribute> HOLY_MAGIC_RESIST = getResistanceAttribute("holy");
    public static final Holder<Attribute> ENDER_MAGIC_RESIST = getResistanceAttribute("ender");
    public static final Holder<Attribute> BLOOD_MAGIC_RESIST = getResistanceAttribute("blood");
    public static final Holder<Attribute> EVOCATION_MAGIC_RESIST = getResistanceAttribute("evocation");
    public static final Holder<Attribute> NATURE_MAGIC_RESIST = getResistanceAttribute("nature");
    public static final Holder<Attribute> ELDRITCH_MAGIC_RESIST = getResistanceAttribute("eldritch");

    public static final Holder<Attribute> FIRE_SPELL_POWER = getPowerAttribute("fire");
    public static final Holder<Attribute> ICE_SPELL_POWER = getPowerAttribute("ice");
    public static final Holder<Attribute> LIGHTNING_SPELL_POWER = getPowerAttribute("lightning");
    public static final Holder<Attribute> HOLY_SPELL_POWER = getPowerAttribute("holy");
    public static final Holder<Attribute> ENDER_SPELL_POWER = getPowerAttribute("ender");
    public static final Holder<Attribute> BLOOD_SPELL_POWER = getPowerAttribute("blood");
    public static final Holder<Attribute> EVOCATION_SPELL_POWER = getPowerAttribute("evocation");
    public static final Holder<Attribute> NATURE_SPELL_POWER = getPowerAttribute("nature");
    public static final Holder<Attribute> ELDRITCH_SPELL_POWER = getPowerAttribute("eldritch");

    public static final Holder<Attribute> MAX_MANA = getAttribute("max_mana");
    public static final Holder<Attribute> MANA_REGEN = getAttribute("mana_regen");
    public static final Holder<Attribute> SUMMON_DAMAGE = getAttribute("summon_damage");
    public static final Holder<Attribute> SPELL_POWER = getAttribute("spell_power");
    public static final Holder<Attribute> SPELL_RESIST = getAttribute("spell_resist");

    private static @Nullable Holder<Attribute> getAttribute(String id) {
        return BuiltInRegistries.ATTRIBUTE.get(Identifier.fromNamespaceAndPath("irons_spellbooks", id)).orElse(null);
    }

    private static @Nullable Holder<Attribute> getResistanceAttribute(String id) {
        return getAttribute(id + "_magic_resist");
    }

    private static @Nullable Holder<Attribute> getPowerAttribute(String id) {
        return getAttribute(id + "_spell_power");
    }

    public static @Nullable AttributeInstance instance(LivingEntity entity, @Nullable Holder<Attribute> attribute) {
        return attribute == null ? null : entity.getAttribute(attribute);
    }

    public static void addModifier(CurioAttributeModifiers.Builder modifiers, @Nullable Holder<Attribute> attribute,
                                   AttributeModifier modifier) {
        if (attribute != null) {
            modifiers.addModifier(attribute, modifier);
        }
    }

    public static List<AttributeInstance> power(Mob mob) {
        return find(mob, "_spell_power");
    }

    public static List<AttributeInstance> resistances(Mob mob) {
        return find(mob, "_magic_resist");
    }

    private static List<AttributeInstance> find(Mob mob, String suffix) {
        List<AttributeInstance> matches = new ArrayList<>();
        for (var entry : BuiltInRegistries.ATTRIBUTE.entrySet()) {
            Identifier id = entry.getKey().identifier();
            if (id.getNamespace().equals("irons_spellbooks") && id.getPath().endsWith(suffix)) {
                var attribute = BuiltInRegistries.ATTRIBUTE.get(entry.getKey()).orElseThrow();
                AttributeInstance instance = mob.getAttribute(attribute);
                if (instance != null) {
                    matches.add(instance);
                }
            }
        }
        return matches;
    }
}

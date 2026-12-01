#!/usr/bin/env python3
"""Port the checked-in legacy loot tables to Minecraft 26.3 resource files."""

import json
from pathlib import Path
import re


def identifier(name):
    return name if ":" in name else f"minecraft:{name}"


def entity_predicate(ref):
    ref = dict(ref)
    if "type" in ref:
        ref["minecraft:entity_type"] = ref.pop("type")
    for key in ("flags", "nbt"):
        if key in ref:
            ref[f"minecraft:{key}"] = ref.pop(key)
    if "type_specific" in ref:
        specific = dict(ref.pop("type_specific"))
        if identifier(specific.pop("type")) != "minecraft:slime":
            raise ValueError(f"Unexpected legacy entity subtype: {specific}")
        ref["minecraft:type_specific/cube_mob"] = specific
    return ref


def tool_predicate(ref):
    ref = dict(ref)
    if "enchantments" in ref:
        definitions = []
        for legacy in ref.pop("enchantments"):
            enchantment = dict(legacy)
            if "enchantment" in enchantment:
                enchantment["enchantments"] = enchantment.pop("enchantment")
            definitions.append(enchantment)
        ref.setdefault("predicates", {})["minecraft:enchantments"] = definitions
    return ref


def set_modifier(data, legacy_key, native_key, wrap_type=None):
    values = data.pop(legacy_key, [])
    if len(values) == 1:
        data[native_key] = values[0]
    elif values:
        data[native_key] = values if wrap_type is None else {"type": wrap_type, "terms": values}


def convert(value, table=False):
    if isinstance(value, list):
        return [convert(entry) for entry in value]
    if not isinstance(value, dict):
        return value

    data = {key: convert(entry) for key, entry in value.items()}
    set_modifier(data, "conditions", "condition", "minecraft:all_of")
    set_modifier(data, "functions", "modifier")

    if "function" in value:
        kind = data.pop("function")
        data["type"] = identifier(kind)
        if data["type"] == "minecraft:looting_enchant":
            data["type"] = "minecraft:enchanted_count_increase"
            data["enchantment"] = "minecraft:looting"
        elif data["type"] == "minecraft:set_nbt":
            tag = data.pop("tag")
            potion = re.fullmatch(r'\{Potion:"([^"]+)"\}', tag)
            if not potion:
                raise ValueError(f"Unexpected NBT item modifier: {tag}")
            data["type"] = "minecraft:set_potion"
            data["id"] = potion[1]
        elif data["type"] == "minecraft:enchant_randomly" and "enchantments" in data:
            data["options"] = data.pop("enchantments")
        elif data["type"] == "minecraft:enchant_with_levels":
            treasure = data.pop("treasure", False)
            data.setdefault("options", "#minecraft:on_random_loot" if treasure else "#minecraft:in_enchanting_table")
        elif data["type"] == "minecraft:exploration_map":
            data["decoration"] = identifier(data["decoration"])
            destination = data["destination"]
            if destination.lstrip("#") == "minecraft:on_woodland_explorer_maps":
                destination = "minecraft:on_woodland_mansion_maps"
            data["destination"] = destination if destination.startswith("#") else "#" + destination

    if isinstance(value.get("condition"), str):
        data["type"] = identifier(data.pop("condition"))
        match data["type"]:
            case "minecraft:random_chance_with_looting":
                chance = data.pop("chance")
                multiplier = data.pop("looting_multiplier")
                data.update(
                    type="minecraft:random_chance_with_enchanted_bonus",
                    enchantment="minecraft:looting",
                    unenchanted_chance=chance,
                    enchanted_chance={"type": "minecraft:linear", "base": chance + multiplier,
                                      "per_level_above_first": multiplier},
                )
            case "minecraft:block_state_property":
                data["type"] = "minecraft:match_block"
                data["blocks"] = data.pop("block")
                data["state"] = data.pop("properties")
            case "minecraft:match_tool":
                data["predicate"] = tool_predicate(data["predicate"])
            case "minecraft:entity_properties":
                target = data.get("entity")
                if target == "killer":
                    data["entity"] = "attacker"
                elif target == "direct_killer":
                    data["entity"] = "direct_attacker"
                data["predicate"] = entity_predicate(data.get("predicate", {}))
            case "minecraft:damage_source_properties":
                predicate = data.get("predicate", {})
                for name in ("source_entity", "direct_entity"):
                    if name in predicate:
                        predicate[name] = entity_predicate(predicate[name])

    if value.get("type") == "minecraft:item":
        replacements = {"minecraft:chain": "minecraft:iron_chain", "minecraft:scute": "minecraft:turtle_scute"}
        if data.get("name") in replacements:
            data["name"] = replacements[data["name"]]
    if value.get("type") == "minecraft:loot_table" and not table:
        data["value"] = data.pop("name")

    for key in ("count", "rolls", "bonus_rolls", "levels", "damage"):
        item = data.get(key)
        if isinstance(item, dict) and set(item) == {"min", "max"}:
            item["type"] = "minecraft:uniform"

    # Integer number providers in 26.3 reject a non-integral bound.
    for key in ("count", "rolls", "bonus_rolls", "levels"):
        if key in data and data.get("type") != "minecraft:enchanted_count_increase":
            item = data[key]
            if isinstance(item, float) and item.is_integer():
                data[key] = int(item)
            elif isinstance(item, dict) and item.get("type") == "minecraft:uniform" and key != "bonus_rolls":
                for bound in ("min", "max"):
                    limit = item.get(bound)
                    if isinstance(limit, float) and limit.is_integer():
                        item[bound] = int(limit)
    return data


def main():
    source_roots = [Path("src/main/resources/data"), Path("src/generated/resources/data")]
    native = {p.relative_to(root) for root in source_roots for p in root.glob("*/loot_table/**/*.json")}
    added = 0
    skipped = 0
    for root in source_roots:
        for old in sorted(root.glob("*/loot_tables/**/*.json")):
            namespace, _, *tail = old.relative_to(root).parts
            relative = Path(namespace, "loot_table", *tail)
            target = root / relative
            if relative in native and not target.exists():
                skipped += 1
                continue
            if target.exists() and Path("inject") in relative.parts:
                skipped += 1
                continue
            converted = convert(json.loads(old.read_text()), table=True)
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text(json.dumps(converted, ensure_ascii=False, indent=2) + "\n")
            native.add(relative)
            added += 1
    print(f"Converted {added} loot tables and kept {skipped} existing native definitions")


if __name__ == "__main__":
    main()

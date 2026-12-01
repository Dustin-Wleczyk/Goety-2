"""Convert Goety's two Patchouli source books for the pinned Modonomicon provider."""
from argparse import ArgumentParser
from collections import Counter
import json
from pathlib import Path
import re
import shutil

BOOKS = ("black_book", "witches_brew")
NATIVE_PAGES = {
    "text": "text",
    "quest": "text",
    "relations": "text",
    "crafting": "crafting_recipe",
    "stonecutting": "stonecutting_recipe",
    "smelting": "smelting_recipe",
    "spotlight": "spotlight",
    "entity": "entity",
    "image": "image",
    "multiblock": "multiblock",
}
RECIPE_PAGES = {"ritual", "cauldron", "brazier", "catalyst", "sacrifice"}
LINK_ALIASES = {
    "crafts/dark_metal_ingot": "crafts/dark_alloy_ingot",
    "mutations/ravated": "mutations/ravaged",
    "mutations/ravagged": "mutations/ravaged",
}
PATCHOULI_TOKEN = re.compile(r"\$\(([^)]*)\)")


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def json_records(directory):
    return {p.relative_to(directory).with_suffix("").as_posix(): read(p)
            for p in sorted(directory.rglob("*.json"))}


def item(source):
    if not isinstance(source, str):
        raise ValueError(f"Unsupported item {source!r}")
    identifier, _, components = source.partition("{")
    stack = {"id": {"minecraft:chain": "minecraft:iron_chain"}.get(identifier, identifier)}
    if components:
        stack["components"] = {"minecraft:custom_data": "{" + components}
    return stack


def gate(advancement):
    return {"type": "goety:guide_advancement", "advancement": advancement} if advancement else {"type": "modonomicon:none"}


def text_escape(text):
    return re.sub(r"([\\\[\]])", r"\\\1", text)


class Guide:
    def __init__(self, resources, output, translations, book):
        self.output = output
        self.translations = translations
        self.book = book
        self.root = output / f"data/goety/modonomicon/books/{book}"
        self.book_descriptor = read(resources / f"data/goety/patchouli_books/{book}/book.json")
        source = resources / f"assets/goety/patchouli_books/{book}"
        self.categories = {folder.name: json_records(folder / "categories") for folder in sorted(source.iterdir()) if folder.is_dir()}
        self.entries = {folder.name: json_records(folder / "entries") for folder in sorted(source.iterdir()) if folder.is_dir()}
        self.languages = json_records(resources / "assets/goety/lang")
        self.missing_links = set()
        self.fallback_fields = Counter()
        self.page_counts = Counter()

    def link(self, source, target):
        if target.startswith(("https://", "http://")):
            return target
        path, _, anchor = target.removeprefix("goety:").partition("#")
        path = LINK_ALIASES.get(path, path) or source
        english = self.entries["en_us"]
        if path not in english:
            candidates = [entry for entry in english if entry.rsplit("/", 1)[-1] == path.rsplit("/", 1)[-1]]
            if len(candidates) == 1:
                path = candidates[0]
        if path in english:
            url = f"entry://goety:{self.book}/{path}"
            if anchor:
                pages = english[path]["pages"]
                if anchor.isdecimal() and int(anchor) < len(pages):
                    return f"{url}#{anchor}"
                if any(page.get("anchor") == anchor for page in pages):
                    return f"{url}@{anchor}"
                self.missing_links.add((source, target))
            return url
        if path in self.categories["en_us"] and not anchor:
            return f"category://goety:{self.book}/{path}"
        self.missing_links.add((source, target))
        return None

    def markdown(self, text, source):
        result = []
        scopes = []
        last = 0
        for match in PATCHOULI_TOKEN.finditer(text):
            result.append(text_escape(text[last:match.start()]))
            last = match.end()
            token = match[1]
            if not token:
                result.extend(reversed(scopes))
                scopes.clear()
            elif token in {"li", "li2", "br", "br2", "p", "2br"}:
                result.append({"li": "\n- ", "li2": "\n  - ", "br": "\\\n"}.get(token, "\n\n"))
            elif token in {"bold", "l", "o", "italic", "item"}:
                open_mark, close_mark = {
                    "bold": ("**", "**"), "l": ("**", "**"), "o": ("*", "*"), "italic": ("*", "*"),
                    "item": ("[#](5555ff)", "[#]()"),
                }[token]
                result.append(open_mark)
                scopes.append(close_mark)
            elif token.startswith(("l:", "link:")):
                if any(scope.startswith("](") for scope in scopes):
                    result.extend(reversed(scopes))
                    scopes.clear()
                url = self.link(source, token.split(":", 1)[1])
                if url:
                    result.append("[")
                    scopes.append(f"]({url})")
            elif re.fullmatch(r"#[a-fA-F0-9]{6}", token):
                result.append(f"[#]({token[1:]})")
                scopes.append("[#]()")
            elif token.startswith("t:"):
                result.append("[")
                scopes.append(f"](hover:{text_escape(token[2:])})")
            else:
                result.append(text_escape(match[0]))
        result.append(text_escape(text[last:]))
        result.extend(reversed(scopes))
        return "".join(result)

    def localized(self, source, key, english, local_values):
        if not english:
            return ""
        key = f"guide.goety.{self.book}.{source.replace('/', '.')}.{key}"
        for locale in self.translations:
            language = self.languages.get(locale, {})
            localized = local_values.get(locale) or language.get(english)
            if locale == "en_us":
                localized = language.get(english, english)
            elif not localized:
                self.fallback_fields[locale] += 1
                continue
            self.translations[locale][key] = self.markdown(localized, source)
        return key

    def page(self, entry, index, source, localized_pages):
        prefix, _, kind = source["type"].partition(":")
        if not kind:
            prefix, kind = "patchouli", prefix
        page = {"id": source.get("anchor", f"page_{index}")}
        self.page_counts[source["type"]] += 1

        def text(field, fallback=""):
            return self.localized(entry, f"{index}.{field}", source.get(field, fallback),
                                  {locale: data.get(field) for locale, data in localized_pages.items()})

        if prefix == "goety" and kind in RECIPE_PAGES:
            page.update(type=source["type"], recipe=source["recipe"], title=text("title"), text=text("text"))
        elif prefix == "patchouli" and kind in NATIVE_PAGES:
            page.update(type="modonomicon:" + NATIVE_PAGES[kind], text=text("text"))
            if kind in {"crafting", "stonecutting", "smelting"}:
                page["recipe_id_1"] = source["recipe"]
                if "recipe2" in source:
                    page["recipe_id_2"] = source["recipe2"]
            elif kind == "spotlight":
                page.update(title=text("title"), item=item(source["item"]))
            elif kind == "entity":
                name = source.get("name") or "entity." + source["entity"].split("{", 1)[0].replace(":", ".")
                page.update(entity_id=source["entity"], entity_name=text("name", name), scale=source.get("scale", 1.0))
            elif kind == "image":
                page.update(images=source["images"], border=source.get("border", False), title=text("title"))
            elif kind == "multiblock":
                page.update(multiblock_id=self.multiblock(entry, index, source),
                            multiblock_name=text("name"), show_visualize_button=source.get("enable_visualize", True))
            elif kind == "relations":
                links = []
                for target in source["entries"]:
                    destination = self.link(entry, target)
                    label = self.entries["en_us"].get(target.removeprefix("goety:"), {}).get("name", target)
                    if destination:
                        links.append(f"- [{text_escape(label)}]({destination})")
                key = f"guide.goety.{self.book}.{entry.replace('/', '.')}.{index}.relations"
                self.translations["en_us"][key] = "\n".join(links)
                page["text"] = key
                page["title"] = ""
            else:
                page["title"] = text("title")
        else:
            raise ValueError(f"{self.book}/{entry} page {index}: unmapped type {source['type']}")
        if advancement := source.get("advancement"):
            page["condition"] = gate(advancement)
        return page

    def multiblock(self, entry, index, source):
        if "multiblock_id" in source:
            return source["multiblock_id"]
        name = f"{self.book}/{entry}/{index}"
        structure = source["multiblock"]
        pattern = structure["pattern"]
        mapping = {"_": {"type": "modonomicon:any"}, " ": {"type": "modonomicon:any"},
                   "0": {"type": "modonomicon:block", "block": "minecraft:air"}}
        for symbol, target in structure["mapping"].items():
            mapping[symbol] = {"type": "modonomicon:block", "block": target}
        write(self.output / f"data/goety/modonomicon/multiblocks/{name}.json",
              {"type": "modonomicon:dense", "mapping": mapping, "pattern": pattern})
        return "goety:" + name

    def page_overrides(self, entry, index, source):
        overrides = {}
        for locale, records in self.entries.items():
            if locale == "en_us" or entry not in records:
                continue
            pages = records[entry]["pages"]
            if source.get("anchor"):
                candidate = next((p for p in pages if p.get("anchor") == source["anchor"]), None)
            elif source.get("recipe"):
                candidate = next((p for p in pages if p.get("recipe") == source["recipe"]
                                  and p["type"] == source["type"]), None)
            else:
                candidate = pages[index] if index < len(pages) and pages[index]["type"] == source["type"] else None
            if candidate is not None:
                overrides[locale] = candidate
        return overrides

    def run(self):
        landing = self.book_descriptor["landing_text"]
        write(self.root / "book.json", {
            "name": self.book_descriptor["name"],
            "description": self.localized("book", "landing", landing, {}),
            "display_mode": "index", "generate_book_item": False, "default_auto_scale": True,
            "locked_category_display": "hidden",
        })
        for category, source in self.categories["en_us"].items():
            variants = {name: entries.get(category, {}) for name, entries in self.categories.items() if name != "en_us"}
            name = self.localized(category, "category_name", source["name"],
                                  {locale: entry.get("name") for locale, entry in variants.items()})
            icon = item(source["icon"])
            sort_number = source.get("sortnum", 0)
            write(self.root / f"categories/{category}.json", {
                "name": name, "description": self.localized(category, "category_description", source["description"],
                                                             {loc: row.get("description") for loc, row in variants.items()}),
                "icon": icon, "display_mode": "index", "sort_number": sort_number,
            })
            if parent := source.get("parent"):
                target = category + "/category_link"
                write(self.root / f"entries/{target}.json", {
                    "type": "modonomicon:category_link", "id": f"goety:{target}", "name": name,
                    "icon": icon, "category": parent, "category_to_open": f"goety:{category}",
                    "sort_number": sort_number, "x": 0, "y": 0,
                })

        for entry, source in self.entries["en_us"].items():
            pages = [self.page(entry, index, page, self.page_overrides(entry, index, page))
                     for index, page in enumerate(source["pages"])]
            condition = gate(source.get("advancement"))
            if source.get("advancement"):
                for view, original in zip(pages, source["pages"]):
                    requirement = original.get("advancement")
                    view["condition"] = condition if not requirement else {
                        "type": "modonomicon:and", "children": [condition, gate(requirement)]
                    }
            for associated, index in source.get("extra_recipe_mappings", {}).items():
                if index < len(pages):
                    pages[index].setdefault("associated_items", []).append(item(associated))
            name = self.localized(entry, "entry_name", source["name"], {
                locale: records.get(entry, {}).get("name")
                for locale, records in self.entries.items() if locale != "en_us"
            })
            write(self.root / f"entries/{entry}.json", {
                "type": "modonomicon:content", "id": f"goety:{entry}", "name": name, "category": source["category"],
                "icon": item(source["icon"]), "sort_number": source.get("sortnum", 0) - (10000 if source.get("priority") else 0),
                "x": 0, "y": 0, "condition": condition, "hide_while_locked": bool(source.get("secret")),
                "pages": pages,
            })
        return {"entries": {locale: len(records) for locale, records in self.entries.items()},
                "page_types": dict(self.page_counts), "fallback_fields": dict(self.fallback_fields),
                "unresolved_legacy_links": sorted(self.missing_links)}


def main():
    parser = ArgumentParser(description=__doc__)
    parser.add_argument("--resources", required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    parser.add_argument("--report", required=True, type=Path)
    args = parser.parse_args()
    if args.output.exists():
        shutil.rmtree(args.output)
    translations = {locale: {} for locale in ("en_us", "ja_jp", "pt_br", "ru_ru", "zh_cn")}
    report = {book: Guide(args.resources, args.output, translations, book).run() for book in BOOKS}
    for locale, language in translations.items():
        write(args.output / f"assets/goety_guide/lang/{locale}.json", language)
    write(args.report, report)


if __name__ == "__main__":
    main()

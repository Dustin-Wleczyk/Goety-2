package com.Polarice3.Goety.client.render;

import top.theillusivec4.curios.api.client.ICurioRenderer;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.*;
import com.Polarice3.Goety.common.blocks.PlushieBlock;
import com.Polarice3.Goety.common.items.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredHolder;

public class CuriosRenderer {
    public static String folderPath = "textures/models/curios/";

    public static Identifier render(String textureName){
        return Goety.location(folderPath + textureName);
    }

    public static void register() {
        ICurioRenderer.register(ModItems.DARK_HAT.get(), () -> new WearRenderer(render("dark_hat.png"), new DarkHatModel(bakeLayer(ModModelLayer.DARK_HAT))));
        ICurioRenderer.register(ModItems.DARK_CROWN.get(), () -> new WearRenderer(render("dark_crown.png"), new DarkHatModel(bakeLayer(ModModelLayer.IRON_CROWN))));
        ICurioRenderer.register(ModItems.GRAND_TURBAN.get(), () -> new WearRenderer(render("grand_turban.png"), new DarkHatModel(bakeLayer(ModModelLayer.GRAND_TURBAN))));
        ICurioRenderer.register(ModItems.FROST_CROWN.get(), () -> new WearRenderer(render("frost_crown.png"), new DarkHatModel(bakeLayer(ModModelLayer.IRON_CROWN))));
        ICurioRenderer.register(ModItems.WIND_CROWN.get(), () -> new WearRenderer(render("wind_crown.png"), new DarkHatModel(bakeLayer(ModModelLayer.IRON_CROWN))));
        ICurioRenderer.register(ModItems.STORM_CROWN.get(), () -> new WearRenderer(render("storm_crown.png"), new DarkHatModel(bakeLayer(ModModelLayer.IRON_CROWN))));
        ICurioRenderer.register(ModItems.WILD_CROWN.get(), () -> new WearRenderer(render("wild_crown.png"), new DarkHatModel(bakeLayer(ModModelLayer.IRON_CROWN))));
        ICurioRenderer.register(ModItems.ABYSS_CROWN.get(), () -> new WearRenderer(render("abyss_crown.png"), new DarkHatModel(bakeLayer(ModModelLayer.IRON_CROWN))));
        ICurioRenderer.register(ModItems.VOID_CROWN.get(), () -> new WearRenderer(render("void_crown.png"), new DarkHatModel(bakeLayer(ModModelLayer.IRON_CROWN))));
        ICurioRenderer.register(ModItems.NETHER_CROWN.get(), () -> new WearRenderer(render("nether_crown.png"), new DarkHatModel(bakeLayer(ModModelLayer.IRON_CROWN))));
        ICurioRenderer.register(ModItems.WITCH_HAT.get(), () -> new WearRenderer(render("witch_hat.png"), new WitchHatModel(bakeLayer(ModModelLayer.WITCH_HAT))));
        ICurioRenderer.register(ModItems.WITCH_HAT_HEDGE.get(), () -> new WearRenderer(render("witch_hat_hedge.png"), new WitchHatModel(bakeLayer(ModModelLayer.WITCH_HAT))));
        ICurioRenderer.register(ModItems.CRONE_HAT.get(), () -> new WearRenderer(render("crone_hat.png"), new WitchHatModel(bakeLayer(ModModelLayer.CRONE_HAT))));
        ICurioRenderer.register(ModItems.UNHOLY_HAT.get(), () -> new WearRenderer(render("unholy_hat.png"), new UnholyHatModel(bakeLayer(ModModelLayer.UNHOLY_HAT))));
        ICurioRenderer.register(ModItems.UNHOLY_HAT_HALO.get(), () -> new WearRenderer(render("unholy_hat_halo.png"), new UnholyHatModel(bakeLayer(ModModelLayer.UNHOLY_HAT))));
        ICurioRenderer.register(ModItems.DARK_ROBE.get(), () -> new WearRenderer(render("dark_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.DARK_ROBE_FANCY.get(), () -> new WearRenderer(render("dark_robe_fancy.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.GRAND_ROBE.get(), () -> new WearRenderer(render("grand_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.GRAND_ROBE))));
        ICurioRenderer.register(ModItems.ILLUSION_ROBE.get(), () -> new WearRenderer(render("illusion_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.ILLUSION_ROBE_MIRROR.get(), () -> new WearRenderer(render("illusion_robe_mirror.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.GEO_ROBE.get(), () -> new WearRenderer(render("geo_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.FROST_ROBE.get(), () -> new WearRenderer(render("frost_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.FROST_ROBE_CRYO.get(), () -> new WearRenderer(render("frost_robe_cryo.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.WIND_ROBE.get(), () -> new WearRenderer(render("wind_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.STORM_ROBE.get(), () -> new WearRenderer(render("storm_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.WILD_ROBE.get(), () -> new WearRenderer(render("wild_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.ABYSS_ROBE.get(), () -> new WearRenderer(render("abyss_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.VOID_ROBE.get(), () -> new WearRenderer(render("void_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.NECRO_CROWN.get(), () -> new WearRenderer(render("necro_cape.png"), new NecroCapeModel<>(bakeLayer(ModModelLayer.NECRO_CROWN))));
        ICurioRenderer.register(ModItems.NECRO_CAPE.get(), () -> new WearRenderer(render("necro_cape.png"), new NecroCapeModel<>(bakeLayer(ModModelLayer.NECRO_CAPE))));
        ICurioRenderer.register(ModItems.NAMELESS_CROWN.get(), () -> new WearRenderer(render("nameless_cape.png"), new NecroCapeModel<>(bakeLayer(ModModelLayer.NAMELESS_CROWN))));
        ICurioRenderer.register(ModItems.NAMELESS_CAPE.get(), () -> new WearRenderer(render("nameless_cape.png"), new NecroCapeModel<>(bakeLayer(ModModelLayer.NECRO_CAPE))));
        ICurioRenderer.register(ModItems.WITCH_ROBE.get(), () -> new WearRenderer(render("witch_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.WITCH_ROBE_HEDGE.get(), () -> new WearRenderer(render("witch_robe_hedge.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.WARLOCK_ROBE.get(), () -> new WearRenderer(render("warlock_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.WARLOCK_ROBE_DARK.get(), () -> new WearRenderer(render("warlock_robe_dark.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.WARLOCK_SASH.get(), () -> new WearRenderer(render("warlock_sash.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.NETHER_ROBE.get(), () -> new WearRenderer(render("nether_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.NETHER_ROBE_WARPED.get(), () -> new WearRenderer(render("nether_robe_warped.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.UNHOLY_ROBE.get(), () -> new WearRenderer(render("unholy_robe.png"), new DarkRobeModel(bakeLayer(ModModelLayer.DARK_ROBE))));
        ICurioRenderer.register(ModItems.PENDANT_OF_HUNGER.get(), () -> new WearRenderer(render("pendant_of_hunger.png"), new MiscCuriosModel(bakeLayer(ModModelLayer.AMULET))));
        ICurioRenderer.register(ModItems.SEA_AMULET.get(), () -> new WearRenderer(render("sea_amulet.png"), new MiscCuriosModel(bakeLayer(ModModelLayer.AMULET))));
        ICurioRenderer.register(ModItems.STAR_AMULET.get(), () -> new WearRenderer(render("star_amulet.png"), new MiscCuriosModel(bakeLayer(ModModelLayer.AMULET))));
        ICurioRenderer.register(ModItems.WAYFARERS_BELT.get(), () -> new WearRenderer(render("wayfarers_belt.png"), new MiscCuriosModel(bakeLayer(ModModelLayer.BELT))));
        ICurioRenderer.register(ModItems.FELINE_AMULET.get(), () -> new WearRenderer(render("feline_amulet.png"), new MiscCuriosModel(bakeLayer(ModModelLayer.AMULET))));
        ICurioRenderer.register(ModItems.SPITEFUL_BELT.get(), () -> new WearRenderer(render("spiteful_belt.png"), new MiscCuriosModel(bakeLayer(ModModelLayer.BELT))));
        ICurioRenderer.register(ModItems.FOCUS_BAG.get(), () -> new WearRenderer(render("focus_bag.png"), new MiscCuriosModel(bakeLayer(ModModelLayer.FOCUS_BAG))));
        ICurioRenderer.register(ModItems.BREW_BAG.get(), () -> new WearRenderer(render("brew_bag.png"), new MiscCuriosModel(bakeLayer(ModModelLayer.BREW_BAG))));
        ICurioRenderer.register(ModItems.AMETHYST_NECKLACE.get(), () -> new WearRenderer(render("amethyst_necklace.png"), new MiscCuriosModel(bakeLayer(ModModelLayer.AMETHYST_NECKLACE))));
        ICurioRenderer.register(ModItems.TARGETING_MONOCLE.get(), () -> new WearRenderer(render("targeting_monocle.png"), new MiscCuriosModel(bakeLayer(ModModelLayer.MONOCLE))));
        ICurioRenderer.register(ModItems.GRAVE_GLOVE.get(), () -> new WearRenderer(render("grave_glove.png"), new GloveModel(bakeLayer(ModModelLayer.GLOVE))));
        ICurioRenderer.register(ModItems.THRASH_GLOVE.get(), () -> new WearRenderer(render("thrash_glove.png"), new GloveModel(bakeLayer(ModModelLayer.GLOVE))));
        ICurioRenderer.register(ModItems.ETERNAL_CAULDRON.get(), () -> new WearRenderer(render("eternal_cauldron.png"), new EternalCauldronModel(bakeLayer(ModModelLayer.ETERNAL_CAULDRON))));
        ModItems.ITEMS.getEntries().stream().map(DeferredHolder::get).forEach(item -> {
            if (item instanceof BlockItem blockItem) {
                if (blockItem.getBlock() instanceof PlushieBlock) {
                    ICurioRenderer.register(item, PlushieCurioRenderer::new);
                }
            }
        });
    }

    public static ModelPart bakeLayer(ModelLayerLocation layerLocation) {
        return Minecraft.getInstance().getEntityModels().bakeLayer(layerLocation);
    }
}

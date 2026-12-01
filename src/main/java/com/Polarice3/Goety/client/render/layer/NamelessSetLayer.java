package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.items.INamelessDyeable;
import com.Polarice3.Goety.client.render.DoppelgangerRenderer.State;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.NecroCapeModel;
import com.Polarice3.Goety.common.entities.ally.Doppelganger;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class NamelessSetLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final String ROOT = "textures/models/curios/nameless_cape";
    private static final Identifier TEXTURE = Goety.location(ROOT + ".png");
    private static final Identifier COLORLESS = Goety.location(ROOT + "_colorless.png");
    private static final Identifier TINT = Goety.location(ROOT + "_colorless_layer.png");
    private final NecroCapeModel<AvatarRenderState> crownModel;
    private final NecroCapeModel<AvatarRenderState> capeModel;

    public NamelessSetLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet models) {
        super(parent);
        this.crownModel = new NecroCapeModel<>(models.bakeLayer(ModModelLayer.NAMELESS_CROWN));
        this.capeModel = new NecroCapeModel<>(models.bakeLayer(ModModelLayer.NECRO_CAPE));
    }

    public static void extract(Doppelganger entity, State state) {
        state.undeadClone = entity.isUndeadClone();
        state.crownColor = -1;
        state.namelessCapeColor = -1;
        if (state.undeadClone && entity.getTrueOwner() instanceof Player player) {
            state.crownColor = color(CuriosFinder.findCurio(player, ModItems.NAMELESS_CROWN.get()));
            state.namelessCapeColor = color(CuriosFinder.findCurio(player, ModItems.NAMELESS_CAPE.get()));
        }
    }

    private static int color(ItemStack stack) {
        return stack.getItem() instanceof INamelessDyeable item && item.hasCustomColor(stack) ? item.getColor(stack) : -1;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, AvatarRenderState avatar, float yRot, float xRot) {
        State state = (State) avatar;
        if (state.undeadClone && !state.isInvisible) {
            this.submitPiece(this.crownModel, state.crownColor, state, pose, nodes, light);
            this.submitPiece(this.capeModel, state.namelessCapeColor, state, pose, nodes, light);
        }
    }

    private void submitPiece(NecroCapeModel<AvatarRenderState> model, int color, State state,
                             PoseStack pose, SubmitNodeCollector nodes, int light) {
        renderColoredCutoutModel(model, color == -1 ? TEXTURE : COLORLESS, pose, nodes, light, state, -1, 2);
        if (color != -1) {
            renderColoredCutoutModel(model, TINT, pose, nodes, LightCoordsUtil.FULL_SKY, state, ARGB.opaque(color), 3);
        }
    }
}

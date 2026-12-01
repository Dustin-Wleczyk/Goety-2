package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.client.render.LichModeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import java.util.ArrayList;
import java.util.List;

public class LichCuriosLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private final RenderLayerParent<AvatarRenderState, PlayerModel> parent;
    private final EntityRendererProvider.Context context;

    public LichCuriosLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityRendererProvider.Context context) {
        super(parent);
        this.parent = parent;
        this.context = context;
    }

    public static List<WornCurio> extractCurios(LivingEntity wearer) {
        var inventory = CuriosApi.getCuriosInventoryOrNull(wearer);
        if (inventory == null) {
            return List.of();
        }
        List<WornCurio> result = new ArrayList<>();
        inventory.getCurios().forEach((id, handler) -> {
            var slots = handler.getStacks();
            var cosmetics = handler.getCosmeticStacks();
            var states = handler.getRenders();
            for (int i = 0; i < slots.getSlots(); i++) {
                ItemStack stack = cosmetics.getStackInSlot(i);
                boolean cosmetic = !stack.isEmpty();
                boolean visible = states.size() > i && states.get(i);
                if (!cosmetic && visible) {
                    stack = slots.getStackInSlot(i);
                }
                if (!stack.isEmpty()) {
                    ICurioRenderer renderer = ICurioRenderer.getOrNull(stack);
                    if (renderer != null) {
                        result.add(new WornCurio(stack.copy(), new SlotContext(id, wearer, i, cosmetic, visible), renderer));
                    }
                }
            }
        });
        return List.copyOf(result);
    }

    @Override
    public void submit(PoseStack poses, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch) {
        if (state instanceof LichModeRenderer.State lich) {
            for (WornCurio curio : lich.curios) {
                poses.pushPose();
                curio.renderer().render(curio.stack(), curio.slot(), poses, collector, light, state, this.parent, this.context, yaw, pitch);
                poses.popPose();
            }
        }
    }

    public record WornCurio(ItemStack stack, SlotContext slot, ICurioRenderer renderer) {
    }
}

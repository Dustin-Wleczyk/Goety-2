package com.Polarice3.Goety.client.render.item;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.items.INamelessDyeable;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.NamelessStaffModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.joml.Vector3fc;

import java.util.function.Consumer;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class CustomItemsRenderer implements SpecialModelRenderer<CustomItemsRenderer.StaffState> {
    private static final Identifier STAFF = texture("nameless_staff_model");
    private static final Identifier ORB = texture("nameless_staff_orb");
    private static final Identifier DYED_ORB = texture("nameless_staff_orb_colorless");
    private static final Identifier ORB_MID = texture("nameless_staff_orb_mid");
    private static final Identifier ORB_CENTER = texture("nameless_staff_orb_center");
    private static final Identifier DYED_ORB_CENTER = texture("nameless_staff_orb_center_colorless");
    private static int ticksExisted;
    private final NamelessStaffModel model;

    private CustomItemsRenderer(NamelessStaffModel model) {
        this.model = model;
    }

    private static Identifier texture(String name) {
        return Goety.location("textures/item/" + name + ".png");
    }

    public static void incrementTick() {
        ++ticksExisted;
    }

    @SubscribeEvent
    public static void register(RegisterSpecialModelRendererEvent event) {
        event.register(Goety.location("nameless_staff"), Unbaked.CODEC);
    }

    @Override
    public StaffState extractArgument(ItemStack stack) {
        int color = stack.getItem() instanceof INamelessDyeable dyeable ? dyeable.getColor(stack) : -1;
        var minecraft = Minecraft.getInstance();
        int ticks = minecraft.player != null && !minecraft.isPaused() ? minecraft.player.tickCount : ticksExisted;
        return new StaffState(color, ticks + minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }

    @Override
    public void submit(StaffState state, PoseStack poses, SubmitNodeCollector collector, int light, int overlay,
                       boolean foil, int outlineColor) {
        boolean dyed = state.color() >= 0;
        int color = dyed ? ARGB.opaque(state.color()) : -1;
        int fullLight = LightCoordsUtil.FULL_BRIGHT;

        poses.pushPose();
        transform(poses);
        var base = foil ? RenderTypes.armorCutoutNoCullGlint(STAFF) : RenderTypes.armorCutoutNoCull(STAFF);
        collector.submitModel(this.model, 0.0F, poses, base, light, overlay, -1, null, outlineColor);
        collector.order(1).submitModel(this.model, state.ticks(), poses, RenderTypes.eyes(dyed ? DYED_ORB : ORB),
                fullLight, OverlayTexture.NO_OVERLAY, color, null, outlineColor);
        collector.order(2).submitModel(this.model, state.ticks(), poses, RenderTypes.eyes(ORB_MID),
                fullLight, OverlayTexture.NO_OVERLAY, -1, null, outlineColor);
        collector.order(3).submitModel(this.model, state.ticks(), poses,
                RenderTypes.entityTranslucentEmissive(dyed ? DYED_ORB_CENTER : ORB_CENTER),
                fullLight, OverlayTexture.NO_OVERLAY, color, null, outlineColor);
        poses.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer) {
        PoseStack poses = new PoseStack();
        transform(poses);
        this.model.root().getExtentsForGui(poses, consumer);
    }

    private static void transform(PoseStack poses) {
        poses.translate(0.5F, 0.5F, 0.5F);
        poses.scale(1.0F, -1.0F, -1.0F);
    }

    public record StaffState(int color, float ticks) {
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<StaffState> {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(Unbaked::new);

        @Override
        public SpecialModelRenderer<StaffState> bake(SpecialModelRenderer.BakingContext context) {
            return new CustomItemsRenderer(new NamelessStaffModel(context.entityModelSet().bakeLayer(ModModelLayer.NAMELESS_STAFF)));
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}

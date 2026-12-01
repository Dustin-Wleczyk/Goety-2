package com.Polarice3.Goety.client.render.item;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.block.ModBlockLayer;
import com.Polarice3.Goety.client.render.block.PlushieBlockEntityRenderer;
import com.Polarice3.Goety.client.render.model.PlushieModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.joml.Vector3fc;

import java.util.function.Consumer;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public class PlushieItemRenderer implements SpecialModelRenderer<Identifier> {
    private final PlushieModel model;
    private final boolean gui;

    public PlushieItemRenderer(PlushieModel model, boolean gui) {
        this.model = model;
        this.gui = gui;
    }

    @SubscribeEvent
    public static void register(RegisterSpecialModelRendererEvent event) {
        event.register(Goety.location("plushie"), Unbaked.CODEC);
    }

    @Override
    public Identifier extractArgument(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem item) {
            return PlushieBlockEntityRenderer.getTexture(item.getBlock().defaultBlockState());
        }
        return Goety.location("textures/entity/plushie/0.png");
    }

    @Override
    public void submit(Identifier texture, PoseStack poses, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
        poses.pushPose();
        this.transform(poses);
        var layer = foil ? RenderTypes.armorCutoutNoCullGlint(texture) : RenderTypes.entityTranslucent(texture);
        collector.submitModel(this.model, PlushieModel.Pose.ITEM, poses, layer, light, overlay, outline);
        poses.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer) {
        PoseStack poses = new PoseStack();
        this.transform(poses);
        this.model.setupAnim(PlushieModel.Pose.ITEM);
        this.model.root().getExtentsForGui(poses, consumer);
    }

    private void transform(PoseStack poses) {
        if (this.gui) {
            poses.translate(0.5F, 0.5F, 0.5F);
            poses.rotateDegrees(Axis.XP, 30.0F);
            poses.rotateDegrees(Axis.YP, 45.0F);
            poses.translate(-0.5F, -0.25F, -0.5F);
        }
        poses.translate(0.5F, 0.0F, 0.5F);
        poses.scale(-0.5F, -0.5F, 0.5F);
    }

    private record Unbaked(boolean gui) implements SpecialModelRenderer.Unbaked<Identifier> {
        private static final MapCodec<Unbaked> CODEC = Codec.BOOL.optionalFieldOf("gui_pose", false).xmap(Unbaked::new, Unbaked::gui);

        @Override
        public SpecialModelRenderer<Identifier> bake(SpecialModelRenderer.BakingContext context) {
            return new PlushieItemRenderer(new PlushieModel(context.entityModelSet().bakeLayer(ModBlockLayer.PLUSHIE)), this.gui);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}

package com.Polarice3.Goety.client.render.item;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.block.*;
import com.Polarice3.Goety.client.render.model.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.joml.Vector3fc;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class GoetySkullItemRenderer implements NoDataSpecialModelRenderer {
    private final SkullModelBase model;
    private final Style style;
    private final boolean guiPose;
    private final SkullModelBase.State pose = new SkullModelBase.State();

    private GoetySkullItemRenderer(SkullModelBase model, Style style, boolean guiPose) {
        this.model = model;
        this.style = style;
        this.guiPose = guiPose;
        this.pose.yRot = 180.0F;
    }

    @SubscribeEvent
    public static void register(RegisterSpecialModelRendererEvent event) {
        event.register(Goety.location("decorative_skull"), Unbaked.CODEC);
    }

    @Override
    public void submit(PoseStack poses, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outlineColor) {
        poses.pushPose();
        transform(poses);
        var layer = this.style == Style.TALL_SKULL
                ? RenderTypes.entityCutoutZOffset(this.style.texture)
                : foil ? RenderTypes.itemTranslucentGlint(this.style.texture) : RenderTypes.entityTranslucent(this.style.texture);
        collector.submitModel(this.model, this.pose, poses, layer, light, OverlayTexture.NO_OVERLAY, outlineColor);
        poses.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer) {
        PoseStack poses = new PoseStack();
        transform(poses);
        this.model.setupAnim(this.pose);
        this.model.root().getExtentsForGui(poses, consumer);
    }

    private void transform(PoseStack poses) {
        if (this.guiPose) {
            poses.translate(0.5F, 0.5F, 0.5F);
            poses.rotateDegrees(Axis.XP, 30.0F);
            poses.rotateDegrees(Axis.YP, 45.0F);
            poses.translate(-0.5F, -0.25F, -0.5F);
        }
        GoetySkullBlockRenderer.transform(poses, null, this.style.scale);
    }

    private enum Style implements StringRepresentable {
        TALL_SKULL(ModBlockLayer.TALL_SKULL, TallSkullBlockEntityRenderer.TEXTURE, TallSkullModel::new, 1.0F),
        REDSTONE_GOLEM_SKULL(ModBlockLayer.REDSTONE_GOLEM_SKULL, RedstoneGolemSkullBlockEntityRenderer.TEXTURE, RedstoneGolemSkullModel::new, 0.5F),
        GRAVE_GOLEM_SKULL(ModBlockLayer.GRAVE_GOLEM_SKULL, GraveGolemSkullBlockEntityRenderer.TEXTURE, GraveGolemSkullModel::new, 0.5F),
        REDSTONE_MONSTROSITY_HEAD(ModBlockLayer.REDSTONE_MONSTROSITY_HEAD, RedstoneMonstrosityHeadBlockEntityRenderer.TEXTURE, RedstoneMonstrosityHeadModel::new, 0.25F),
        GRAVE_MONSTROSITY_HEAD(ModBlockLayer.GRAVE_MONSTROSITY_HEAD, GraveMonstrosityHeadBlockEntityRenderer.TEXTURE, GraveMonstrosityHeadModel::new, 0.25F);

        private final ModelLayerLocation layer;
        private final Identifier texture;
        private final Function<ModelPart, SkullModelBase> modelFactory;
        private final float scale;

        Style(ModelLayerLocation layer, Identifier texture, Function<ModelPart, SkullModelBase> modelFactory, float scale) {
            this.layer = layer;
            this.texture = texture;
            this.modelFactory = modelFactory;
            this.scale = scale;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private record Unbaked(Style style, boolean guiPose) implements SpecialModelRenderer.Unbaked<Void> {
        private static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                StringRepresentable.fromEnum(Style::values).fieldOf("kind").forGetter(Unbaked::style),
                Codec.BOOL.optionalFieldOf("gui_pose", false).forGetter(Unbaked::guiPose)
        ).apply(instance, Unbaked::new));

        @Override
        public SpecialModelRenderer<Void> bake(SpecialModelRenderer.BakingContext context) {
            SkullModelBase model = this.style.modelFactory.apply(context.entityModelSet().bakeLayer(this.style.layer));
            return new GoetySkullItemRenderer(model, this.style, this.guiPose);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}

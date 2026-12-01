package com.Polarice3.Goety.client.render.item;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.block.BlackCrystalRenderer;
import com.Polarice3.Goety.client.render.block.ModBlockLayer;
import com.Polarice3.Goety.client.render.block.SarcophagusRenderer;
import com.Polarice3.Goety.client.render.block.SculpturedStatueRenderer;
import com.Polarice3.Goety.client.render.model.SarcophagusModel;
import com.Polarice3.Goety.common.blocks.SarcophagusBlock;
import com.Polarice3.Goety.common.blocks.SculpturedStatueBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.joml.Vector3fc;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class DecorativeBlockItemRenderer implements SpecialModelRenderer<DecorativeBlockItemRenderer.State> {
    private final Kind kind;
    private final boolean gui;
    private final Model<State> model;
    private final Model<State> slimModel;

    private DecorativeBlockItemRenderer(Kind kind, boolean gui, SpecialModelRenderer.BakingContext context) {
        this.kind = kind;
        this.gui = gui;
        var layers = context.entityModelSet();
        switch (kind) {
            case STATUE -> {
                this.model = adapt(new SculpturedStatueRenderer.StatueModel(layers.bakeLayer(ModBlockLayer.SCULPTURED_STATUE)), state -> 0);
                this.slimModel = adapt(new SculpturedStatueRenderer.StatueModel(layers.bakeLayer(ModBlockLayer.SCULPTURED_STATUE_SLIM)), state -> 0);
            }
            case SARCOPHAGUS -> {
                this.model = adapt(new SarcophagusModel(layers.bakeLayer(ModModelLayer.SARCOPHAGUS)), state -> SarcophagusModel.Pose.DISPLAY);
                this.slimModel = this.model;
            }
            case CRYSTAL -> {
                ModelPart crystal = layers.bakeLayer(ModBlockLayer.BLACK_CRYSTAL).getChild("crystal");
                this.model = new Model<>(crystal, RenderTypes::entityTranslucent) {};
                this.slimModel = this.model;
            }
            default -> throw new IllegalArgumentException("Unknown decorative model " + kind);
        }
    }

    private static <S> Model<State> adapt(Model<S> model, Function<State, S> pose) {
        return new Model<>(model.root(), model.renderType()) {
            @Override
            public void setupAnim(State state) {
                model.setupAnim(pose.apply(state));
            }
        };
    }

    @SubscribeEvent
    public static void register(RegisterSpecialModelRendererEvent event) {
        event.register(Goety.location("decorative_block"), Unbaked.CODEC);
    }

    @Override
    public State extractArgument(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem item) {
            var block = item.getBlock();
            if (block instanceof SculpturedStatueBlock statue) {
                return new State(SculpturedStatueRenderer.getTexture(block.defaultBlockState()), statue.isSlim(), 0.0F, 0.0F);
            }
            if (block instanceof SarcophagusBlock) {
                var state = block.defaultBlockState();
                return new State(SarcophagusRenderer.getTexture(state), false, state.getValue(SarcophagusBlock.FACING).toYRot(), 0.0F);
            }
        }
        Minecraft minecraft = Minecraft.getInstance();
        float ticks = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        return new State(BlackCrystalRenderer.TEXTURE, false, 0.0F, ticks);
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
        Model<State> selected = state.slim() ? this.slimModel : this.model;
        poses.pushPose();
        this.transform(poses, state);
        var type = foil ? RenderTypes.armorCutoutNoCullGlint(state.texture()) : selected.renderType(state.texture());
        collector.submitModel(selected, state, poses, type, light, overlay, outline);
        poses.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer) {
        PoseStack poses = new PoseStack();
        State state = new State(BlackCrystalRenderer.TEXTURE, false, 0.0F, 0.0F);
        this.transform(poses, state);
        this.model.setupAnim(state);
        this.model.root().getExtentsForGui(poses, consumer);
    }

    private void transform(PoseStack poses, State state) {
        switch (this.kind) {
            case CRYSTAL -> BlackCrystalRenderer.transform(poses, state.ticks());
            case SARCOPHAGUS -> SarcophagusRenderer.transform(poses, state.yaw());
            case STATUE -> {
                if (this.gui) {
                    poses.translate(0.5F, 0.5F, 0.5F);
                    poses.rotateDegrees(Axis.XP, 30.0F);
                    poses.rotateDegrees(Axis.YP, 45.0F);
                    poses.translate(-0.5F, -0.25F, -0.5F);
                }
                poses.translate(0.5D, 0.0D, 0.5D);
                poses.scale(-0.25F, -0.25F, 0.25F);
                poses.rotateDegrees(Axis.YP, 180.0F);
            }
        }
    }

    public record State(Identifier texture, boolean slim, float yaw, float ticks) {
    }

    private enum Kind implements StringRepresentable {
        STATUE, SARCOPHAGUS, CRYSTAL;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private record Unbaked(Kind kind, boolean gui) implements SpecialModelRenderer.Unbaked<State> {
        private static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                StringRepresentable.fromEnum(Kind::values).fieldOf("kind").forGetter(Unbaked::kind),
                Codec.BOOL.optionalFieldOf("gui_pose", false).forGetter(Unbaked::gui)
        ).apply(instance, Unbaked::new));

        @Override
        public SpecialModelRenderer<State> bake(SpecialModelRenderer.BakingContext context) {
            return new DecorativeBlockItemRenderer(this.kind, this.gui, context);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}

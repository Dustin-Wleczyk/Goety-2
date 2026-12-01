package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.client.render.BlockRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Stolem from @lothrazar's codes:<a href="https://github.com/Lothrazar/FLib/blob/trunk/1.20.1/src/main/java/com/lothrazar/library/util/RenderBlockUtils.java">...</a>
 */
public class RenderBlockUtils {
    public static final int FULL_LIGHT = 0xF000F0;

    public static void setNormal(VertexConsumer consumer, Matrix3fc matrix, float x, float y, float z) {
        consumer.setNormal(
                matrix.m00() * x + matrix.m10() * y + matrix.m20() * z,
                matrix.m01() * x + matrix.m11() * y + matrix.m21() * z,
                matrix.m02() * x + matrix.m12() * y + matrix.m22() * z);
    }

    public static void renderCube(Matrix4f matrix, VertexConsumer builder, ColorUtil color, float alpha) {
        float red = color.red(), green = color.green(), blue = color.blue();
        float startX = 0, startY = 0, startZ = -1, endX = 1, endY = 1, endZ = 0;
        //down
        builder.addVertex(matrix, startX, startY, startZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, endX, startY, startZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, endX, startY, endZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, startX, startY, endZ).setColor(red, green, blue, alpha);
        //up
        builder.addVertex(matrix, startX, endY, startZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, startX, endY, endZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, endX, endY, endZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, endX, endY, startZ).setColor(red, green, blue, alpha);
        //east
        builder.addVertex(matrix, startX, startY, startZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, startX, endY, startZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, endX, endY, startZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, endX, startY, startZ).setColor(red, green, blue, alpha);
        //west
        builder.addVertex(matrix, startX, startY, endZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, endX, startY, endZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, endX, endY, endZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, startX, endY, endZ).setColor(red, green, blue, alpha);
        //south
        builder.addVertex(matrix, endX, startY, startZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, endX, endY, startZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, endX, endY, endZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, endX, startY, endZ).setColor(red, green, blue, alpha);
        //north
        builder.addVertex(matrix, startX, startY, startZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, startX, startY, endZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, startX, endY, endZ).setColor(red, green, blue, alpha);
        builder.addVertex(matrix, startX, endY, startZ).setColor(red, green, blue, alpha);
    }

    /**
     * This block-rendering function from direwolf20 MIT open source project <a href="https://github.com/Direwolf20-MC/BuildingGadgets/blob/1.15/LICENSE.md">...</a>
     */
    public static void renderModelBrightnessColorQuads(PoseStack.Pose matrixEntry, VertexConsumer builder, float red, float green, float blue, float alpha, List<BakedQuad> quads,
                                                       int combinedLights, int combinedOverlay) {
        var data = new QuadInstance();
        data.setLightCoords(combinedLights);
        data.setOverlayCoords(combinedOverlay);
        for (BakedQuad quad : quads) {
            int color = quad.materialInfo().isTinted() ? ARGB.colorFromFloat(alpha, red, green, blue)
                    : ARGB.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F);
            data.setColor(color);
            builder.putBakedQuad(matrixEntry, quad, data);
        }
    }

    public static int calculateGlowLight(int light, int glow) {
        if (glow >= 15) {
            return FULL_LIGHT;
        }
        int blockLight = LightCoordsUtil.block(light);
        int skyLight = LightCoordsUtil.sky(light);
        return LightCoordsUtil.pack(Math.max(blockLight, glow), Math.max(skyLight, glow));
    }

    public static int getColorARGB(FluidStack fluidStack) {
        if (fluidStack.isEmpty()) {
            return -1;
        }
        var model = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(fluidStack.getFluid().defaultFluidState());
        var tint = model.fluidTintSource();
        return tint == null ? -1 : tint.colorAsStack(fluidStack);
    }

    public static float getRed(int color) {
        return (color >> 16 & 0xFF) / 255.0F;
    }

    public static float getGreen(int color) {
        return (color >> 8 & 0xFF) / 255.0F;
    }

    public static float getBlue(int color) {
        return (color & 0xFF) / 255.0F;
    }

    public static float getAlpha(int color) {
        return (color >> 24 & 0xFF) / 255.0F;
    }

    public static void renderAsBlock(ClientLevel level, BlockPos center, List<BlockPos> positions, PoseStack pose,
                                     SubmitNodeCollector collector, ItemStack stack, float alpha, float scale) {
        renderAsBlock(level, center, positions, pose, collector, Block.byItem(stack.getItem()).defaultBlockState(), alpha, scale);
    }

    public static void renderAsBlock(ClientLevel level, BlockPos center, List<BlockPos> positions, PoseStack pose,
                                     SubmitNodeCollector collector, BlockState state, float alpha, float scale) {
        var minecraft = Minecraft.getInstance();
        var model = minecraft.getModelManager().getBlockStateModelSet().get(state);
        var colors = minecraft.getBlockColors();
        for (BlockPos pos : positions) {
            var parts = new ArrayList<BlockStateModelPart>();
            model.collectParts(net.minecraft.util.RandomSource.create(state.getSeed(pos)), parts);
            var quads = new ArrayList<BakedQuad>();
            for (BlockStateModelPart part : parts) {
                quads.addAll(part.getQuads(null));
                for (Direction direction : Direction.values()) {
                    quads.addAll(part.getQuads(direction));
                }
            }
            var tint = colors.getTintSource(state, 0);
            ColorUtil color = tint == null ? ColorUtil.WHITE : new ColorUtil(tint.colorInWorld(state, level, pos));
            pose.pushPose();
            pose.translate(pos.getX() - center.getX() - 0.0005, pos.getY() - center.getY() - 0.0005,
                    pos.getZ() - center.getZ() - 0.0005);
            pose.scale(scale, scale, scale);
            collector.submitCustomGeometry(pose, BlockRenderType.FAKE_BLOCK,
                    (matrix, output) -> renderModelBrightnessColorQuads(matrix, output, color.red(), color.green(),
                            color.blue(), alpha, quads, FULL_LIGHT, OverlayTexture.NO_OVERLAY));
            pose.popPose();
        }
    }

    public static void renderOutline(BlockPos view, BlockPos pos, PoseStack pose, SubmitNodeCollector collector,
                                     float scale, ColorUtil color) {
        renderColourCubes(pose, collector, Vec3.atLowerCornerOf(view), Map.of(pos, color), scale, 0.125F);
    }

    public static BlockHitResult getLookingAt(Player player, int range) {
        return (BlockHitResult) player.pick(range, 0F, false);
    }

    public static void renderColourCubes(PoseStack pose, SubmitNodeCollector collector, Vec3 view,
                                         Map<BlockPos, ColorUtil> positions, float scale, float alpha) {
        positions.forEach((pos, color) -> {
            pose.pushPose();
            pose.translate(pos.getX() - view.x - 0.005, pos.getY() - view.y - 0.005, pos.getZ() - view.z - 0.005);
            pose.scale(scale, scale, scale);
            pose.rotateDegrees(Axis.YP, -90.0F);
            collector.submitCustomGeometry(pose, BlockRenderType.COLOURED_CUBE,
                    (matrix, output) -> renderCube(matrix.pose(), output, color, alpha));
            pose.popPose();
        });
    }

    public static void createBox(SubmitNodeCollector collector, PoseStack pose, Vec3 camera, BlockPos pos) {
        float[] rainbow = getRandomColour();
        int color = ARGB.colorFromFloat(1.0F, rainbow[0], rainbow[1], rainbow[2]);
        Vec3 offset = Vec3.atLowerCornerOf(pos).subtract(camera);
        if (offset.lengthSqr() > 200.0D * 200.0D) {
            offset = offset.add(offset.normalize().scale(200.0D));
        }
        pose.pushPose();
        pose.translate(offset.x, offset.y, offset.z);
        collector.submitShapeOutline(pose, Shapes.block(), BlockRenderType.TOMB_LINES, color, 2.5F, false);
        pose.popPose();
    }

    public static float[] getRandomColour() {
        long c = (System.currentTimeMillis() / 15L) % 360L;
        float[] color = getHSBtoRGBF(c / 360f, 1f, 1f);
        return color;
    }

    /**
     * From <a href="https://github.com/Lothrazar/SimpleTomb/blob/704bad5a33731125285d700c489bfe2c3a9e387d/src/main/java/com/lothrazar/simpletomb/helper/WorldHelper.java#L163">...</a>
     */
    public static float[] getHSBtoRGBF(float hue, float saturation, float brightness) {
        int r = 0;
        int g = 0;
        int b = 0;
        if (saturation == 0.0F) {
            r = g = b = (int) (brightness * 255.0F + 0.5F);
        }
        else {
            float h = (hue - (float) Math.floor(hue)) * 6.0F;
            float f = h - (float) Math.floor(h);
            float p = brightness * (1.0F - saturation);
            float q = brightness * (1.0F - saturation * f);
            float t = brightness * (1.0F - saturation * (1.0F - f));
            switch ((int) h) {
                case 0:
                    r = (int) (brightness * 255.0F + 0.5F);
                    g = (int) (t * 255.0F + 0.5F);
                    b = (int) (p * 255.0F + 0.5F);
                    break;
                case 1:
                    r = (int) (q * 255.0F + 0.5F);
                    g = (int) (brightness * 255.0F + 0.5F);
                    b = (int) (p * 255.0F + 0.5F);
                    break;
                case 2:
                    r = (int) (p * 255.0F + 0.5F);
                    g = (int) (brightness * 255.0F + 0.5F);
                    b = (int) (t * 255.0F + 0.5F);
                    break;
                case 3:
                    r = (int) (p * 255.0F + 0.5F);
                    g = (int) (q * 255.0F + 0.5F);
                    b = (int) (brightness * 255.0F + 0.5F);
                    break;
                case 4:
                    r = (int) (t * 255.0F + 0.5F);
                    g = (int) (p * 255.0F + 0.5F);
                    b = (int) (brightness * 255.0F + 0.5F);
                    break;
                case 5:
                    r = (int) (brightness * 255.0F + 0.5F);
                    g = (int) (p * 255.0F + 0.5F);
                    b = (int) (q * 255.0F + 0.5F);
            }
        }
        return new float[] {
                r / 255.0F,
                g / 255.0F,
                b / 255.0F,
        };
    }
}

package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.mixin.ModelPartChildrenAccess;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

public class ModelUtil {
    public static Optional<Vec3> getThirdPersonPlayerHandPosition(Player player, EntityRenderDispatcher renderDispatcher, float yaw, float partialTick, HumanoidArm arm, Vec3 offset) {
        if (!(player instanceof AbstractClientPlayer clientPlayer)
                || !(renderDispatcher.extractEntity(clientPlayer, partialTick) instanceof AvatarRenderState avatar)) {
            return Optional.empty();
        }
        PlayerModel model = renderDispatcher.getRenderer(avatar).getModel();
        model.setupAnim(avatar);

        PoseStack stack = new PoseStack();
        stack.translate(Mth.lerp(partialTick, player.xo, player.getX()), Mth.lerp(partialTick, player.yo, player.getY()),
                Mth.lerp(partialTick, player.zo, player.getZ()));
        stack.rotateDegrees(Axis.YP, -yaw + 180.0F);
        stack.scale(-0.9375F, -0.9375F, 0.9375F);
        stack.translate(0, -1.5F, 0);
        model.translateToHand(avatar, arm, stack);
        Vector4f point = new Vector4f((float) offset.x, (float) offset.y, (float) offset.z, 1).mul(stack.last().pose());
        Vec3 position = new Vec3(point.x, point.y, point.z);
        return Optional.of(player.position().add(position.subtract(player.position()).scale(player.getScale())));
    }

    public static Stream<String> getAllPartNames(ModelPart root) {
        var children = ((ModelPartChildrenAccess) (Object) root).goety$children();
        return Stream.concat(children.keySet().stream(), children.values().stream().flatMap(ModelUtil::getAllPartNames));
    }

    public static Optional<ModelPart> findPart(ModelPart root, String name) {
        if ("root".equals(name)) {
            return Optional.of(root);
        }
        var children = ((ModelPartChildrenAccess) (Object) root).goety$children();
        ModelPart part = children.get(name);
        if (part != null) {
            return Optional.of(part);
        }
        return children.values().stream().map(child -> findPart(child, name)).flatMap(Optional::stream).findFirst();
    }

    public static Map<String, ModelPartPose> saveModelSnapshot(List<String> allPartNames, Function<String, Optional<ModelPart>> getter) {
        Map<String, ModelPartPose> snapshot = new HashMap<>();
        for (String name : allPartNames) {
            getter.apply(name).ifPresent(part ->
                    snapshot.put(name, new ModelPartPose(
                            part.x, part.y, part.z,
                            part.xRot, part.yRot, part.zRot,
                            part.xScale, part.yScale, part.zScale,
                            part.visible
                    )));
        }
        return snapshot;
    }

    public static void loadPoseFromSnapshot(Map<String, ModelPartPose> snapshot, Function<String, Optional<ModelPart>> getter) {
        snapshot.forEach((name, pose) ->
                getter.apply(name).ifPresent(part -> {
                    part.x = pose.x();
                    part.y = pose.y();
                    part.z = pose.z();
                    part.xRot = pose.xRot();
                    part.yRot = pose.yRot();
                    part.zRot = pose.zRot();
                    part.xScale = pose.xScale();
                    part.yScale = pose.yScale();
                    part.zScale = pose.zScale();
                    part.visible = pose.visible();
                }));
    }
}

package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.IllusionCapeLayer;
import com.Polarice3.Goety.client.render.layer.NamelessSetLayer;
import com.Polarice3.Goety.client.render.model.LichModeModel;
import com.Polarice3.Goety.common.entities.ally.Doppelganger;
import com.Polarice3.Goety.utils.LichdomHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class DoppelgangerRenderer extends HumanoidMobRenderer<Doppelganger, AvatarRenderState, PlayerModel> {
    private static final Identifier LICH_TEXTURE = Goety.location("textures/entity/lich.png");
    private final PlayerModel normalModel;
    private final PlayerModel slimModel;
    private final PlayerModel lichModel;

    public DoppelgangerRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.normalModel = this.getModel();
        this.slimModel = new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        this.lichModel = new LichModeModel(context.bakeLayer(ModModelLayer.LICH));
        this.addLayer(new IllusionCapeLayer(this, context.getModelSet()));
        this.addLayer(new NamelessSetLayer(this, context.getModelSet()));
        for (boolean slim : new boolean[]{false, true}) {
            ArmorModelSet<HumanoidModel<AvatarRenderState>> armor = ArmorModelSet.bake(
                    slim ? ModelLayers.PLAYER_SLIM_ARMOR : ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new);
            this.addLayer(new HumanoidArmorLayer<AvatarRenderState, PlayerModel, HumanoidModel<AvatarRenderState>>(
                    this, armor, context.getEquipmentRenderer()) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, AvatarRenderState avatar, float yRot, float xRot) {
                    State state = (State) avatar;
                    if (slim == (state.slim && !state.lich)) {
                        super.submit(pose, nodes, light, avatar, yRot, xRot);
                    }
                }
            });
        }
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Doppelganger entity, AvatarRenderState avatar, float partialTick) {
        super.extractRenderState(entity, avatar, partialTick);
        State state = (State) avatar;
        state.lich = LichdomHelper.isInLichMode(entity.getTrueOwner());
        state.hasLegs = !state.lich || !(entity.getTrueOwner() instanceof Player player) || LichdomHelper.hasLegs(player);
        state.slim = "slim".equals(entity.getModelName());
        state.texture = state.lich ? LICH_TEXTURE : entity.getSkinTextureLocation();
        state.showHat = entity.isModelPartShown(PlayerModelPart.HAT);
        state.showJacket = entity.isModelPartShown(PlayerModelPart.JACKET);
        state.showLeftPants = entity.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
        state.showRightPants = entity.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
        state.showLeftSleeve = entity.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
        state.showRightSleeve = entity.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);

        ArmPose main = getArmPose(entity, InteractionHand.MAIN_HAND);
        ArmPose off = main.isTwoHanded() ? (entity.getOffhandItem().isEmpty() ? ArmPose.EMPTY : ArmPose.ITEM)
                : getArmPose(entity, InteractionHand.OFF_HAND);
        state.rightArmPose = entity.getMainArm() == HumanoidArm.RIGHT ? main : off;
        state.leftArmPose = entity.getMainArm() == HumanoidArm.LEFT ? main : off;
        this.extractFlight(entity, state, partialTick);
        IllusionCapeLayer.extract(entity, state, partialTick);
        NamelessSetLayer.extract(entity, state);
    }

    @Override
    public void submit(AvatarRenderState avatar, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        State state = (State) avatar;
        this.model = state.lich ? this.lichModel : state.slim ? this.slimModel : this.normalModel;
        super.submit(avatar, pose, nodes, camera);
    }

    @Override
    protected void scale(AvatarRenderState state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public Identifier getTextureLocation(AvatarRenderState state) {
        return ((State) state).texture;
    }

    @Override
    public Vec3 getRenderOffset(AvatarRenderState state) {
        return state.isCrouching ? new Vec3(0.0, -0.125, 0.0) : super.getRenderOffset(state);
    }

    private static ArmPose getArmPose(Doppelganger entity, InteractionHand hand) {
        ItemStack item = entity.getItemInHand(hand);
        if (item.isEmpty()) {
            return ArmPose.EMPTY;
        }
        if (entity.getUsedItemHand() == hand && entity.getUseItemRemainingTicks() > 0) {
            return switch (item.getUseAnimation()) {
                case BLOCK -> ArmPose.BLOCK;
                case BOW -> ArmPose.BOW_AND_ARROW;
                case SPEAR -> ArmPose.THROW_TRIDENT;
                case CROSSBOW -> ArmPose.CROSSBOW_CHARGE;
                default -> ArmPose.ITEM;
            };
        }
        return entity.getCurrentSwing() == null && item.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(item)
                ? ArmPose.CROSSBOW_HOLD : ArmPose.ITEM;
    }

    private void extractFlight(Doppelganger entity, State state, float partialTick) {
        state.fallFlyingTimeInTicks = entity.getFallFlyingTicks() + partialTick;
        state.shouldApplyFlyingYRot = false;
        state.swimPitch = entity.isInWater()
                || entity.isInFluidType((swimmer, fluid, height) -> swimmer.canSwimInFluidType(fluid)) ? -90.0F - entity.getXRot() : -90.0F;
        if (state.isFallFlying) {
            Vec3 view = entity.getViewVector(partialTick);
            Vec3 movement = entity.getDeltaMovement();
            double length = Math.sqrt(movement.horizontalDistanceSqr() * view.horizontalDistanceSqr());
            if (length > 0.0) {
                double dot = (movement.x * view.x + movement.z * view.z) / length;
                double cross = movement.x * view.z - movement.z * view.x;
                state.shouldApplyFlyingYRot = true;
                state.flyingYRot = (float) (Math.signum(cross) * Math.acos(Mth.clamp(dot, -1.0, 1.0)));
            }
        }
    }

    @Override
    protected void setupRotations(AvatarRenderState avatar, PoseStack pose, float bodyRot, float scale) {
        super.setupRotations(avatar, pose, bodyRot, scale);
        State state = (State) avatar;
        if (state.isFallFlying) {
            if (!state.isAutoSpinAttack) {
                pose.rotateDegrees(Axis.XP, state.fallFlyingScale() * (-90.0F - state.xRot));
            }
            if (state.shouldApplyFlyingYRot) {
                pose.rotate(Axis.YP, state.flyingYRot);
            }
        } else if (state.swimAmount > 0.0F) {
            pose.rotateDegrees(Axis.XP, Mth.lerp(state.swimAmount, 0.0F, state.swimPitch));
            if (state.isVisuallySwimming) {
                pose.translate(0.0, -1.0, 0.3);
            }
        }
    }

    public static final class State extends LichModeRenderer.State {
        private boolean lich;
        private boolean slim;
        private float swimPitch;
        private Identifier texture;
        public Identifier capeTexture;
        public boolean undeadClone;
        public int crownColor;
        public int namelessCapeColor;
    }
}

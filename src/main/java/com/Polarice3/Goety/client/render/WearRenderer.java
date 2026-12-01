package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.DarkRobeModel;
import com.Polarice3.Goety.client.render.model.GloveModel;
import com.Polarice3.Goety.client.render.model.NecroCapeModel;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.curios.EternalCauldronItem;
import com.Polarice3.Goety.common.items.curios.NecroGarbs;
import com.Polarice3.Goety.common.items.curios.UnholyHatItem;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.LichdomHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import javax.annotation.Nullable;
import java.util.Objects;

public final class WearRenderer implements ICurioRenderer {
    private final Identifier texture;
    private final Model<Pose> clothing;
    private final ModelPart robeCape;
    private final GloveModel firstPersonGloves;

    public WearRenderer(Identifier texture, HumanoidModel<HumanoidRenderState> model) {
        this.texture = texture;
        this.robeCape = model instanceof DarkRobeModel
                ? CuriosRenderer.bakeLayer(ModModelLayer.DARK_ROBE).getChild("cape") : null;
        this.firstPersonGloves = model instanceof GloveModel
                ? new GloveModel(CuriosRenderer.bakeLayer(ModModelLayer.GLOVE)) : null;
        this.clothing = new Model<>(model.root(), model.renderType()) {
            @Override
            public void setupAnim(Pose pose) {
                model.setupAnim(pose.humanoid());
                if (model instanceof DarkRobeModel) {
                    model.head.visible = pose.hood();
                } else if (model instanceof NecroCapeModel<?> cape) {
                    cape.applyCapeAnimation(pose.humanoid(), pose.floating(), pose.mountStep(), pose.mountSpeed());
                }
            }
        };
    }

    private Identifier getTexture(LivingEntity livingEntity) {
        if (Objects.equals(this.texture, CuriosRenderer.render("necro_cape.png"))){
            if (ItemConfig.NecroCapeChangeTexture.get()) {
                if (CuriosFinder.hasFrostRobes(livingEntity)) {
                    return CuriosRenderer.render("necro_cape_crypt.png");
                } else if (CuriosFinder.hasAbyssRobes(livingEntity)){
                    return CuriosRenderer.render("necro_cape_abyss.png");
                } else if (CuriosFinder.hasNetherRobe(livingEntity)){
                    return CuriosRenderer.render("necro_cape_nether.png");
                } else if (CuriosFinder.hasWildRobe(livingEntity)){
                    return CuriosRenderer.render("necro_cape_wild.png");
                }
            }
        } else if (Objects.equals(this.texture, CuriosRenderer.render("unholy_hat.png"))){
            if (MobUtil.healthIsHalved(livingEntity)) {
                return CuriosRenderer.render("unholy_hat_red.png");
            }
        } else if (Objects.equals(this.texture, CuriosRenderer.render("unholy_hat_halo.png"))){
            if (MobUtil.healthIsHalved(livingEntity)) {
                return CuriosRenderer.render("unholy_hat_halo_red.png");
            }
        } else if (Objects.equals(this.texture, CuriosRenderer.render("eternal_cauldron.png"))){
            ItemStack itemStack = CuriosFinder.findCurio(livingEntity, ModItems.ETERNAL_CAULDRON.get());
            if (EternalCauldronItem.getBottle(itemStack).isEmpty()) {
                return CuriosRenderer.render("eternal_cauldron_empty.png");
            }
        }
        return texture;
    }

    @Nullable
    public static WearRenderer getRenderer(ItemStack stack) {
        return ICurioRenderer.getOrNull(stack) instanceof WearRenderer renderer ? renderer : null;
    }

    public static boolean capedRobe(ItemStack stack) {
        return stack.is(ModItems.GRAND_ROBE.get()) || stack.is(ModItems.FROST_ROBE.get())
                || stack.is(ModItems.FROST_ROBE_CRYO.get()) || stack.is(ModItems.WIND_ROBE.get())
                || stack.is(ModItems.STORM_ROBE.get());
    }

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack, SlotContext slot, PoseStack poses, SubmitNodeCollector collector,
            int light, S renderState, RenderLayerParent<S, M> layerParent, EntityRendererProvider.Context context,
            float yRotation, float xRotation) {
        if (!(renderState instanceof HumanoidRenderState humanoid)) {
            return;
        }
        LivingEntity wearer = slot.entity();
        Identifier texture = this.getTexture(wearer);
        boolean hood = !humanoid.isInvisible && ItemConfig.ShowRobeHoods.get()
                && CuriosFinder.noHeadWear(wearer) && humanoid.headEquipment.isEmpty();
        boolean floating = wearer instanceof Player player && LichdomHelper.isLich(player)
                && LichdomHelper.isInLichMode(player) && !LichdomHelper.hasLegs(player);
        float mountStep = 0.0F;
        float mountSpeed = -1.0F;
        if (wearer.getVehicle() instanceof LivingEntity mount && mount.isAlive()) {
            mountStep = mount.walkAnimation.position(renderState.partialTick) * (mount.isBaby() ? 3.0F : 1.0F);
            mountSpeed = Math.min(mount.walkAnimation.speed(renderState.partialTick), 1.0F);
        }
        Pose pose = new Pose(humanoid, hood, floating, mountStep, mountSpeed);
        boolean dyed = stack.getItem() instanceof NecroGarbs garb && garb.isNameless && garb.hasCustomColor(stack);
        Identifier base = dyed ? CuriosRenderer.render("nameless_cape_colorless.png") : texture;
        collector.submitModel(this.clothing, pose, poses, base, light, OverlayTexture.NO_OVERLAY, renderState.outlineColor);
        if (stack.getItem() instanceof UnholyHatItem) {
            String glow = MobUtil.healthIsHalved(wearer) ? "unholy_hat_halo_red.png" : "unholy_hat_halo.png";
            collector.order(1).submitModel(this.clothing, pose, poses, ModRenderType.wraith(CuriosRenderer.render(glow)),
                    LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0x26FFFFFF, null, renderState.outlineColor);
        }
        if (dyed && stack.getItem() instanceof NecroGarbs garb) {
            RenderType overlay = this.clothing.renderType(CuriosRenderer.render("nameless_cape_colorless_layer.png"));
            collector.order(1).submitModel(this.clothing, pose, poses, overlay, LightCoordsUtil.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY, 0xFF000000 | garb.getColor(stack), null, renderState.outlineColor);
        }
        if (this.robeCape != null && renderState instanceof AvatarRenderState avatar && !avatar.isInvisible
                && capedRobe(stack) && ItemConfig.RobeCape.get() && !CuriosFinder.hasUndeadCape(wearer)
                && (!avatar.showCape || avatar.skin.cape() == null) && !avatar.chestEquipment.is(Items.ELYTRA)) {
            poses.pushPose();
            poses.translate(0.0D, avatar.isCrouching ? 0.1D : 0.0D, 0.125D);
            poses.rotateDegrees(Axis.XP, 6.0F + avatar.capeLean / 2.0F + avatar.capeFlap);
            poses.rotateDegrees(Axis.ZP, avatar.capeLean2 / 2.0F);
            poses.rotateDegrees(Axis.YP, 180.0F - avatar.capeLean2 / 2.0F);
            collector.submitModelPart(this.robeCape, poses, RenderTypes.entityCutout(texture),
                    light, OverlayTexture.NO_OVERLAY, null);
            poses.popPose();
        }
    }

    public void renderFirstPersonArm(PoseStack poses, SubmitNodeCollector collector, int light,
                                     Player player, HumanoidArm side, boolean foil) {
        if (this.firstPersonGloves == null || player.isSpectator()) {
            return;
        }
        ModelPart arm = side == HumanoidArm.LEFT ? this.firstPersonGloves.leftArm : this.firstPersonGloves.rightArm;
        Identifier texture = this.getTexture(player);
        RenderType layer = foil ? RenderTypes.armorCutoutNoCullGlint(texture) : this.firstPersonGloves.renderType(texture);
        collector.submitModelPart(arm, poses, layer, light, OverlayTexture.NO_OVERLAY, null);
    }

    private record Pose(HumanoidRenderState humanoid, boolean hood, boolean floating, float mountStep, float mountSpeed) {
    }
}

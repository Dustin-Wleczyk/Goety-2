package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.VizierAuraLayer;
import com.Polarice3.Goety.client.render.layer.VizierCapeLayer;
import com.Polarice3.Goety.client.render.model.VizierModel;
import com.Polarice3.Goety.client.render.model.VizierModel.State;
import com.Polarice3.Goety.common.entities.boss.Vizier;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.HolidayUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;

public class VizierRenderer extends MobRenderer<Vizier, State, VizierModel> {
    protected static final Identifier TEXTURE = Goety.location("textures/entity/illagers/vizier.png");
    protected static final Identifier CHRISTMAS = Goety.location("textures/entity/illagers/vizier_christmas.png");

    public VizierRenderer(EntityRendererProvider.Context context) {
        super(context, new VizierModel(context.bakeLayer(ModModelLayer.VIZIER)), 0.5F);
        this.addLayer(new VizierAuraLayer(this, context.getModelSet()));
        this.addLayer(new VizierCapeLayer(this, context.bakeLayer(ModModelLayer.VIZIER).getChild("cape")));
        this.addLayer(new ItemInHandLayer<State, VizierModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
                if (state.charging) {
                    super.submit(pose, collector, light, state, yaw, pitch);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Vizier entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTick);
        state.texture = HolidayUtil.isChristmasMonth() && MobsConfig.HolidaySkins.get() ? CHRISTMAS : TEXTURE;
        state.armPose = entity.getArmPose();
        state.charging = entity.isCharging();
        state.powered = entity.isPowered();
        state.riding = entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
        state.intro.copyFrom(entity.introAnimationState);
        state.death.copyFrom(entity.deathAnimationState);
        state.showCape = !entity.isInvisible() && entity.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
        if (state.showCape) {
            double x = Mth.lerp((double) partialTick, entity.xCloakO, entity.xCloak) - Mth.lerp(partialTick, entity.xo, entity.getX());
            double y = Mth.lerp((double) partialTick, entity.yCloakO, entity.yCloak) - Mth.lerp(partialTick, entity.yo, entity.getY());
            double z = Mth.lerp((double) partialTick, entity.zCloakO, entity.zCloak) - Mth.lerp(partialTick, entity.zo, entity.getZ());
            double forwardX = Mth.sin(entity.yBodyRot * Mth.DEG_TO_RAD);
            double forwardZ = -Mth.cos(entity.yBodyRot * Mth.DEG_TO_RAD);
            float bob = Mth.lerp(partialTick, entity.oBob, entity.bob);
            float walkDistance = Mth.lerp(partialTick, entity.previousCapeWalkDistance, entity.moveDist);
            state.capeFlap = Mth.clamp((float) y * 10.0F, -6.0F, 32.0F) + Mth.sin(walkDistance * 6.0F) * 32.0F * bob;
            if (entity.isCrouching()) {
                state.capeFlap += 25.0F;
            }
            state.capeLean = Mth.clamp((float) (x * forwardX + z * forwardZ) * 100.0F, 0.0F, 150.0F);
            state.capeSide = Mth.clamp((float) (x * forwardZ - z * forwardX) * 100.0F, -20.0F, 20.0F);
        }
    }

    @Override
    protected int getBlockLightLevel(Vizier entity, BlockPos pos) {
        return 15;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }
}

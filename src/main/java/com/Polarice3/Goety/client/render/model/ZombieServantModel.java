package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.UndeadRenderState;
import net.minecraft.client.renderer.entity.state.VillagerDataHolderRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.VillagerData;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public class ZombieServantModel extends HumanoidModel<ZombieServantModel.State> {
    public ZombieServantModel(ModelPart root) {
        super(root);
    }

    protected ZombieServantModel(ModelPart root, Function<Identifier, RenderType> renderType) {
        super(root, renderType);
    }

    @Override
    protected void setupAttackAnimation(State state) {
        super.setupAttackAnimation(state);
        AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, state.aggressive, state);
    }

    public static class State extends UndeadRenderState implements VillagerDataHolderRenderState {
        public boolean aggressive;
        public boolean converting;
        public boolean customTexture;
        public Identifier texture;
        public @Nullable VillagerData villagerData;

        @Override
        public @Nullable VillagerData getVillagerData() {
            return this.villagerData;
        }
    }
}

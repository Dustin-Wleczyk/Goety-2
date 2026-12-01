package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.MagmaCubeServantModel;
import com.Polarice3.Goety.common.entities.ally.MagmaCubeServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class MagmaCubeServantRenderer extends GoetySlimeRenderer<MagmaCubeServant, MagmaCubeServantModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/slime/magma_cube_servant.png");
    private static final Identifier ORIGINAL = Identifier.withDefaultNamespace("textures/entity/slime/magmacube.png");
    private static final Identifier SECRET = Goety.location("textures/entity/servants/slime/magma_cube_servant_secret.png");

    public MagmaCubeServantRenderer(EntityRendererProvider.Context context) {
        super(context, new MagmaCubeServantModel(context.bakeLayer(ModModelLayer.MAGMA_CUBE)));
        this.addDetails(new MagmaCubeServantModel(context.bakeLayer(ModModelLayer.MAGMA_CUBE)));
    }

    @Override
    protected int getBlockLightLevel(MagmaCubeServant entity, BlockPos pos) {
        return 15;
    }

    @Override
    protected float getShadowRadius(State state) {
        return 0.25F;
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        this.scaleCube(state, pose);
    }

    @Override
    public void extractRenderState(MagmaCubeServant entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.size = entity.getSize();
        state.squish = Mth.lerp(partialTick, entity.oSquish, entity.squish);
        state.secretTexture = entity.isInterested() ? SECRET : null;
        state.texture = entity.isHostile() || !MobsConfig.MagmaCubeServantTexture.get() ? ORIGINAL : TEXTURE;
    }
}

package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.vehicle.ModBoat;
import com.Polarice3.Goety.common.entities.vehicle.ModChestBoat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;

import java.util.EnumMap;
import java.util.Map;

public class ModBoatRenderer extends EntityRenderer<AbstractBoat, ModBoatRenderer.State> {
    private final Map<ModBoat.Type, BoatRenderer> renderers = new EnumMap<>(ModBoat.Type.class);

    public ModBoatRenderer(EntityRendererProvider.Context context, boolean chest) {
        super(context);
        this.shadowRadius = 0.8F;
        for (ModBoat.Type type : ModBoat.Type.values()) {
            ModelLayerLocation layer = chest ? createChestBoatModelName(type) : createBoatModelName(type);
            this.renderers.put(type, new BoatRenderer(context, layer));
        }
    }

    public static ModelLayerLocation createBoatModelName(ModBoat.Type type) {
        return new ModelLayerLocation(Goety.location("boat/" + type.getName()), "main");
    }

    public static ModelLayerLocation createChestBoatModelName(ModBoat.Type type) {
        return new ModelLayerLocation(Goety.location("chest_boat/" + type.getName()), "main");
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AbstractBoat boat, State state, float partialTick) {
        ModBoat.Type type = boat instanceof ModChestBoat chest ? chest.getModBoatType() : ((ModBoat) boat).getModBoatType();
        state.renderer = this.renderers.get(type);
        state.renderer.extractRenderState(boat, state, partialTick);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        state.renderer.submit(state, pose, nodes, camera);
    }

    public static final class State extends BoatRenderState {
        private BoatRenderer renderer;
    }
}

package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelPart;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

final class GoetyModelAnimations {
    private final Supplier<ModelPart> root;
    private final Map<AnimationDefinition, KeyframeAnimation> animations = new IdentityHashMap<>();

    GoetyModelAnimations(Supplier<ModelPart> root) {
        this.root = root;
    }

    KeyframeAnimation get(AnimationDefinition definition) {
        return this.animations.computeIfAbsent(definition, animation -> animation.bake(this.root.get()));
    }
}

package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.google.common.collect.Maps;
import net.minecraft.util.Util;
import net.minecraft.resources.Identifier;

import java.util.Map;

public class TropicalSlimeTextures {
    public static final Map<Integer, Identifier> TEXTURES = Util.make(Maps.newHashMap(), (map) -> {
        for (int i = 0; i < 47; ++i){
            String s = String.valueOf(i + 1);
            map.put(i, location(s + ".png"));
        }
    });

    public static Identifier location(String path) {
        return Goety.location("textures/entity/servants/slime/fishes/" + path);
    }
}

package com.Polarice3.Goety.compat.botania;

import com.Polarice3.Goety.Goety;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;

public class BotaniaIntegration {
    public static boolean fillApothecary(BlockPos pos, Level world) {
        Object entity = world.getBlockEntity(pos);
        ApothecaryApi api = BotaniaApi.APOTHECARY;
        if (api == null || !api.type().isInstance(entity)) {
            return false;
        }
        try {
            if (api.getFluid().invoke(entity) == api.empty()) {
                api.setFluid().invoke(entity, api.water());
                return true;
            }
        } catch (ReflectiveOperationException e) {
            Goety.LOGGER.warn("Could not fill Botania's petal apothecary at {}", pos, e);
        }
        return false;
    }

    private record ApothecaryApi(Class<?> type, Method getFluid, Method setFluid, Object empty, Object water) {
    }

    private static class BotaniaApi {
        private static final @Nullable ApothecaryApi APOTHECARY = findApothecary();

        private static @Nullable ApothecaryApi findApothecary() {
            String typeName = "vazkii.botania.api.block.PetalApothecary";
            try {
                ClassLoader loader = BotaniaIntegration.class.getClassLoader();
                Class<?> type = Class.forName(typeName, false, loader);
                Class<?> state = Class.forName(typeName + "$State", false, loader);
                return new ApothecaryApi(type, type.getMethod("getFluid"), type.getMethod("setFluid", state),
                        state.getField("EMPTY").get(null), state.getField("WATER").get(null));
            } catch (ReflectiveOperationException | LinkageError e) {
                Goety.LOGGER.warn("Botania is loaded without the supported petal apothecary API", e);
                return null;
            }
        }
    }
}

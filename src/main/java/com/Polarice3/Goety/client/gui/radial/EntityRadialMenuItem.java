package com.Polarice3.Goety.client.gui.radial;

import net.minecraft.world.entity.EntitySpawnReason;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.nbt.NbtOps;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonParser;
import org.joml.Vector3f;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class EntityRadialMenuItem extends RadialMenuItem {
    public static final float SLICE_SIZE = 24.0F;
    public static final float SPIN_DEGREES_PER_TICK = 3.0F;
    public static final float TILT_DEGREES = 10.0F;

    private final String key;
    private final CompoundTag servantTag;
    @Nullable
    private LivingEntity preview;
    private boolean triedPreview;
    private boolean next;

    public EntityRadialMenuItem(GenericRadialMenu owner, String key, CompoundTag servantTag) {
        super(owner);
        this.key = key;
        this.servantTag = servantTag;
    }

    public String getKey() {
        return this.key;
    }

    public void setNext(boolean next) {
        this.next = next;
    }

    @Nullable
    public LivingEntity getPreview() {
        if (!this.triedPreview) {
            this.triedPreview = true;
            this.preview = createPreview(this.servantTag);
        }
        return this.preview;
    }

    public Component getName() {
        var level = Minecraft.getInstance().level;
        var ops = level == null ? NbtOps.INSTANCE : level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        var name = this.servantTag.read("CustomName", ComponentSerialization.CODEC, ops);
        if (name.isPresent()) {
            return name.get();
        }
        String legacy = this.servantTag.getStringOr("CustomName", "");
        if (!legacy.isBlank()) {
            try {
                var decoded = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(legacy)).result();
                if (decoded.isPresent()) {
                    return decoded.get();
                }
            } catch (IllegalArgumentException | com.google.gson.JsonParseException ignored) {
                // Some legacy captures stored a plain name.
            }
            return Component.literal(legacy);
        }
        EntityType<?> type = getType(this.servantTag);
        return type != null ? type.getDescription() : Component.translatable("info.goety.servant");
    }

    @Override
    public void draw(DrawingContext context) {
        LivingEntity entity = this.getPreview();
        if (entity != null) {
            renderSpinning(context.guiGraphics(), entity, context.x(), context.y(), SLICE_SIZE * (this.isHovered() ? 1.15F : 1.0F));
        } else {
            context.guiGraphics().centeredText(context.fontRenderer(), this.getName(), (int) context.x(), (int) context.y() - 4, 0xFFFFFFFF);
        }
        if (this.next) {
            context.guiGraphics().nextStratum();
            context.guiGraphics().centeredText(context.fontRenderer(), "▲", (int) context.x(), (int) (context.y() + SLICE_SIZE * 0.5F), 0xFFFFFF55);
        }
    }

    @Override
    public void drawTooltips(DrawingContext context) {
        List<Component> lines = new ArrayList<>();
        lines.add(this.getName());
        if (this.servantTag.contains("Health")) {
            lines.add(Component.translatable("info.goety.tesseract.health", String.format("%.1f", this.servantTag.getFloatOr("Health", 0.0F))).withStyle(ChatFormatting.GRAY));
        }
        lines.add(this.next
                ? Component.translatable("info.goety.tesseract.next").withStyle(ChatFormatting.GOLD)
                : Component.translatable("info.goety.tesseract.select").withStyle(ChatFormatting.DARK_PURPLE));
        context.guiGraphics().setTooltipForNextFrame(context.fontRenderer(), lines, Optional.empty(), (int) context.x(), (int) context.y());
    }

    @Nullable
    public static EntityType<?> getType(CompoundTag servantTag) {
        Identifier id = Identifier.tryParse(servantTag.getStringOr("ServantType", ""));
        return id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id) ? BuiltInRegistries.ENTITY_TYPE.getValue(id) : null;
    }

    @Nullable
    public static LivingEntity createPreview(CompoundTag servantTag) {
        Minecraft minecraft = Minecraft.getInstance();
        EntityType<?> type = getType(servantTag);
        if (minecraft.level == null || type == null) {
            return null;
        }
        Entity entity;
        try {
            entity = type.create(minecraft.level, EntitySpawnReason.LOAD);
        } catch (Throwable throwable) {
            return null;
        }
        if (!(entity instanceof LivingEntity living)) {
            return null;
        }
        try {
            EntitySaveData.loadAdditional(living, servantTag.copy());
        } catch (Throwable ignored) {
        }
        return living;
    }

    public static void renderSpinning(GuiGraphicsExtractor graphics, LivingEntity entity, float x, float y, float size) {
        Minecraft minecraft = Minecraft.getInstance();
        float largest = Math.max(entity.getBbWidth(), entity.getBbHeight());
        int scale = Math.max(1, Mth.floor(size / Math.max(largest, 0.25F)));
        float ticks = (minecraft.player != null ? minecraft.player.tickCount : 0)
                + minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float yaw = 180.0F + ticks * SPIN_DEGREES_PER_TICK;
        var state = minecraft.getEntityRenderDispatcher().extractEntity(entity, 1.0F);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = yaw;
            living.yRot = 0.0F;
            living.xRot = 0.0F;
        }

        Quaternionf tilt = new Quaternionf().rotateX(TILT_DEGREES * Mth.DEG_TO_RAD);
        Quaternionf pose = new Quaternionf().rotateZ(Mth.PI).mul(tilt);
        Vector3f translation = new Vector3f(0.0F, state.boundingBoxHeight / 2.0F, 0.0F);
        int radius = Mth.ceil(size * 0.75F);
        int centerX = Mth.floor(x);
        int centerY = Mth.floor(y);
        graphics.entity(state, scale, translation, pose, tilt,
                centerX - radius, centerY - radius, centerX + radius, centerY + radius);
    }
}

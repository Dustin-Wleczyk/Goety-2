package com.Polarice3.Goety.client.events;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.blocks.entities.IBarrack;
import com.Polarice3.Goety.api.blocks.entities.IOwnedBlock;
import com.Polarice3.Goety.api.blocks.entities.ITrainingBlock;
import com.Polarice3.Goety.api.blocks.entities.IWaystoneBlock;
import com.Polarice3.Goety.api.entities.IEnchanter;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.items.IPosHolder;
import com.Polarice3.Goety.api.items.IShowOutlines;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.client.audio.*;
import com.Polarice3.Goety.client.gui.overlay.SoulChangePopup;
import com.Polarice3.Goety.client.gui.screen.inventory.BrewRadialMenuScreen;
import com.Polarice3.Goety.client.gui.screen.inventory.FocusRadialMenuScreen;
import com.Polarice3.Goety.client.gui.screen.inventory.TesseractRadialMenuScreen;
import com.Polarice3.Goety.client.render.*;
import com.Polarice3.Goety.client.render.item.CustomItemsRenderer;
import com.Polarice3.Goety.client.render.model.LichModeModel;
import com.Polarice3.Goety.common.blocks.SarcophagusBlock;
import com.Polarice3.Goety.common.blocks.entities.*;
import com.Polarice3.Goety.common.crafting.CauldronSusStewRecipe;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ally.GuardianServant;
import com.Polarice3.Goety.common.entities.ally.Leapleaf;
import com.Polarice3.Goety.common.entities.ally.golem.FlameConstruct;
import com.Polarice3.Goety.common.entities.ally.golem.SquallGolem;
import com.Polarice3.Goety.common.entities.ally.illager.CrusherServant;
import com.Polarice3.Goety.common.entities.ally.illager.StormCasterServant;
import com.Polarice3.Goety.common.entities.ally.illager.WindCallerServant;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.boss.EnderKeeper;
import com.Polarice3.Goety.common.entities.boss.Vizier;
import com.Polarice3.Goety.common.entities.hostile.SkullLord;
import com.Polarice3.Goety.common.entities.hostile.Wight;
import com.Polarice3.Goety.common.entities.hostile.WitherNecromancer;
import com.Polarice3.Goety.common.entities.hostile.cultists.Crone;
import com.Polarice3.Goety.common.entities.hostile.cultists.Heresiarch;
import com.Polarice3.Goety.common.entities.hostile.ender.Endersent;
import com.Polarice3.Goety.common.entities.hostile.illagers.HostileRedstoneGolem;
import com.Polarice3.Goety.common.entities.hostile.illagers.HostileRedstoneMonstrosity;
import com.Polarice3.Goety.common.entities.hostile.illagers.StormCaster;
import com.Polarice3.Goety.common.entities.hostile.servants.Inferno;
import com.Polarice3.Goety.common.entities.neutral.ApostleShade;
import com.Polarice3.Goety.common.entities.neutral.CarrionFly;
import com.Polarice3.Goety.common.entities.neutral.InsectSwarm;
import com.Polarice3.Goety.common.entities.neutral.Wildfire;
import com.Polarice3.Goety.common.entities.projectiles.CorruptedBeam;
import com.Polarice3.Goety.common.entities.projectiles.IceStorm;
import com.Polarice3.Goety.common.entities.util.CameraShake;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.WaystoneItem;
import com.Polarice3.Goety.common.items.curios.GloveItem;
import com.Polarice3.Goety.common.items.curios.TargetingMonocleItem;
import com.Polarice3.Goety.common.items.magic.PatrolPlan;
import com.Polarice3.Goety.common.magic.spells.abyss.PrismaBeamSpell;
import com.Polarice3.Goety.common.magic.spells.abyss.WaterJetSpell;
import com.Polarice3.Goety.common.magic.spells.geomancy.BurrowingSpell;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.client.*;
import com.Polarice3.Goety.common.network.client.brew.CBrewBagKeyPacket;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.config.SpellConfig;
import com.Polarice3.Goety.init.ModKeybindings;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.*;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.util.context.ContextKey;
import net.minecraft.util.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.lwjgl.sdl.SDLMouse;
import com.Polarice3.Goety.mixin.ClientInputAccessor;
import com.Polarice3.Goety.client.render.EntityEffectsRenderState;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.*;
import java.util.function.Predicate;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (event.getLevel() instanceof ClientLevel){
            Minecraft minecraft = Minecraft.getInstance();
            SoundManager soundHandler = minecraft.getSoundManager();
            if (entity instanceof CorruptedBeam){
                soundHandler.play(new LoopSound(ModSounds.CORRUPT_BEAM_LOOP.get(), entity));
                soundHandler.play(new LoopSound(ModSounds.CORRUPT_BEAM_SOUL.get(), entity));
            }
            if (entity instanceof ApostleShade){
                soundHandler.play(new LoopSound(ModSounds.APOSTLE_SHADE.get(), entity));
            }
            if (entity instanceof Inferno){
                soundHandler.play(new LoopSound(ModSounds.INFERNO_LOOP.get(), entity));
            }
            if (entity instanceof Wildfire){
                soundHandler.play(new LoopSound(ModSounds.WILDFIRE_LOOP.get(), entity));
            }
            if (entity instanceof WindCallerServant || entity instanceof StormCaster || entity instanceof StormCasterServant){
                soundHandler.play(new LoopSound(ModSounds.FLIGHT.get(), 1.0F, 1.3F, entity));
            }
            if (entity instanceof InsectSwarm){
                soundHandler.play(new LoopSound(ModSounds.INSECT_SWARM.get(), entity));
            }
            if (entity instanceof CarrionFly){
                soundHandler.play(new LoopSound(ModSounds.FLY_LOOP.get(), 0.4F, 2.0F, entity));
            }
            if (entity instanceof Wight wight && !wight.isHallucination()){
                soundHandler.play(new WightLoopSound(wight));
            }
            if (entity instanceof IceStorm){
                soundHandler.play(new LoopSound(ModSounds.ICE_STORM_LOOP.get(), entity));
            }
            if (entity instanceof IEnchanter && entity instanceof LivingEntity livingEntity) {
                soundHandler.play(new EnchantBeamLoopSound(livingEntity));
            }
            if (entity instanceof FlameConstruct){
                soundHandler.play(new LoopSound(ModSounds.FLAME_CONSTRUCT_LOOP.get(), 0.15F, 1.0F, entity));
            }
        }
    }

    /**
     * Ripped from @BobMowzie's codes:<a href="https://github.com/BobMowzie/MowziesMobs/blob/master/src/main/java/com/bobmowzie/mowziesmobs/client/ClientEventHandler.java#L211">...</a>
     */
    @SubscribeEvent
    public static void onSetupCamera(ViewportEvent.ComputeCameraAngles event) {
        Player player = Minecraft.getInstance().player;
        float delta = event.getPartialTick();
        if (player != null) {
            float ticksExistedDelta = player.tickCount + delta;
            if (MainConfig.CameraShake.get() && !Minecraft.getInstance().isPaused()) {
                float shakeAmplitude = 0;
                for (CameraShake cameraShake : player.level().getEntitiesOfClass(CameraShake.class, player.getBoundingBox().inflate(20))) {
                    if (cameraShake.distanceTo(player) < cameraShake.getRadius()) {
                        shakeAmplitude += cameraShake.getShakeAmount(player, delta);
                    }
                }
                if (shakeAmplitude > 1.0F) {
                    shakeAmplitude = 1.0F;
                }
                event.setPitch((float) (event.getPitch() + shakeAmplitude * Math.cos(ticksExistedDelta * 3.0D + 2.0D) * 25.0D));
                event.setYaw((float) (event.getYaw() + shakeAmplitude * Math.cos(ticksExistedDelta * 5.0D + 1.0D) * 25.0D));
                event.setRoll((float) (event.getRoll() + shakeAmplitude * Math.cos(ticksExistedDelta * 4.0D) * 25.0D));
            }
        }
    }

    public static float PARTIAL_TICK = 0;

    @SubscribeEvent
    public static void renderTick(RenderFrameEvent.Pre event) {
        PARTIAL_TICK = event.getPartialTick().getGameTimeDeltaPartialTick(false);
    }

    @SubscribeEvent
    public static void onPlayerTickPre(PlayerTickEvent.Pre event) {
        onPlayerTick(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerTickPost(PlayerTickEvent.Post event) {
        onPlayerTick(event.getEntity());
    }

    private static void onPlayerTick(Player player) {
        if (SEHelper.hasCamera(player)){
            player.turn(0.0F, 0.0F);
            player.xxa = 0.0F;
            player.zza = 0.0F;
            player.setJumping(false);
        }
    }

    @SubscribeEvent
    public static void onInputInteract(InputEvent.InteractionKeyMappingTriggered event){
        AbstractClientPlayer player = Minecraft.getInstance().player;
        if (player != null){
            if (SEHelper.hasCamera(player)){
                if (event.isAttack() || event.isPickBlock() || event.isUseItem()){
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onItemUse(LivingEntityUseItemEvent.Start event){
        if (event.getEntity().level() instanceof ClientLevel){
            Minecraft minecraft = Minecraft.getInstance();
            SoundManager soundHandler = minecraft.getSoundManager();
            if (WandUtil.getSpell(event.getEntity()) != null && event.getItem().getItem() instanceof IWand){
                ISpell spells = WandUtil.getSpell(event.getEntity());
                if (spells != null) {
                    if (spells.loopSound(event.getEntity()) != null) {
                        soundHandler.play(new ItemLoopSound(spells.loopSound(event.getEntity()), event.getEntity()));
                    } else if (spells instanceof PrismaBeamSpell){
                        soundHandler.play(new GuardianLaserSound(event.getEntity()));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Pre event){
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        if (entity.level() instanceof ClientLevel){
            Minecraft minecraft = Minecraft.getInstance();
            SoundManager soundHandler = minecraft.getSoundManager();
            if (entity instanceof SquallGolem squallGolem){
                if (squallGolem.noveltyTick == 1) {
                    soundHandler.play(new SummonNoveltySound(squallGolem, ModSounds.SQUALL_GOLEM_ALERT.get()));
                }
            }
            if (event.getEntity() instanceof Leapleaf leapleaf){
                if (leapleaf.noveltyTick == 1) {
                    soundHandler.play(new SummonNoveltySound(leapleaf, ModSounds.LEAPLEAF_ALERT.get()));
                }
            }
            if (event.getEntity() instanceof GuardianServant guardianServant){
                if (guardianServant.playAttackSound){
                    soundHandler.play(new GuardianAttackSound(guardianServant));
                    guardianServant.playAttackSound = false;
                }
            }
            if (MainConfig.BossMusic.get()) {
                if (entity instanceof LivingEntity livingEntity) {
                    if (entity instanceof Wight wight && !wight.isNoAi()) {
                        playPreBossMusic(ModSounds.ENDERMAN_THEME_PRE.get(), ModSounds.ARENA_END.get(), wight, 0.75F, 1.0F, 64, true);
                    }
                    if ((MiscCapHelper.getMobTarget(livingEntity) instanceof Player)
                    || (MiscCapHelper.getMobTarget(livingEntity) instanceof OwnableEntity ownable && ownable.getOwner() instanceof Player)
                    || entity.getType().builtInRegistryHolder().is(ModTags.EntityTypes.GLOBAL_MUSIC_BOSS)) {
                        if (entity instanceof Apostle apostle && !apostle.isNoAi()) {
                            playBossMusic(ModSounds.APOSTLE_THEME.get(), ModSounds.APOSTLE_THEME_POST.get(), apostle);
                        }
                        if (entity instanceof Vizier vizier && !vizier.isNoAi()) {
                            playBossMusic(ModSounds.VIZIER_THEME.get(), vizier);
                        }
                        if (entity instanceof HostileRedstoneMonstrosity rm && !rm.isNoAi()) {
                            playBossMusic(ModSounds.RM_THEME.get(), ModSounds.BOSS_POST_2.get(), rm, 0.75F, 1.0F);
                        }
                        if (entity instanceof EnderKeeper enderKeeper && !enderKeeper.isNoAi() && !enderKeeper.isIntro()) {
                            playBossMusic(ModSounds.ENDER_KEEPER_THEME.get(), ModSounds.ENDER_KEEPER_THEME_POST.get(), enderKeeper, 0.75F, 0.825F);
                        }
                        if (entity instanceof HostileRedstoneGolem rm && !rm.isNoAi()) {
                            playBossMusic(ModSounds.RG_THEME.get(), ModSounds.BOSS_POST_2.get(), rm, 0.75F, 1.0F);
                        }
                        if (entity instanceof Endersent endersent && !endersent.isNoAi()) {
                            playBossMusic(ModSounds.ENDERSENT_THEME.get(), ModSounds.ARENA_END.get(), endersent, 0.75F, 1.0F);
                        }
                        if (entity instanceof Wight wight && !wight.isNoAi()) {
                            playBossMusic(ModSounds.ENDERMAN_THEME.get(), ModSounds.ARENA_END.get(), wight, 0.75F, 1.0F);
                        }
                        if (entity instanceof Crone crone && !crone.isNoAi()) {
                            playBossMusic(ModSounds.CRONE_THEME.get(), ModSounds.CRONE_THEME_POST.get(), crone, 0.75F, 1.0F);
                        }
                        if (entity instanceof Heresiarch heresiarch && !heresiarch.isNoAi()) {
                            playBossMusic(ModSounds.HERESIARCH_THEME.get(), ModSounds.ARENA_END.get(), heresiarch, 0.75F, 1.0F);
                        }
                        if (entity instanceof SkullLord skullLord && !skullLord.isNoAi()) {
                            playBossMusic(ModSounds.SKULL_LORD_THEME.get(), ModSounds.ARENA_END.get(), skullLord, 0.75F, 1.0F);
                        }
                        if (entity instanceof WitherNecromancer necromancer && !necromancer.isNoAi()) {
                            playBossMusic(ModSounds.WITHER_NECROMANCER_THEME.get(), ModSounds.ARENA_END.get(), necromancer, 0.75F, 1.0F);
                        }
                    }
                }
            }
        }
    }

    public static AbstractTickableSoundInstance PRE_BOSS_MUSIC;
    public static AbstractTickableSoundInstance BOSS_MUSIC;
    public static PostBossMusic POST_BOSS_MUSIC;

    public static void queuePostBossMusic(PostBossMusic music) {
        POST_BOSS_MUSIC = music;
        Minecraft.getInstance().getSoundManager().queueTickingSound(music);
    }

    private static boolean isStale(AbstractTickableSoundInstance music) {
        if (music == null) {
            return true;
        }
        if (music instanceof BossLoopMusic boss) {
            return boss.isStale();
        }
        if (music instanceof PreBossLoopMusic pre) {
            return pre.isStale();
        }
        return music.isStopped();
    }

    public static void stopBossMusic() {
        Minecraft minecraft = Minecraft.getInstance();
        if (PRE_BOSS_MUSIC != null) {
            minecraft.getSoundManager().stop(PRE_BOSS_MUSIC);
            PRE_BOSS_MUSIC = null;
        }
        if (BOSS_MUSIC != null) {
            minecraft.getSoundManager().stop(BOSS_MUSIC);
            BOSS_MUSIC = null;
        }
        if (POST_BOSS_MUSIC != null) {
            minecraft.getSoundManager().stop(POST_BOSS_MUSIC);
            POST_BOSS_MUSIC = null;
        }
    }

    public static void playPreBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob){
        playPreBossMusic(soundEvent, postBossMusic, mob, 1.0F, 1.0F, 0);
    }

    public static void playPreBossMusic(SoundEvent soundEvent, Mob mob, int withinRange){
        playPreBossMusic(soundEvent, ModSounds.BOSS_POST.get(), mob, 1.0F, 1.0F, withinRange);
    }

    public static void playPreBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob, int withinRange){
        playPreBossMusic(soundEvent, postBossMusic, mob, 1.0F, 1.0F, withinRange);
    }

    public static void playPreBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob, float volume, float pitch, int withinRange){
        playPreBossMusic(soundEvent, postBossMusic, mob, volume, pitch, withinRange, false);
    }

    public static void playPreBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob, float volume, float pitch, int withinRange, boolean mustSee){
        if (MainConfig.BossMusic.get()) {
            Minecraft minecraft = Minecraft.getInstance();
            boolean flag = true;
            if (mustSee) {
                Player player = Goety.PROXY.getPlayer();
                if (player != null) {
                    if (!MobUtil.hasVisualLineOfSight(player, mob)) {
                        flag = false;
                    }
                }
            }
            if (soundEvent != null && mob.isAlive()) {
                if (isStale(PRE_BOSS_MUSIC) && flag && PreBossLoopMusic.canPlayFor(mob)) {
                    PRE_BOSS_MUSIC = new PreBossLoopMusic(soundEvent, postBossMusic, mob, volume, pitch, withinRange, mustSee);
                }
            } else {
                PRE_BOSS_MUSIC = null;
            }
            if (PRE_BOSS_MUSIC != null && !minecraft.getSoundManager().isActive(PRE_BOSS_MUSIC)) {
                Minecraft.getInstance().getSoundManager().play(PRE_BOSS_MUSIC);
            }
        }
    }

    public static void playBossMusic(SoundEvent soundEvent, Mob mob){
        playBossMusic(soundEvent, mob, 1.0F, 1.0F);
    }

    public static void playBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob){
        playBossMusic(soundEvent, postBossMusic, mob, 1.0F, 1.0F);
    }

    public static void playBossMusic(SoundEvent soundEvent, Mob mob, float volume, float pitch){
        playBossMusic(soundEvent, ModSounds.BOSS_POST.get(), mob, volume, pitch);
    }

    public static void playBossMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mob, float volume, float pitch){
        if (MainConfig.BossMusic.get()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (soundEvent != null && mob.isAlive()) {
                if (isStale(BOSS_MUSIC)) {
                    BOSS_MUSIC = new BossLoopMusic(soundEvent, postBossMusic, mob, volume, pitch);
                }
            } else {
                BOSS_MUSIC = null;
            }
            if (BOSS_MUSIC != null && !minecraft.getSoundManager().isActive(BOSS_MUSIC)) {
                Minecraft.getInstance().getSoundManager().play(BOSS_MUSIC);
            }
        }
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOW)
    public static void renderGlove(RenderArmEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null || event.isCanceled() || !ItemConfig.FirstPersonGloves.get()) {
            return;
        }
        CuriosApi.getCuriosInventory(player).flatMap(inventory -> inventory.findFirstCurio(stack -> stack.getItem() instanceof GloveItem))
                .filter(slot -> slot.slotContext().visible()).ifPresent(slot -> {
                    WearRenderer renderer = WearRenderer.getRenderer(slot.stack());
                    if (renderer != null) {
                        renderer.renderFirstPersonArm(event.getPoseStack(), event.getSubmitNodeCollector(),
                                event.getLightCoords(), player, event.getArm(), slot.stack().hasFoil());
                    }
                });
    }

    @SubscribeEvent
    public static void renderArm(RenderArmEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (SEHelper.hasCamera(player) || (player.hasEffect(GoetyEffects.SHADOW_WALK)
                && player.getItemInHand(event.getArm() == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND).isEmpty())) {
            event.setCanceled(true);
            return;
        }
        if (!player.isSpectator() && LichdomHelper.isInLichMode(player)) {
            PoseStack poses = event.getPoseStack();
            ModelPart root = Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayer.LICH);
            ModelPart arm = root.getChild(event.getArm() == HumanoidArm.RIGHT ? "right_arm" : "left_arm");
            event.getSubmitNodeCollector().submitModelPart(arm, poses, RenderTypes.entityTranslucent(Goety.location("textures/entity/lich.png")),
                    event.getLightCoords(), OverlayTexture.NO_OVERLAY, null);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void renderHand(RenderHandEvent event){
        final AbstractClientPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            if (SEHelper.hasCamera(player)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRenderPre(RenderPlayerEvent.Pre<?> event) {
        EntityEffectsRenderState effects = event.getRenderState().getRenderData(EntityEffectsRenderState.KEY);
        if (effects != null && effects.hidePlayer()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void renderLichHUD(final RenderGuiLayerEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        final Player player = minecraft.player;

        if (LichdomHelper.isLich(player)){
            if (event.getName().equals(VanillaGuiLayers.FOOD_LEVEL)){
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void renderTesseractHUD(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.CROSSHAIR) && Minecraft.getInstance().gui.screen() instanceof TesseractRadialMenuScreen) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void renderArcaAmount(final RenderGuiLayerEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        final Player player = minecraft.player;

        if (player != null && event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            HitResult hitResult = minecraft.hitResult;
            Font fontRenderer = minecraft.font;
            var poseStack = event.getGuiGraphics().pose();
            if (minecraft.level != null) {
                if (hitResult instanceof BlockHitResult blockRayTraceResult) {
                    BlockEntity blockEntity = minecraft.level.getBlockEntity(blockRayTraceResult.getBlockPos());
                    int width = minecraft.getWindow().getGuiScaledWidth();
                    int height = minecraft.getWindow().getGuiScaledHeight();
                    if (blockEntity instanceof ArcaBlockEntity arcaTile) {
                        if ((player.isShiftKeyDown() || player.isCrouching())) {
                            if (arcaTile.getPlayer() == player && SEHelper.getSEActive(player)) {
                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 68));
                                int SoulEnergy = SEHelper.getSESouls(player);
                                int SoulEnergyTotal = MainConfig.MaxArcaSouls.get();
                                String s = Component.translatable("tooltip.goety.blockSoul").getString() + SoulEnergy + "/" + SoulEnergyTotal;
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().text(fontRenderer, s, (-l / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();
                            } else if (arcaTile.getPlayer() != null) {
                                poseStack.pushMatrix();
                                poseStack.translate((float)(width / 2), (float)(height - 60));
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + arcaTile.getPlayer().getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().text(fontRenderer, s, (-l / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();
                            }
                        }
                    } else if (blockEntity instanceof IOwnedBlock ownedBlock && ownedBlock.getPlayer() != null && ownedBlock.screenView()){
                        Player owner = ownedBlock.getPlayer();
                        if (owner != null) {
                            if (blockEntity instanceof ITrainingBlock trainingBlock) {
                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 58));
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + owner.getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().text(fontRenderer, s, (-l / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();

                                if (owner == player) {
                                    if (trainingBlock.reachedLimit()) {
                                        poseStack.pushMatrix();
                                        poseStack.translate((float) (width / 2), (float) (height - 116));
                                        String s0 = Component.translatable("info.goety.summon.limit").getString();
                                        int l0 = fontRenderer.width(s0);
                                        event.getGuiGraphics().text(fontRenderer, s0, (-l0 / 2), -4, 0xFFFFFFFF);
                                        poseStack.popMatrix();
                                    }
                                    poseStack.pushMatrix();
                                    poseStack.translate((float) (width / 2), (float) (height - 100));
                                    String mode = Component.translatable("tooltip.goety.blockGuard").getString();
                                    if (!trainingBlock.isGuarding()) {
                                        mode = Component.translatable("tooltip.goety.blockFollow").getString();
                                    }
                                    int length = fontRenderer.width(mode);
                                    event.getGuiGraphics().text(fontRenderer, mode, (-length / 2), -4, 0xFFFFFFFF);
                                    poseStack.popMatrix();
                                    if (trainingBlock.isSensorSensitive()) {
                                        poseStack.pushMatrix();
                                        poseStack.translate((float) (width / 2), (float) (height - 90));
                                        String s0 = Component.translatable("tooltip.goety.blockSense").getString();
                                        int l0 = fontRenderer.width(s0);
                                        event.getGuiGraphics().text(fontRenderer, s0, (-l0 / 2), -4, 0xFFFFFFFF);
                                        poseStack.popMatrix();
                                    }
                                    if (trainingBlock.isGrounding()) {
                                        poseStack.pushMatrix();
                                        poseStack.translate((float) (width / 2), (float) (height - 46));
                                        String s0 = Component.translatable("tooltip.goety.blockGrounded").getString();
                                        int l0 = fontRenderer.width(s0);
                                        event.getGuiGraphics().text(fontRenderer, s0, (-l0 / 2), -4, 0xFFFFFFFF);
                                        poseStack.popMatrix();
                                    }

                                    poseStack.pushMatrix();
                                    poseStack.translate((float) (width / 2), (float) (height - 68));
                                    String s1 = Component.translatable("tooltip.goety.blockTrain").getString() + trainingBlock.amountTrainLeft() + "/" + trainingBlock.maxTrainAmount() + " " + trainingBlock.getTrainMob().getDescription().getString();
                                    int l1 = fontRenderer.width(s1);
                                    event.getGuiGraphics().text(fontRenderer, s1, (-l1 / 2), -4, 0xFFFFFFFF);
                                    poseStack.popMatrix();

                                    poseStack.pushMatrix();
                                    int train = 64;
                                    train *= ((double) trainingBlock.getTrainingTime() / trainingBlock.getMaxTrainTime());
                                    event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, Goety.location("textures/gui/train_bar.png"), ((width - 64) / 2), (height - 86), 0, 0, 64, 16, 64, 32);
                                    event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, Goety.location("textures/gui/train_bar.png"), ((width - 64) / 2), (height - 86), 0, 16, train, 16, 64, 32);
                                    poseStack.popMatrix();
                                }
                            } else if (blockEntity instanceof IBarrack barrack) {
                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 58));
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + owner.getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().text(fontRenderer, s, (-l / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();

                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 68));
                                String s1 = Component.translatable("tooltip.goety.blockTrainType").getString() + Component.translatable(barrack.getCurrentMob()).getString();
                                int l1 = fontRenderer.width(s1);
                                event.getGuiGraphics().text(fontRenderer, s1, (-l1 / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();

                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 78));
                                String s2 = Component.translatable("tooltip.goety.brew.capacity").getString() + barrack.getCurrentAmount() + "/" + barrack.trainLimit();
                                int l2 = fontRenderer.width(s2);
                                event.getGuiGraphics().text(fontRenderer, s2, (-l2 / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();
                            } else if (blockEntity instanceof OminousIdolBlockEntity idol) {
                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 58));
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + owner.getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().text(fontRenderer, s, (-l / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();

                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 68));
                                String s2 = Component.translatable("tooltip.goety.idol.count").getString() + idol.getClientCount() + "/" + MainConfig.OminousIdolLimit.get();
                                int l2 = fontRenderer.width(s2);
                                event.getGuiGraphics().text(fontRenderer, s2, (-l2 / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();
                            } else if (blockEntity instanceof OminousDecreeBlockEntity decree) {
                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 58));
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + owner.getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().text(fontRenderer, s, (-l / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();

                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 68));
                                String s2 = Component.translatable("tooltip.goety.decree.mode").getString() + Component.translatable("tooltip.goety.decree." + decree.getMode().getName().toLowerCase(Locale.ROOT)).getString();
                                int l2 = fontRenderer.width(s2);
                                event.getGuiGraphics().text(fontRenderer, s2, (-l2 / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();
                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 78));
                                String s1 = Component.translatable("tooltip.goety.blockRange", decree.getRange()).getString();
                                int l1 = fontRenderer.width(s1);
                                event.getGuiGraphics().text(fontRenderer, s1, (-l1 / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();
                                if (decree.getEntityType() != null) {
                                    poseStack.pushMatrix();
                                    poseStack.translate((float) (width / 2), (float) (height - 88));
                                    String s3 = Component.translatable("tooltip.goety.decree.type").getString() + Component.translatable(decree.getEntityType().getDescriptionId()).getString();
                                    int l3 = fontRenderer.width(s3);
                                    event.getGuiGraphics().text(fontRenderer, s3, (-l3 / 2), -4, 0xFFFFFFFF);
                                    poseStack.popMatrix();
                                }
                            } else if ((player.isShiftKeyDown() || player.isCrouching()) && ownedBlock.getPlayer() != null) {
                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 68));
                                String s = Component.translatable("tooltip.goety.blockOwner").getString() + owner.getDisplayName().getString();
                                int l = fontRenderer.width(s);
                                event.getGuiGraphics().text(fontRenderer, s, (-l / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();
                            }
                        }
                    } else if (blockEntity instanceof CursedCageBlockEntity cageBlockEntity){
                        if (player.isShiftKeyDown() || player.isCrouching() && !cageBlockEntity.getItem().isEmpty()){
                            poseStack.pushMatrix();
                            poseStack.translate((float)(width / 2), (float)(height - 68));
                            String s = Component.translatable("tooltip.goety.blockSoul").getString() + cageBlockEntity.getSouls();
                            int l = fontRenderer.width(s);
                            event.getGuiGraphics().text(fontRenderer, s, (-l / 2), -4, 0xFFFFFFFF);
                            poseStack.popMatrix();
                        }
                    } else if (blockEntity instanceof BrewCauldronBlockEntity cauldronBlock){
                        if (player.isShiftKeyDown() || player.isCrouching()){
                            if (cauldronBlock.mode == BrewCauldronBlockEntity.Mode.BREWING){
                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 60));
                                String s1 = Component.translatable("tooltip.goety.brew.capacity").getString() + cauldronBlock.getCapacityUsed() + "/" + cauldronBlock.getCapacity();
                                int l2 = fontRenderer.width(s1);
                                event.getGuiGraphics().text(fontRenderer, s1, (-l2 / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();
                            } else if (cauldronBlock.mode == BrewCauldronBlockEntity.Mode.CRAFTING || cauldronBlock.mode == BrewCauldronBlockEntity.Mode.CRAFTED) {
                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 60));
                                String s1 = Component.translatable("tooltip.goety.crafting").getString() + cauldronBlock.getCraftedItem().getHoverName().getString();
                                int l2 = fontRenderer.width(s1);
                                event.getGuiGraphics().text(fontRenderer, s1, (-l2 / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();
                            }
                            poseStack.pushMatrix();
                            poseStack.translate((float)(width / 2), (float)(height - 68));
                            String s = Component.translatable("tooltip.goety.blockSoulCost").getString() + (cauldronBlock.getBrewCost() - cauldronBlock.soulTime);
                            int l = fontRenderer.width(s);
                            event.getGuiGraphics().text(fontRenderer, s, (-l / 2), -4, 0xFFFFFFFF);
                            poseStack.popMatrix();
                        }
                    } else if (blockEntity instanceof IWaystoneBlock waystoneBlock) {
                        GlobalPos globalPos = waystoneBlock.getPosition();
                        if ((player.isShiftKeyDown() || player.isCrouching()) && globalPos != null) {
                            poseStack.pushMatrix();
                            poseStack.translate((float) (width / 2), (float) (height - 60));
                            BlockPos blockPos = globalPos.pos();
                            String s1 = Component.translatable("tooltip.goety.arcaCoords", blockPos.getX(), blockPos.getY(), blockPos.getZ()).getString();
                            int l2 = fontRenderer.width(s1);
                            event.getGuiGraphics().text(fontRenderer, s1, (-l2 / 2), -4, 0xFFFFFFFF);
                            poseStack.popMatrix();
                            poseStack.pushMatrix();
                            poseStack.translate((float) (width / 2), (float) (height - 68));
                            String s = Component.translatable("tooltip.goety.arcaDimension", globalPos.dimension().identifier().toString()).getString();
                            int l = fontRenderer.width(s);
                            event.getGuiGraphics().text(fontRenderer, s, (-l / 2), -4, 0xFFFFFFFF);
                            poseStack.popMatrix();
                            if (waystoneBlock.getSoulCost() > 0) {
                                poseStack.pushMatrix();
                                poseStack.translate((float) (width / 2), (float) (height - 76));
                                String s0 = Component.translatable("tooltip.goety.blockSoulCost").getString() + waystoneBlock.getSoulCost();
                                int l0 = fontRenderer.width(s0);
                                event.getGuiGraphics().text(fontRenderer, s0, (-l0 / 2), -4, 0xFFFFFFFF);
                                poseStack.popMatrix();
                            }
                        }
                    } else if (blockEntity instanceof SculpturedStatueBlockEntity statueBlock) {
                        poseStack.pushMatrix();
                        poseStack.translate((float)(width / 2), (float)(height - 68));
                        String s = statueBlock.getBlockState().getBlock().getName().getString();
                        int l = fontRenderer.width(s);
                        event.getGuiGraphics().text(fontRenderer, s, (-l / 2), -4, 0xFFFFFFFF);
                        poseStack.popMatrix();
                    }
                }
            }
        }
    }

    private static final ColorUtil CUBE_COLOR = new ColorUtil(ChatFormatting.GOLD);
    private static final ContextKey<Map<BlockPos, ColorUtil>> POSITION_PREVIEWS =
            new ContextKey<>(Goety.location("position_previews"));

    @SubscribeEvent
    public static void extractPositionPreviews(ExtractLevelRenderStateEvent event) {
        Player player = Minecraft.getInstance().player;
        Map<BlockPos, ColorUtil> targets = new HashMap<>();
        if (player != null && player.isHolding(stack -> stack.getItem() instanceof IShowOutlines)) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = player.getItemInHand(hand);
                List<GlobalPos> positions;
                if (stack.getItem() instanceof PatrolPlan) {
                    positions = PatrolPlan.getList(stack);
                } else if (stack.getItem() instanceof WaystoneItem || stack.getItem() instanceof IPosHolder) {
                    GlobalPos position = IPosHolder.getPosition(stack);
                    positions = position == null ? List.of() : List.of(position);
                } else {
                    continue;
                }
                for (GlobalPos position : positions) {
                    if (position.dimension().equals(event.getLevel().dimension())) {
                        targets.put(position.pos().immutable(), CUBE_COLOR);
                    }
                }
            }
        }
        event.getRenderState().setRenderData(POSITION_PREVIEWS, Map.copyOf(targets));
    }

    @SubscribeEvent
    public static void submitPositionPreviews(SubmitCustomGeometryEvent event) {
        var state = event.getLevelRenderState();
        Map<BlockPos, ColorUtil> targets = state.getRenderData(POSITION_PREVIEWS);
        if (targets != null && !targets.isEmpty()) {
            RenderBlockUtils.renderColourCubes(event.getPoseStack(), event.getSubmitNodeCollector(),
                    state.cameraRenderState.pos, targets, 1.0F, 1.0F);
        }
    }

    private record WandBeams(List<BurrowingLaserRenderer.State> burrowing, List<PrismaBeamRenderer.State> prisma,
                             List<WaterJetRenderer.State> water) {
    }

    private static final ContextKey<WandBeams> WAND_BEAMS = new ContextKey<>(Goety.location("wand_beams"));

    @SubscribeEvent
    public static void extractWandBeams(ExtractLevelRenderStateEvent event) {
        Player observer = Minecraft.getInstance().player;
        if (observer == null) {
            return;
        }
        List<BurrowingLaserRenderer.State> burrowing = new ArrayList<>();
        List<PrismaBeamRenderer.State> prisma = new ArrayList<>();
        List<WaterJetRenderer.State> water = new ArrayList<>();
        float ticks = event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for (Player caster : event.getLevel().players()) {
            if (caster.distanceToSqr(observer) > 500.0 || !caster.isUsingItem()) {
                continue;
            }
            var spell = WandUtil.getSpell(caster);
            if (spell instanceof BurrowingSpell) {
                burrowing.add(BurrowingLaserRenderer.extract(caster, event.getCamera(), ticks));
            } else if (spell instanceof PrismaBeamSpell) {
                var beam = PrismaBeamRenderer.extract(caster, event.getCamera(), ticks);
                if (beam != null) {
                    prisma.add(beam);
                }
            } else if (spell instanceof WaterJetSpell) {
                water.add(WaterJetRenderer.extract(caster, event.getCamera(), ticks));
            }
        }
        event.getRenderState().setRenderData(WAND_BEAMS, new WandBeams(List.copyOf(burrowing), List.copyOf(prisma), List.copyOf(water)));
    }

    @SubscribeEvent
    public static void submitWandBeams(SubmitCustomGeometryEvent event) {
        var levelState = event.getLevelRenderState();
        WandBeams beams = levelState.getRenderData(WAND_BEAMS);
        if (beams == null) {
            return;
        }
        Vec3 camera = levelState.cameraRenderState.pos;
        PoseStack pose = event.getPoseStack();
        var collector = event.getSubmitNodeCollector();
        beams.burrowing.forEach(beam -> BurrowingLaserRenderer.submit(beam, camera, pose, collector));
        beams.prisma.forEach(beam -> PrismaBeamRenderer.submit(beam, camera, pose, collector));
        beams.water.forEach(beam -> WaterJetRenderer.submit(beam, camera, pose, collector));
    }

    @SubscribeEvent
    public static void RenderFire(ExtractBlockScreenEffectEvent event) {
        if (event.getOverlayType() == ExtractBlockScreenEffectEvent.OverlayType.FIRE) {
            if (event.getPlayer().hasEffect(GoetyEffects.SOUL_BURN)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void RenderHealthBarPre(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null){
            return;
        }

        if (minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer()
                && (player.hasEffect(GoetyEffects.SPASMS)
                || player.hasEffect(GoetyEffects.CURSED)
                || player.hasEffect(GoetyEffects.ACID_VENOM)
                || player.hasEffect(GoetyEffects.NECROSIS))) {
            setHearts(event);
        }

    }

    private static final Identifier CUSTOM_HEARTS = Goety.location("textures/gui/custom_hearts.png");

    private static int lastHealth;
    private static int displayHealth;
    private static long lastHealthTime;
    private static long healthBlinkTime;

    private static void setHearts(RenderGuiLayerEvent.Pre event) {
        Player player = Minecraft.getInstance().player;
        Minecraft mc = Minecraft.getInstance();
        if (player == null){
            return;
        }
        var gui = mc.gui.hud;
        GuiGraphicsExtractor stack = event.getGuiGraphics();
        int width = stack.guiWidth();
        int height = stack.guiHeight();
        event.setCanceled(true);
        int health = Mth.ceil(player.getHealth());
        int tickCount = gui.getGuiTicks();
        boolean highlight = healthBlinkTime > (long)tickCount && (healthBlinkTime - (long)tickCount) / 3L % 2L == 1L;
        if (health < lastHealth && player.damageCooldownTime > 0) {
            lastHealthTime = Util.getMillis();
            healthBlinkTime = (long)(tickCount + 20);
        } else if (health > lastHealth && player.damageCooldownTime > 0) {
            lastHealthTime = Util.getMillis();
            healthBlinkTime = (long)(tickCount + 10);
        }

        if (Util.getMillis() - lastHealthTime > 1000L) {
            lastHealth = health;
            displayHealth = health;
            lastHealthTime = Util.getMillis();
        }

        lastHealth = health;
        int healthLast = displayHealth;
        float healthMax = (float) player.getAttributeValue(Attributes.MAX_HEALTH);
        int absorption = Mth.ceil(player.getAbsorptionAmount());
        int healthRows = Mth.ceil((healthMax + (float)absorption) / 2.0F / 10.0F);
        int rowHeight = Math.max(10 - (healthRows - 2), 3);
        Random random = new Random();
        random.setSeed((long)tickCount * 312871L);
        int left = width / 2 - 91;
        int top = height - gui.leftHeight;
        gui.leftHeight += healthRows * rowHeight;
        if (rowHeight != 10) {
            gui.leftHeight += 10 - rowHeight;
        }

        int regen = -1;
        if (player.hasEffect(MobEffects.REGENERATION)) {
            regen = tickCount % Mth.ceil(healthMax + 5.0F);
        }

        int TOP = player.level().getLevelData().isHardcore() ? 9 : 0;
        if (highlight){
            TOP = player.level().getLevelData().isHardcore() ? 27 : 18;
        }
        int BACKGROUND = highlight ? 25 : 16;
        int heartX = 0;
        if (player.hasEffect(GoetyEffects.CURSED)){
            heartX = 52;
        } else if (player.hasEffect(GoetyEffects.ACID_VENOM)){
            heartX = 70;
        } else if (player.hasEffect(GoetyEffects.SPASMS)){
            heartX = 34;
        } else if (player.hasEffect(GoetyEffects.NECROSIS)){
            heartX = 88;
        }
        float absorptionRemaining = (float)absorption;

        for(int i = Mth.ceil((healthMax + (float)absorption) / 2.0F) - 1; i >= 0; --i) {
            int row = Mth.ceil((float)(i + 1) / 10.0F) - 1;
            int x = left + i % 10 * 8;
            int y = top - row * rowHeight;
            if (health <= 4) {
                y += random.nextInt(2);
            }

            if (i == regen) {
                y -= 2;
            }

            stack.blit(RenderPipelines.GUI_TEXTURED, CUSTOM_HEARTS, x, y, BACKGROUND, 0, 9, 9, 256, 256);
            if (highlight) {
                if (i * 2 + 1 < healthLast) {
                    stack.blit(RenderPipelines.GUI_TEXTURED, CUSTOM_HEARTS, x, y, heartX, TOP, 9, 9, 256, 256);
                } else if (i * 2 + 1 == healthLast) {
                    stack.blit(RenderPipelines.GUI_TEXTURED, CUSTOM_HEARTS, x, y, heartX + 9, TOP, 9, 9, 256, 256);
                }
            }

            if (absorptionRemaining > 0.0F) {
                if (absorptionRemaining == (float)absorption && (float)absorption % 2.0F == 1.0F) {
                    stack.blit(RenderPipelines.GUI_TEXTURED, CUSTOM_HEARTS, x, y, heartX + 9, TOP, 9, 9, 256, 256);
                    --absorptionRemaining;
                } else {
                    stack.blit(RenderPipelines.GUI_TEXTURED, CUSTOM_HEARTS, x, y, heartX, TOP, 9, 9, 256, 256);
                    absorptionRemaining -= 2.0F;
                }
            } else if (i * 2 + 1 < health) {
                stack.blit(RenderPipelines.GUI_TEXTURED, CUSTOM_HEARTS, x, y, heartX, TOP, 9, 9, 256, 256);
            } else if (i * 2 + 1 == health) {
                stack.blit(RenderPipelines.GUI_TEXTURED, CUSTOM_HEARTS, x, y, heartX + 9, TOP, 9, 9, 256, 256);
            }
        }

    }

    private static boolean prevJumpBindState = false;

    @SubscribeEvent
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        CustomItemsRenderer.incrementTick();
    }

    @SubscribeEvent
    public static void onClientTickPost(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();

        if (!minecraft.isPaused()) {
            SoulChangePopup.tick();
        }

        if (minecraft.player != null){
            Player player = minecraft.player;
            Wight wight = Wight.findWight(player);
            if (wight != null) {
                if (MobUtil.isPlayerLookingTowards(player, minecraft.options.fov().get().floatValue(), wight) && MobUtil.hasVisualLineOfSight(player, wight)){
                    wight.lookTime += 1;

                    if (wight.lookTime >= MathHelper.secondsToTicks(3)){
                        if (wight.lookTime % 20 == 0 && wight.getRandom().nextInt(8) == 0) {
                            wight.lookTime = 0;
                            ModNetwork.sendToServer(new CTargetPlayerPacket(wight));
                        }
                    }
                } else {
                    if (wight.lookTime > 0){
                        wight.lookTime -= 1;
                    }
                }
            }
            if (minecraft.options.keyJump.isDown() && !prevJumpBindState && !player.isInWater() && SEHelper.getTicksInAir(player) > 2 && !player.isCreative() && !player.isSpectator() && !player.isPassenger()) {
                ModNetwork.sendToServer(new CMultiJumpPacket());
                SEHelper.doubleJump(player);
            }
            prevJumpBindState = minecraft.options.keyJump.isDown();
        }
    }

    /**
     * From here, code is stolen from @Tfarcenim LockOnHandler codes: <a href="https://github.com/Tfarcenim/LockOn/blob/1.20.1/src/main/java/tfar/lockon/LockOnHandler.java">...</a>
     * */
    public static boolean lockedOn;
    public static Entity target;
    public static List<LivingEntity> targetList = new ArrayList<>();

    @SubscribeEvent
    public static void TargetMonocleEvents(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean leave = false;
        if (minecraft.player != null){
            if (CuriosFinder.hasCurio(minecraft.player, ModItems.TARGETING_MONOCLE.get())) {
                ItemStack itemStack = CuriosFinder.findCurio(minecraft.player, ModItems.TARGETING_MONOCLE.get());
                if (TargetingMonocleItem.isActive(itemStack)) {
                    if (!lockedOn) {
                        attemptEnterLockOn(Minecraft.getInstance().player);
                    }
                    if (!minecraft.player.isCrouching()) {
                        if (ModKeybindings.useCurios() != null) {
                            while (ModKeybindings.useCurios().consumeClick()) {
                                tabToNextEnemy(Minecraft.getInstance().player);
                            }
                        }
                    }
                } else {
                    leave = lockedOn;
                }
            } else {
                leave = lockedOn;
            }
        } else {
            leave = lockedOn;
        }
        if (leave) {
            leaveLockOn();
        }
        tickLockedOn();
    }

    public static boolean handleKeyPress(Player player) {
        Minecraft minecraft = Minecraft.getInstance();
        if (player != null && !minecraft.isPaused()) {
            if (target != null) {
                Vec3 targetPos = target.position().add(0, target.getBbHeight() / 2.0D, 0);
                Vec3 targetVec = targetPos.subtract(player.position().add(0, player.getEyeHeight(), 0)).normalize();
                double targetAngleX = Mth.wrapDegrees(Math.atan2(-targetVec.x, targetVec.z) * 180 / Math.PI);
                double targetAngleY = Math.atan2(targetVec.y , targetVec.horizontalDistance()) * 180 / Math.PI;
                double xRot = Mth.wrapDegrees(player.getXRot());
                double yRot = Mth.wrapDegrees(player.getYRot());
                double toTurnX = Mth.wrapDegrees(yRot - targetAngleX);
                double toTurnY = Mth.wrapDegrees(xRot + targetAngleY);

                player.turn(-toTurnX,-toTurnY);
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void logOff(ClientPlayerNetworkEvent.LoggingOut event) {
        leaveLockOn();
        SoulChangePopup.clear();
        stopBossMusic();
    }

    @SubscribeEvent
    public static void networkClone(ClientPlayerNetworkEvent.Clone event) {
        SoulChangePopup.clear();
        stopBossMusic();
    }

    @SubscribeEvent
    public static void onDying(LivingDeathEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            if (event.getEntity() == minecraft.player) {
                leaveLockOn();
            }
        }
    }

    private static void attemptEnterLockOn(Player player) {
        tabToNextEnemy(player);
        if (target != null) {
            lockedOn = true;
        }
    }

    private static void tickLockedOn() {
        targetList.removeIf(livingEntity -> !livingEntity.isAlive());
        if (target != null) {
            if (!target.isAlive()) {
                target = null;
                lockedOn = false;
            }
        }
    }

    private static final Predicate<LivingEntity> ENTITY_PREDICATE = entity -> entity.isAlive() && entity.attackable() && !isFriendly(entity);

    private static boolean isFriendly(LivingEntity entity) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            return MobUtil.areAllies(player, entity);
        }

        return false;
    }

    private static int cycle = -1;

    private static boolean canLockOnFrom(Player player, LivingEntity target, int maxRange) {
        double visibility = target.isDiscrete() ? 0.8D : 1.0D;
        if (target.isInvisible()) {
            visibility *= 0.7D * Math.max(0.1F, target.getArmorCoverPercentage());
        }
        double range = Math.max(maxRange * visibility, 2.0D);
        return player.distanceToSqr(target) <= range * range && player.hasLineOfSight(target);
    }

    public static Entity findNearby(Player player) {
        int range = 16;
        List<LivingEntity> entities = player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range),
                entity -> entity != player && player.canAttack(entity) && ENTITY_PREDICATE.test(entity)
                        && canLockOnFrom(player, entity, range));
        if (lockedOn) {
            cycle++;
            for (LivingEntity entity : entities) {
                if (!targetList.contains(entity)) {
                    targetList.add(entity);
                    return entity;
                }
            }

            if (cycle >= targetList.size()) {
                cycle = 0;
            }
            return targetList.get(cycle);
        } else {
            if (!entities.isEmpty()) {
                LivingEntity first = entities.get(0);
                targetList.add(first);
                return entities.get(0);
            } else {
                return null;
            }
        }
    }

    private static void tabToNextEnemy(Player player) {
        if (target != findNearby(player)) {
            player.playSound(ModSounds.TOCK.get(), 1.0F, 1.0F);
        }
        target = findNearby(player);
    }

    private static void leaveLockOn() {
        target = null;
        lockedOn = false;
        targetList.clear();
    }
    /**
     * To Here
     * */

    @SubscribeEvent
    public static void FogEvents(ViewportEvent.RenderFog event){
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            Player player = minecraft.player;
            Wight wight = Wight.findWight(player, EntitySelector.ENTITY_STILL_ALIVE::test);
            if (wight != null) {
                final float f = minecraft.options.getEffectiveRenderDistance() * 16.0F;
                event.setNearPlaneDistance(f * 0.05F);
                event.setFarPlaneDistance(Math.min(f, 192.0F) * 0.5F);
            }
        }
    }

    /**
     * From here, code is modified and based of @gigaherz ClientEvents codes: <a href="https://github.com/gigaherz/ToolBelt/blob/master/src/main/java/dev/gigaherz/toolbelt/client/ClientEvents.java">...</a>
     * */
    public static void wipeOpen() {
        if (ModKeybindings.wandCircle() != null) {
            while (ModKeybindings.wandCircle().consumeClick()) {
            }
        }
        if (ModKeybindings.brewCircle() != null) {
            while (ModKeybindings.brewCircle().consumeClick()) {
            }
        }
    }

    private static boolean toolMenuKeyWasDown = false;

    @SubscribeEvent
    public static void handleKeys(ClientTickEvent.Pre event) {

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.gui.screen() == null && ModKeybindings.wandCircle() != null && ModKeybindings.brewCircle() != null) {
            boolean toolMenuKeyIsDown = ModKeybindings.wandCircle().isDown() || ModKeybindings.brewCircle().isDown();
            boolean wandCircle = ModKeybindings.wandCircle().isDown();
            boolean brewCircle = ModKeybindings.brewCircle().isDown();
            if (toolMenuKeyIsDown && !toolMenuKeyWasDown) {
                if (wandCircle) {
                    while (ModKeybindings.wandCircle().consumeClick()) {
                        if (minecraft.gui.screen() == null && minecraft.player != null) {
                            if (TesseractRadialMenuScreen.canOpen(minecraft.player)) {
                                minecraft.gui.setScreen(new TesseractRadialMenuScreen());
                            } else {
                                ItemStack inHand = WandUtil.findWand(minecraft.player);
                                if (!inHand.isEmpty() && ((TotemFinder.canOpenWandCircle(minecraft.player)))) {
                                    minecraft.gui.setScreen(new FocusRadialMenuScreen());
                                }
                            }
                        }
                    }
                } else if (brewCircle){
                    while (ModKeybindings.brewCircle().consumeClick()) {
                        if (minecraft.gui.screen() == null && minecraft.player != null) {
                            if (CuriosFinder.hasBrewInBag(minecraft.player)) {
                                minecraft.gui.setScreen(new BrewRadialMenuScreen());
                            }
                        }
                    }
                }
            }
            toolMenuKeyWasDown = toolMenuKeyIsDown;
        } else {
            toolMenuKeyWasDown = true;
        }
    }


    public static boolean isKeyDown0(KeyMapping keybind) {
        if (keybind.isUnbound()) {
            return false;
        }

        int value = keybind.getKey().getValue();
        return switch (keybind.getKey().getType()) {
            case KEYBOARD -> InputConstants.isKeyDown(value);
            case MOUSE -> value > 0 && value <= Integer.SIZE
                    && (SDLMouse.SDL_GetMouseState(null, null) & 1 << (value - 1)) != 0;
        };
    }

    public static boolean isKeyDown(KeyMapping keybind) {
        if (keybind.isUnbound()) {
            return false;
        }

        return isKeyDown0(keybind) && keybind.getKeyConflictContext().isActive() && keybind.getKeyModifier().isActive(keybind.getKeyConflictContext());
    }

    @SubscribeEvent
    public static void updateInputEvent(MovementInputUpdateEvent event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) {
            return;
        }
        ClientInput input = event.getInput();
        Minecraft minecraft = Minecraft.getInstance();
        if (MainConfig.WheelGuiMovement.get() && isRadialScreen(minecraft.gui.screen())) {
            Options keys = minecraft.options;
            boolean forward = isKeyDown0(keys.keyUp);
            boolean backward = isKeyDown0(keys.keyDown);
            boolean left = isKeyDown0(keys.keyLeft);
            boolean right = isKeyDown0(keys.keyRight);
            input.keyPresses = new Input(forward, backward, left, right, isKeyDown0(keys.keyJump),
                    isKeyDown0(keys.keyShift), input.keyPresses.sprint());
            Vec2 movement = new Vec2((left ? 1.0F : 0.0F) - (right ? 1.0F : 0.0F),
                    (forward ? 1.0F : 0.0F) - (backward ? 1.0F : 0.0F)).normalized();
            ((ClientInputAccessor) input).goety$setMoveVector(movement);
        }
        if (SpellConfig.FullStopCast.get() && player.isUsingItem() && !player.isPassenger() && MobUtil.isSpellCasting(player)) {
            Input keys = input.keyPresses;
            input.keyPresses = new Input(keys.forward(), keys.backward(), keys.left(), keys.right(), false, keys.shift(), keys.sprint());
            ((ClientInputAccessor) input).goety$setMoveVector(Vec2.ZERO);
        }
    }

    private static boolean isRadialScreen(Screen screen) {
        return screen instanceof FocusRadialMenuScreen || screen instanceof BrewRadialMenuScreen
                || screen instanceof TesseractRadialMenuScreen;
    }

    /**
     * To Here
     * */

    @SubscribeEvent
    public static void KeyInputs(InputEvent.Key event) {
        Minecraft MINECRAFT = Minecraft.getInstance();

        if (MainConfig.WheelGuiMovement.get() && isRadialScreen(MINECRAFT.gui.screen())) {
            InputConstants.Key key = InputConstants.getKey(event.getKeyEvent());
            if (event.getAction() == InputConstants.RELEASE) {
                KeyMapping.set(key, false);
            } else {
                boolean debugHeld = isKeyDown0(MINECRAFT.options.keyDebugModifier);
                if (event.getKeyEvent().isEscape()) {
                    MINECRAFT.pauseGame(debugHeld);
                }
                if (!debugHeld) {
                    KeyMapping.set(key, true);
                    KeyMapping.click(key);
                }
            }
        }

        if (ModKeybindings.keyBindings[0].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CWandKeyPacket());
        }
        if (ModKeybindings.keyBindings[2].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CBagKeyPacket());
        }
        if (ModKeybindings.keyBindings[3].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CWitchRobePacket());
        }
        if (ModKeybindings.keyBindings[4].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CStopAttackPacket());
        }
        if (ModKeybindings.keyBindings[5].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CMagnetPacket());
        }
        if (ModKeybindings.keyBindings[6].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CSetLichNightVisionMode());
            if (MINECRAFT.player != null && MainConfig.LichNightVision.get()){
                if (LichdomHelper.isLich(MINECRAFT.player)){
                    MINECRAFT.player.playSound(SoundEvents.END_PORTAL_FRAME_FILL);
                }
            }
        }
        if (ModKeybindings.keyBindings[7].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CExtractPotionKeyPacket());
        }
        if (ModKeybindings.keyBindings[8].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CBrewBagKeyPacket());
        }
        if (ModKeybindings.keyBindings[10].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CRavagerRoarPacket());
        }
        if (ModKeybindings.keyBindings[11].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CAutoRideablePacket());
        }
        if (ModKeybindings.keyBindings[12].isDown() && MINECRAFT.isWindowActive()){
            if (MINECRAFT.player != null){
                if (LichdomHelper.isLich(MINECRAFT.player)){
                    LichdomHelper.setLichMode(MINECRAFT.player, !LichdomHelper.isInLichMode(MINECRAFT.player));
                    if (!LichdomHelper.isInLichMode(MINECRAFT.player)) {
                        MINECRAFT.player.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED);
                    } else {
                        if (MINECRAFT.level != null) {
                            for (int i = 0; i < 5; ++i) {
                                double d0 = MINECRAFT.level.getRandom().nextGaussian() * 0.02D;
                                double d1 = MINECRAFT.level.getRandom().nextGaussian() * 0.02D;
                                double d2 = MINECRAFT.level.getRandom().nextGaussian() * 0.02D;
                                MINECRAFT.level.addParticle(ParticleTypes.SCULK_SOUL, MINECRAFT.player.getRandomX(1.0D), MINECRAFT.player.getRandomY() + 1.0D, MINECRAFT.player.getRandomZ(1.0D), d0, d1, d2);
                            }
                        }
                        MINECRAFT.player.playSound(ModSounds.SOUL_EXPLODE.get(), 1.0F, 0.75F);
                    }
                    ModNetwork.sendToServer(new CSetLichMode());
                }
            }
        }
        if (ModKeybindings.keyBindings[13].isDown() && MINECRAFT.isWindowActive()){
            if (MINECRAFT.player != null) {
                if (LichdomHelper.isLich(MINECRAFT.player)) {
                    if (LichdomHelper.isInLichMode(MINECRAFT.player)){
                        MINECRAFT.player.level().playLocalSound(MINECRAFT.player.getX(), MINECRAFT.player.getY(), MINECRAFT.player.getZ(), ModSounds.LICH_LAUGH.get(), MINECRAFT.player.getSoundSource(), 2.0F, MINECRAFT.player.getVoicePitch(), false);
                    }
                }
            }
        }
        if (ModKeybindings.keyBindings[14].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CActivateCurioKeyPacket());
        }
        if (ModKeybindings.keyBindings[15].isDown() && MINECRAFT.isWindowActive()){
            ModNetwork.sendToServer(new CDismissServantsPacket());
        }
    }

    //Domestication Innovation work-a-round
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void InteractionKeyEvent(InputEvent.InteractionKeyMappingTriggered event) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            if (event.isAttack()
                    && Minecraft.getInstance().hitResult instanceof EntityHitResult result
                    && result.getEntity() instanceof IOwned owned
                    && owned.getTrueOwner() == player) {
                MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
                ClientPacketListener listener = Minecraft.getInstance().getConnection();
                if (gameMode != null && listener != null) {
                    ItemStack stack = player.getMainHandItem();
                    if (stack.getItem().onLeftClickEntity(stack, player, result.getEntity())) {
                        listener.send(new ServerboundAttackPacket(result.getEntity().getId()));
                        if (gameMode.getPlayerMode() != GameType.SPECTATOR) {
                            player.attack(result.getEntity());
                        }
                        event.setCanceled(true);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRecipesUpdated(RecipesReceivedEvent event) {
        CrusherServant.invalidateRecipeCache();
        CauldronSusStewRecipe.invalidateFlowerCache();
    }

    //Stole and edited the code from @TeamLapen:https://github.com/TeamLapen/Vampirism/blob/version/1.20/1.20.1/latest/src/main/java/de/teamlapen/vampirism/client/gui/ScreenEventHandler.java
    //Changed it cause the .get(1) caused a IndexOutOfBoundsException lol.
    @SubscribeEvent
    public static void InitScreenEvent(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InBedChatScreen) {
            Player player = event.getScreen().getMinecraft().player;
            if (player != null && player.isSleeping()) {
                boolean sarcophagus = player.getSleepingPos()
                        .map(pos -> player.level().getBlockState(pos).getBlock())
                        .filter(block -> block instanceof SarcophagusBlock)
                        .isPresent();
                if (sarcophagus) {
                    for (GuiEventListener eventListener : event.getScreen().children()) {
                        if (eventListener instanceof AbstractWidget widget) {
                            if (widget.getMessage().getContents() instanceof TranslatableContents contents && contents.getKey().equals("multiplayer.stopSleeping")) {
                                widget.setMessage(Component.translatable("info.goety.sarcophagus.stop_sleeping"));
                                break;
                            }
                        }
                    }
                }
            }
        }
    }
}

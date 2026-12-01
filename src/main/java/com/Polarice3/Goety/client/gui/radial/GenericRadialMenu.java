package com.Polarice3.Goety.client.gui.radial;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;
import org.lwjgl.sdl.SDLMouse;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.util.TriConsumer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class GenericRadialMenu {
    public static final float OPEN_ANIMATION_LENGTH = 2.5f;
    public float baseRadius = 30.0F;

    public final IRadialMenuHost host;
    private final List<RadialMenuItem> items = Lists.newArrayList();
    private final List<RadialMenuItem> visibleItems = Lists.newArrayList();
    private ItemStack centralItem = ItemStack.EMPTY;
    private final Minecraft minecraft;
    public int backgroundColor = 0x3F000000;
    public int backgroundColorHover = 0x3FFFFFFF;
    public Identifier customBackground;

    public enum State {
        INITIALIZING,
        OPENING,
        NORMAL,
        CLOSING,
        CLOSED
    }

    private State state = State.INITIALIZING;
    public double startAnimation;
    public float animProgress;
    public float radiusIn;
    public float radiusOut;
    public float itemRadius;

    public GenericRadialMenu(Minecraft minecraft, Identifier customBackground, IRadialMenuHost host) {
        this.minecraft = minecraft;
        this.customBackground = customBackground;
        this.host = host;
    }

    public void setCentralItem(ItemStack item) {
        this.centralItem = item;
    }

    public ItemStack getCentralItem() {
        return this.centralItem;
    }

    public int getHovered() {
        for (int i = 0; i < visibleItems.size(); i++) {
            if (visibleItems.get(i).isHovered()) {
                return i;
            }
        }
        return -1;
    }

    @Nullable
    public RadialMenuItem getHoveredItem() {
        for (RadialMenuItem item : visibleItems) {
            if (item.isHovered()) {
                return item;
            }
        }
        return null;
    }

    public void setHovered(int which) {
        for (int i = 0; i < visibleItems.size(); i++) {
            visibleItems.get(i).setHovered(i == which);
        }
    }

    public int getVisibleItemCount() {
        return visibleItems.size();
    }

    public void clickItem() {
        if (Objects.requireNonNull(state) == State.NORMAL) {
            RadialMenuItem item = getHoveredItem();
            if (item != null) {
                item.onClick();
                return;
            }
        }
        onClickOutside();
    }

    public void onClickOutside() {
    }

    public boolean isClosed() {
        return state == State.CLOSED;
    }

    public boolean isReady() {
        return state == State.NORMAL;
    }

    public void visibilityChanged(RadialMenuItem item) {
        visibleItems.clear();
        for (RadialMenuItem radialMenuItem : items) {
            if (radialMenuItem.isVisible()) {
                visibleItems.add(radialMenuItem);
            }
        }
    }

    public void add(RadialMenuItem item) {
        items.add(item);
        if (item.isVisible()) {
            visibleItems.add(item);
        }
    }

    public void addAll(Collection<? extends RadialMenuItem> cachedMenuItems) {
        items.addAll(cachedMenuItems);
        for (RadialMenuItem cachedMenuItem : cachedMenuItems) {
            if (cachedMenuItem.isVisible()) {
                visibleItems.add(cachedMenuItem);
            }
        }
    }

    public void clear() {
        items.clear();
        visibleItems.clear();
    }

    public void close() {
        state = State.CLOSING;
        startAnimation = minecraft.level.getGameTime() + (double) minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        animProgress = 1.0f;
        setHovered(-1);
    }

    public void tick() {
        if (state == State.INITIALIZING) {
            startAnimation = minecraft.level.getGameTime() + (double) minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            state = State.OPENING;
            animProgress = 0;
        }
    }

    public void draw(GuiGraphicsExtractor guiGraphics, float partialTicks, int mouseX, int mouseY) {
        updateAnimationState(partialTicks);

        if (isClosed()) {
            return;
        }

        if (isReady()) {
            processMouse(mouseX, mouseY);
        }

        Screen owner = host.getScreen();
        Font fontRenderer = host.getFontRenderer();

        boolean animated = state == State.OPENING || state == State.CLOSING;
        this.radiusIn = animated ? Math.max(0.1f, this.baseRadius * this.animProgress) : this.baseRadius;
        this.radiusOut = this.radiusIn * 2;
        this.itemRadius = (this.radiusIn + this.radiusOut) * 0.5f;
        float animTop = animated ? (1 - this.animProgress) * owner.height / 2.0F : 0;
        float animSide = animated ? (1 - this.animProgress) * owner.width / 2.0F : 0;
        float anim = animated ? this.animProgress : 1;

        int x = owner.width / 2;
        int y = owner.height / 2;
        float z = 0;

        if (this.customBackground != null) {
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(animSide, animTop - 1);
            guiGraphics.pose().scale(anim, anim);
/*            if (minecraft.player != null) {
                guiGraphics.mulPose(Axis.ZP.rotationDegrees(partialTicks + (float) (minecraft.player.tickCount % 720) / 2.0F));
            }*/
            drawBg(guiGraphics, owner);

            guiGraphics.pose().popMatrix();
        }

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(0, animTop);

        drawSlices(guiGraphics, x, y, this.radiusIn, this.radiusOut);

        guiGraphics.pose().popMatrix();

        if (isReady()) {
            guiGraphics.pose().pushMatrix();
            drawItems(guiGraphics, x, y, z, owner.width, owner.height, fontRenderer);
            guiGraphics.pose().popMatrix();

            if (!this.getCentralItem().isEmpty()) {
                int textX = (owner.width - 16) / 2;
                int textY = (owner.height - 16) / 2;
                guiGraphics.fakeItem(this.getCentralItem(), textX, textY);
                guiGraphics.itemDecorations(fontRenderer, this.getCentralItem(), textX, textY);
            }

            guiGraphics.pose().pushMatrix();
            drawTooltips(guiGraphics, mouseX, mouseY);
            guiGraphics.pose().popMatrix();
        }
    }

    private void updateAnimationState(float partialTicks) {
        float openAnimation = 0;
        switch (state) {
            case OPENING -> {
                openAnimation = (float) ((minecraft.level.getGameTime() + partialTicks - startAnimation) / OPEN_ANIMATION_LENGTH);
                if (openAnimation >= 1.0 || getVisibleItemCount() == 0) {
                    openAnimation = 1;
                    state = State.NORMAL;
                }
            }
            case CLOSING -> {
                openAnimation = 1 - (float) ((minecraft.level.getGameTime() + partialTicks - startAnimation) / OPEN_ANIMATION_LENGTH);
                if (openAnimation <= 0 || getVisibleItemCount() == 0) {
                    openAnimation = 0;
                    state = State.CLOSED;
                }
            }
        }
        this.animProgress = openAnimation;
    }

    private void drawTooltips(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY) {
        Screen owner = host.getScreen();
        Font fontRenderer = host.getFontRenderer();
        for (RadialMenuItem item : visibleItems) {
            if (item.isHovered()) {
                DrawingContext context = new DrawingContext(matrixStack, owner.width, owner.height, mouseX, mouseY, 0, fontRenderer, host);
                item.drawTooltips(context);
            }
        }
    }

    private void drawItems(GuiGraphicsExtractor matrixStack, int x, int y, float z, int width, int height, Font font) {
        iterateVisible((item, s, e) -> {
            float middle = (s + e) * 0.5f;
            float posX = x + itemRadius * (float) Math.cos(middle);
            float posY = y + itemRadius * (float) Math.sin(middle);

            DrawingContext context = new DrawingContext(matrixStack, width, height, posX, posY, z, font, host);
            item.draw(context);
        });
    }

    private void iterateVisible(TriConsumer<RadialMenuItem, Float, Float> consumer) {
        int numItems = visibleItems.size();
        for (int i = 0; i < numItems; i++) {
            float s = (float) getAngleFor(i - 0.5, numItems);
            float e = (float) getAngleFor(i + 0.5, numItems);

            RadialMenuItem item = visibleItems.get(i);
            consumer.accept(item, s, e);
        }
    }

    private void drawBg(GuiGraphicsExtractor graphics, Screen owner) {
        if (!this.visibleItems.isEmpty() && this.customBackground != null) {
            int x = (owner.width - 256) / 2;
            int y = (owner.height - 256) / 2;
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.customBackground, x, y,
                    0.0F, 0.0F, 256, 256, 256, 256, 0x80FFFFFF);
        }
    }

    private void drawSlices(GuiGraphicsExtractor graphics, float x, float y, float inner, float outer) {
        if (this.visibleItems.isEmpty()) {
            return;
        }

        List<Slice> slices = new ArrayList<>(this.visibleItems.size());
        iterateVisible((item, start, end) -> slices.add(
                new Slice(start, end, item.isHovered() ? this.backgroundColorHover : this.backgroundColor)));
        Matrix3x2f transform = new Matrix3x2f(graphics.pose());
        int left = Mth.floor(x - outer);
        int top = Mth.floor(y - outer);
        ScreenRectangle bounds = new ScreenRectangle(left, top, Mth.ceil(x + outer) - left,
                Mth.ceil(y + outer) - top).transformMaxBounds(transform);
        graphics.submitGuiElementRenderState(new Ring(transform, bounds, x, y, inner, outer, slices));
    }

    private record Slice(float start, float end, int color) {
    }

    private record Ring(Matrix3x2f transform, ScreenRectangle bounds, float x, float y,
                        float inner, float outer, List<Slice> slices) implements GuiElementRenderState {
        @Override
        public void buildVertices(VertexConsumer vertices) {
            Vector2f point = new Vector2f();
            for (Slice slice : this.slices) {
                float arc = slice.end() - slice.start();
                int sections = Math.max(1, Mth.ceil(arc / (2.5F * Mth.DEG_TO_RAD)));
                for (int index = 0; index < sections; index++) {
                    float first = slice.start() + arc * index / sections;
                    float second = slice.start() + arc * (index + 1) / sections;
                    this.vertex(vertices, point, first, this.outer, slice.color());
                    this.vertex(vertices, point, first, this.inner, slice.color());
                    this.vertex(vertices, point, second, this.inner, slice.color());
                    this.vertex(vertices, point, second, this.outer, slice.color());
                }
            }
        }

        private void vertex(VertexConsumer vertices, Vector2f point, float angle, float radius, int color) {
            this.transform.transformPosition(this.x + radius * Mth.cos(angle),
                    this.y + radius * Mth.sin(angle), point);
            vertices.addVertex(point.x, point.y, 0).setColor(color);
        }

        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }

        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }
    }

    public void cyclePrevious() {
        int numItems = getVisibleItemCount();
        int which = getHovered();
        which--;
        if (which < 0) {
            which = numItems - 1;
        }
        setHovered(which);

        moveMouseToItem(which, numItems);
    }

    public void cycleNext() {
        int numItems = getVisibleItemCount();
        int which = getHovered();
        if (which < 0) {
            which = 0;
        } else {
            which++;
            if (which >= numItems)
                which = 0;
        }
        moveMouseToItem(which, numItems);
        setHovered(which);
    }

    private void moveMouseToItem(int which, int numItems) {
        Screen owner = host.getScreen();
        int x = owner.width / 2;
        int y = owner.height / 2;
        float angle = (float) getAngleFor(which, numItems);
        setMousePosition(
                x + itemRadius * Math.cos(angle),
                y + itemRadius * Math.sin(angle)
        );
    }

    private void setMousePosition(double x, double y) {
        Screen owner = host.getScreen();
        Window mainWindow = minecraft.getWindow();
        SDLMouse.SDL_WarpMouseInWindow(mainWindow.handle(), (float) (x * mainWindow.getScreenWidth() / owner.width),
                (float) (y * mainWindow.getScreenHeight() / owner.height));
    }

    private static final double TWO_PI = 2.0 * Math.PI;

    private void processMouse(int mouseX, int mouseY) {
        if (!isReady()) {
            return;
        }

        int numItems = getVisibleItemCount();

        Screen owner = host.getScreen();
        int x = owner.width / 2;
        int y = owner.height / 2;
        double a = Math.atan2(mouseY - y, mouseX - x);
        double d = Math.sqrt(Math.pow(mouseX - x, 2) + Math.pow(mouseY - y, 2));
        if (numItems > 0) {
            double s0 = getAngleFor(0 - 0.5, numItems);
            double s1 = getAngleFor(numItems - 0.5, numItems);
            while (a < s0) {
                a += TWO_PI;
            }
            while (a >= s1) {
                a -= TWO_PI;
            }
        }

        int hovered = -1;
        for (int i = 0; i < numItems; i++) {
            float s = (float) getAngleFor(i - 0.5, numItems);
            float e = (float) getAngleFor(i + 0.5, numItems);

            if (a >= s && a < e && d >= radiusIn && (d < radiusOut)) {
                hovered = i;
                break;
            }
        }
        setHovered(hovered);

/*        Window mainWindow = minecraft.getWindow();

        int windowWidth = mainWindow.getScreenWidth();
        int windowHeight = mainWindow.getScreenHeight();

        double[] xPos = new double[1];
        double[] yPos = new double[1];
        GLFW.glfwGetCursorPos(mainWindow.getWindow(), xPos, yPos);

        double scaledX = xPos[0] - (windowWidth / 2.0f);
        double scaledY = yPos[0] - (windowHeight / 2.0f);

        double distance = Math.sqrt(scaledX * scaledX + scaledY * scaledY);
        double radius = radiusOut * (windowWidth / (float) owner.width) * 0.975;

        if (distance > radius) {
            double fixedX = scaledX * radius / distance;
            double fixedY = scaledY * radius / distance;

            GLFW.glfwSetCursorPos(mainWindow.getWindow(), (int) (windowWidth / 2 + fixedX), (int) (windowHeight / 2 + fixedY));
        }*/
    }

    private double getAngleFor(double i, int numItems) {
        if (numItems == 0) {
            return 0;
        }
        return ((i / numItems) + 0.25) * TWO_PI + Math.PI;
    }
}
/*
 * Copyright (c) 2015, David Quintana <gigaherz@gmail.com>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *     * Redistributions of source code must retain the above copyright
 *       notice, this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above copyright
 *       notice, this list of conditions and the following disclaimer in the
 *       documentation and/or other materials provided with the distribution.
 *     * Neither the name of the author nor the
 *       names of the contributors may be used to endorse or promote products
 *       derived from this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY
 * DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
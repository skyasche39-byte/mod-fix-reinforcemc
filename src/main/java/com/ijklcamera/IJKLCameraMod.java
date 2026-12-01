package com.ijklcamera;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

@Mod("ijklcamera")
public class IJKLCameraMod {
    public static final double YAW_SPEED = 3.5D;
    public static final double PITCH_SPEED = 2.8D;

    public static final KeyBinding LOOK_UP = new KeyBinding(
            "key.ijklcamera.look_up", InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_I,
            "key.categories.ijklcamera");
    public static final KeyBinding LOOK_LEFT = new KeyBinding(
            "key.ijklcamera.look_left", InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_J,
            "key.categories.ijklcamera");
    public static final KeyBinding LOOK_DOWN = new KeyBinding(
            "key.ijklcamera.look_down", InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_K,
            "key.categories.ijklcamera");
    public static final KeyBinding LOOK_RIGHT = new KeyBinding(
            "key.ijklcamera.look_right", InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_L,
            "key.categories.ijklcamera");

    private long lastFrameTime = System.nanoTime();

    public IJKLCameraMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onClientSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void onClientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientRegistry.registerKeyBinding(LOOK_UP);
            ClientRegistry.registerKeyBinding(LOOK_LEFT);
            ClientRegistry.registerKeyBinding(LOOK_DOWN);
            ClientRegistry.registerKeyBinding(LOOK_RIGHT);
        });
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            lastFrameTime = System.nanoTime();
            return;
        }

        long now = System.nanoTime();
        double deltaSeconds = Math.min((now - lastFrameTime) / 1_000_000_000.0D, 0.1D);
        lastFrameTime = now;

        double deltaYaw = 0.0D;
        double deltaPitch = 0.0D;

        if (LOOK_LEFT.isDown()) {
            deltaYaw -= YAW_SPEED * 150.0D * deltaSeconds;
        }
        if (LOOK_RIGHT.isDown()) {
            deltaYaw += YAW_SPEED * 150.0D * deltaSeconds;
        }
        if (LOOK_UP.isDown()) {
            deltaPitch -= PITCH_SPEED * 150.0D * deltaSeconds;
        }
        if (LOOK_DOWN.isDown()) {
            deltaPitch += PITCH_SPEED * 150.0D * deltaSeconds;
        }

        if (deltaYaw != 0.0D || deltaPitch != 0.0D) {
            mc.player.turn(deltaYaw, deltaPitch);
        }
    }
}

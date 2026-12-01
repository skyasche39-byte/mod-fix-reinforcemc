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

    // Configurable turn speeds (customized in web generator)
    public static final double YAW_SPEED = 3.5D;
    public static final double PITCH_SPEED = 2.8D;

    // 1.16.5 KeyBindings (rebindable in Options -> Controls)
    public static final KeyBinding LOOK_UP = new KeyBinding(
            "key.ijklcamera.look_up",
            InputMappings.Type.KEYSYM,
            GLFW.GLFW_KEY_I,
            "key.categories.ijklcamera"
    );

    public static final KeyBinding LOOK_LEFT = new KeyBinding(
            "key.ijklcamera.look_left",
            InputMappings.Type.KEYSYM,
            GLFW.GLFW_KEY_J,
            "key.categories.ijklcamera"
    );

    public static final KeyBinding LOOK_DOWN = new KeyBinding(
            "key.ijklcamera.look_down",
            InputMappings.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "key.categories.ijklcamera"
    );

    public static final KeyBinding LOOK_RIGHT = new KeyBinding(
            "key.ijklcamera.look_right",
            InputMappings.Type.KEYSYM,
            GLFW.GLFW_KEY_L,
            "key.categories.ijklcamera"
    );

    private long lastFrameTime = System.nanoTime();

    public IJKLCameraMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onClientSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void onClientSetup(final FMLClientSetupEvent event) {
        ClientRegistry.registerKeyBinding(LOOK_UP);
        ClientRegistry.registerKeyBinding(LOOK_LEFT);
        ClientRegistry.registerKeyBinding(LOOK_DOWN);
        ClientRegistry.registerKeyBinding(LOOK_RIGHT);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        Minecraft mc = Minecraft.getInstance();
        // Only rotate camera when in-game and no GUI/chat screen is open
        if (mc.player == null || mc.screen != null) {
            lastFrameTime = System.nanoTime();
            return;
        }

        long now = System.nanoTime();
        double deltaSeconds = Math.min((now - lastFrameTime) / 1_000_000_000.0, 0.1);
        lastFrameTime = now;

        double deltaYaw = 0.0;
        double deltaPitch = 0.0;

        long window = mc.getWindow().getWindow();
        if (InputMappings.isKeyDown(window, LOOK_LEFT.getKey().getValue()))  deltaYaw -= YAW_SPEED * 150.0 * deltaSeconds;
        if (InputMappings.isKeyDown(window, LOOK_RIGHT.getKey().getValue())) deltaYaw += YAW_SPEED * 150.0 * deltaSeconds;
        if (InputMappings.isKeyDown(window, LOOK_UP.getKey().getValue()))    deltaPitch -= PITCH_SPEED * 150.0 * deltaSeconds;
        if (InputMappings.isKeyDown(window, LOOK_DOWN.getKey().getValue()))  deltaPitch += PITCH_SPEED * 150.0 * deltaSeconds;

        if (deltaYaw != 0.0 || deltaPitch != 0.0) {
            // turn() in 1.16.5 official mappings rotates yaw & pitch identically to mouse input
            mc.player.turn(deltaYaw, deltaPitch);
        }
    }
}

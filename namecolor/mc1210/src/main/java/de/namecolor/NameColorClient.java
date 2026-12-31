package de.namecolor;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class NameColorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();

        // Standardtaste: O (in den Tastenbelegungen aenderbar)
        KeyMapping openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.namecolor.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "key.category.namecolor.main"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                client.setScreen(new ColorScreen());
            }
        });
    }
}

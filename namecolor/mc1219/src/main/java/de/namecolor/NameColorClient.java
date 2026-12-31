package de.namecolor;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import net.minecraft.resources.Identifier;

public class NameColorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("namecolor", "main"));

        // Standardtaste: O (in den Tastenbelegungen aenderbar)
        KeyMapping openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.namecolor.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                client.setScreen(new ColorScreen());
            }
        });
    }
}

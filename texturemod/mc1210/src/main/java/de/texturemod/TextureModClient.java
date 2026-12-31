package de.texturemod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class TextureModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Textures.packMeta = "{\"pack\": {\"pack_format\": 34, \"supported_formats\": [34, 64], \"description\": \"Meine Texturen\"}}";
        Textures.load();

        // Standardtaste: K (in den Tastenbelegungen aenderbar)
        KeyMapping openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.texturemod.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "key.category.texturemod.main"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                client.setScreen(new TextureScreen());
            }
        });
    }
}

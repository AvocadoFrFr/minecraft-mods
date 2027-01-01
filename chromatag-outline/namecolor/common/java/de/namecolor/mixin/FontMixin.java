package de.namecolor.mixin;

import de.namecolor.Config;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Adds the outline to name tags in the world
@Mixin(Font.class)
public class FontMixin {
    @Inject(method = "drawInBatch(Lnet/minecraft/network/chat/Component;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)V",
            at = @At("TAIL"), require = 0)
    private void chromatag$outline(Component text, float x, float y, int color, boolean shadow,
            Matrix4f pose, MultiBufferSource buffers, Font.DisplayMode mode, int background, int light,
            CallbackInfo ci) {
        if (Config.data.outlineEnabled && mode == Font.DisplayMode.NORMAL
                && Config.MARK.equals(text.getStyle().getInsertion())) {
            ((Font) (Object) this).drawInBatch8xOutline(text.getVisualOrderText(), x, y, color,
                    0xFF000000 | Config.data.outlineColor, pose, buffers, light);
        }
    }
}

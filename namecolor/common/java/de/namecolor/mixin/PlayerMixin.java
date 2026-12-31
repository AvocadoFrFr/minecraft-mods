package de.namecolor.mixin;

import de.namecolor.Config;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Namensschilder ueber den Koepfen
@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void namecolor$color(CallbackInfoReturnable<Component> cir) {
        // Nur auf der Client-Seite, damit im Einzelspieler der Server unveraendert bleibt
        if (((Player) (Object) this).level().isClientSide()) {
            cir.setReturnValue(Config.recolor(cir.getReturnValue()));
        }
    }
}

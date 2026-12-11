package net.tay.pokecontrols.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.tay.pokecontrols.KeyLabels;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Every Cobblemon "Press X" text gets its key through boundKey(mapping).getDisplayName().
 * Remember which mapping the key came from, so the getDisplayName() right after can show the
 * controller button instead.
 */
@Mixin(targets = "com.cobblemon.mod.common.client.keybind.CurrentKeyAccessorKt", remap = false)
public abstract class CobblemonKeyNameMixin {
    @Inject(method = "boundKey", at = @At("RETURN"), remap = false)
    private static void pokemonControls$remember(KeyMapping mapping, CallbackInfoReturnable<InputConstants.Key> cir) {
        KeyLabels.remember(mapping, cir.getReturnValue());
    }
}

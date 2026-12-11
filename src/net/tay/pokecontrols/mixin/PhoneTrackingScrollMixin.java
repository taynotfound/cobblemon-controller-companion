package net.tay.pokecontrols.mixin;

import net.tay.pokecontrols.ScrollSteps;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Stick scrolling in the Arc Phone drop-down list: see {@link ScrollSteps}. */
@Pseudo
@Mixin(targets = "com.jorgaomc.legendarymonuments.screens.LegendaryTrackingScreen", remap = false)
public abstract class PhoneTrackingScrollMixin {
    @Shadow(remap = false)
    private boolean dropdownOpen;

    @ModifyVariable(method = "mouseScrolled(DDDD)Z", at = @At("HEAD"), ordinal = 3, argsOnly = true, remap = false)
    private double pokemonControls$wholeRows(double scrollY) {
        return this.dropdownOpen ? ScrollSteps.whole(scrollY) : scrollY;
    }
}

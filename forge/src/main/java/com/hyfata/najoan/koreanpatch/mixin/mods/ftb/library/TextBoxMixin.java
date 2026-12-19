package com.hyfata.najoan.koreanpatch.mixin.mods.ftb.library;

import com.hyfata.najoan.koreanpatch.wrapper.ftb.library.WrapperFTBTextBox;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.TextBox;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftblibrary.ui.input.Key;
import dev.ftb.mods.ftblibrary.ui.input.KeyModifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {TextBox.class})
public abstract class TextBoxMixin extends Widget {
    @Unique
    private final WrapperFTBTextBox koreanPatch$wrapper = new WrapperFTBTextBox((TextBox) (Object) this);

    public TextBoxMixin(Panel panel) {
        super(panel);
    }

    @Inject(at = {@At(value = "HEAD")}, method = {"charTyped"}, cancellable = true, remap = false)
    public void charTyped(char c, KeyModifiers modifiers, CallbackInfoReturnable<Boolean> cir) {
        koreanPatch$wrapper.charTyped(c, modifiers.modifiers, cir, true);
    }

    @Inject(at = {@At(value = "HEAD")}, method = {"keyPressed"}, cancellable = true, remap = false)
    private void keyPressed(Key key, CallbackInfoReturnable<Boolean> cir) {
        koreanPatch$wrapper.keyPressed(key, cir);
    }
}

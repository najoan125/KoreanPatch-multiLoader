package com.hyfata.najoan.koreanpatch.mixin.mods.ftb.library;

import com.hyfata.najoan.koreanpatch.mixin.accessor.MultilineTextFieldAccessor;
import com.hyfata.najoan.koreanpatch.wrapper.WrapperMultilineTextField;
import dev.ftb.mods.ftblibrary.ui.IFocusableWidget;
import dev.ftb.mods.ftblibrary.ui.MultilineTextBox;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftblibrary.ui.input.Key;
import dev.ftb.mods.ftblibrary.ui.input.KeyModifiers;
import net.minecraft.client.gui.components.MultilineTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultilineTextBox.class)
public abstract class MultilineTextBoxMixin extends Widget implements IFocusableWidget {
    @Shadow(remap = false)
    private MultilineTextField textField;

    @Shadow(remap = false)
    protected abstract void recalculateHeight();

    @Shadow(remap = false)
    public abstract boolean isFocused();

    @Unique
    private WrapperMultilineTextField koreanPatch$wrapper;

    public MultilineTextBoxMixin(Panel p) {
        super(p);
    }

    @Inject(at = {@At(value = "TAIL")}, method = {"createTextField"}, remap = false)
    public void init(String text, int width, CallbackInfo ci) {
        koreanPatch$wrapper = new WrapperMultilineTextField((MultilineTextFieldAccessor) this.textField);
    }

    @Inject(at = {@At(value = "HEAD")}, method = {"charTyped"}, cancellable = true, remap = false)
    public void charTyped(char c, KeyModifiers modifiers, CallbackInfoReturnable<Boolean> cir) {
        koreanPatch$wrapper.charTyped(c, modifiers.modifiers, cir, true, isFocused());
        if (cir.getReturnValue() != null) {
            recalculateHeight();
        }
    }

    @Inject(at = {@At(value = "HEAD")}, method = {"keyPressed"}, cancellable = true, remap = false)
    private void keyPressed(Key key, CallbackInfoReturnable<Boolean> cir) {
        koreanPatch$wrapper.keyPressed(key.keyCode, cir);
        if (cir.getReturnValue() != null) {
            recalculateHeight();
        }
    }
}

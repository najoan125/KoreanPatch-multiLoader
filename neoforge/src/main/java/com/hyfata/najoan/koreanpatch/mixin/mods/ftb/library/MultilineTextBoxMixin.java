package com.hyfata.najoan.koreanpatch.mixin.mods.ftb.library;

import com.hyfata.najoan.koreanpatch.mixin.accessor.MultilineTextFieldAccessor;
import com.hyfata.najoan.koreanpatch.wrapper.WrapperMultilineTextField;
import dev.ftb.mods.ftblibrary.client.gui.input.Key;
import dev.ftb.mods.ftblibrary.client.gui.widget.IFocusableWidget;
import dev.ftb.mods.ftblibrary.client.gui.widget.MultilineTextBox;
import dev.ftb.mods.ftblibrary.client.gui.widget.Panel;
import dev.ftb.mods.ftblibrary.client.gui.widget.Widget;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.input.CharacterEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultilineTextBox.class)
public abstract class MultilineTextBoxMixin extends Widget implements IFocusableWidget {
    @Shadow
    private MultilineTextField textField;

    @Shadow
    protected abstract void recalculateHeight();

    @Shadow
    public abstract boolean isFocused();

    @Unique
    private WrapperMultilineTextField koreanPatch$wrapper;

    public MultilineTextBoxMixin(Panel p) {
        super(p);
    }

    @Inject(at = {@At(value = "TAIL")}, method = {"createTextField"})
    public void init(String text, int width, CallbackInfo ci) {
        koreanPatch$wrapper = new WrapperMultilineTextField((MultilineTextFieldAccessor) this.textField);
    }

    @Inject(at = {@At(value = "HEAD")}, method = {"charTyped"}, cancellable = true)
    public void charTyped(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        koreanPatch$wrapper.charTyped(event, cir, true, isFocused());
        if (cir.getReturnValue() != null) {
            recalculateHeight();
        }
    }

    @Inject(at = {@At(value = "HEAD")}, method = {"keyPressed"}, cancellable = true)
    private void keyPressed(Key key, CallbackInfoReturnable<Boolean> cir) {
        koreanPatch$wrapper.keyPressed(key.event(), cir);
        if (cir.getReturnValue() != null) {
            recalculateHeight();
        }
    }
}

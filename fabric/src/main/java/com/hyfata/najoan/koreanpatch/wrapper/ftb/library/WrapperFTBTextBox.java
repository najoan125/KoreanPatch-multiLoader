package com.hyfata.najoan.koreanpatch.wrapper.ftb.library;

import com.hyfata.najoan.koreanpatch.client.GUIStatus;
import com.hyfata.najoan.koreanpatch.mixin.accessor.CreativeModeInventoryScreenInvoker;
import com.hyfata.najoan.koreanpatch.process.HangulProcessor;
import com.hyfata.najoan.koreanpatch.process.LangTypeManager;
import com.hyfata.najoan.koreanpatch.process.keyboard.KeyboardLayout;
import com.hyfata.najoan.koreanpatch.util.HangulUtil;
import com.hyfata.najoan.koreanpatch.wrapper.InterfaceIMEWrapper;
import com.hyfata.najoan.koreanpatch.wrapper.handler.IMEWrapperHandler;
import dev.ftb.mods.ftblibrary.ui.TextBox;
import dev.ftb.mods.ftblibrary.ui.input.Key;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.util.StringUtil;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class WrapperFTBTextBox implements InterfaceIMEWrapper {
    private final TextBox accessor;
    private final Minecraft client = Minecraft.getInstance();

    public WrapperFTBTextBox(TextBox accessor) {
        this.accessor = accessor;
    }

    @Override
    public int getCursor() {
        return accessor.getCursorPosition();
    }

    @Override
    public void writeText(String str) {
        accessor.writeText(str);
        updateScreen();
    }

    @Override
    public void modifyText(String str) {
        int cursorPosition = accessor.getCursorPosition();
        accessor.setSelectionPos(cursorPosition - 1);
        accessor.writeText(str);
    }

    private void updateScreen() {
        if (this.client.screen == null) {
            return;
        }
        if (this.client.screen instanceof CreativeModeInventoryScreen && !accessor.getText().isEmpty()) {
            ((CreativeModeInventoryScreenInvoker) this.client.screen).updateCreativeSearch();
        }
    }

    private boolean onBackspaceKeyPressed() {
        if (!accessor.getSelectedText().isEmpty()) {
            return false;
        }

        int cursorPosition = accessor.getCursorPosition();
        return IMEWrapperHandler.onBackspaceKeyPressed(this, cursorPosition, accessor.getText());
    }

    private boolean onHangulCharTyped(int keyCode, int modifiers) {
        return IMEWrapperHandler.onHangulCharTyped(this, keyCode, modifiers, accessor.getText(), accessor.getSelectedText().isEmpty());
    }

    private boolean validateKeyPressed(Key key) {
        Minecraft client = Minecraft.getInstance();
        if (client.screen != null &&
                GUIStatus.getInstance().shouldApplyInjection() &&
                key.keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            return onBackspaceKeyPressed();
        }
        return false;
    }

    public void keyPressed(Key key, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (validateKeyPressed(key)) {
            callbackInfo.setReturnValue(Boolean.TRUE);
        }
    }

    private boolean validateCharTyped(char chr, boolean isEditable) {
        return Minecraft.getInstance().screen != null &&
                GUIStatus.getInstance().shouldApplyInjection() &&
                LangTypeManager.getInstance().isKorean() &&
                isEditable &&
                SharedConstants.isAllowedChatCharacter(chr) &&
                Character.charCount(chr) == 1;
    }

    public void charTyped(char chr, int modifiers, CallbackInfoReturnable<Boolean> cir, boolean isEditable) {
        if (!validateCharTyped(chr, isEditable)) {
            return;
        }

        int qwertyIndex = KeyboardLayout.INSTANCE.getQwertyIndexCodePoint(chr);
        if (qwertyIndex == -1) {
            KeyboardLayout.INSTANCE.assemblePosition = -1;
            return;
        }

        if (accessor.isFocused()) {
            cir.setReturnValue(Boolean.TRUE);
        } else {
            cir.setReturnValue(Boolean.FALSE);
            return;
        }

        char curr = KeyboardLayout.INSTANCE.layout.toCharArray()[qwertyIndex];
        if (this.getCursor() == 0 || !HangulProcessor.isHangulCharacter(curr) || !onHangulCharTyped(chr, modifiers)) {

            this.writeText(String.valueOf(HangulUtil.getFixedHangulChar(modifiers, chr, curr)));
            KeyboardLayout.INSTANCE.assemblePosition = HangulProcessor.isHangulCharacter((curr)) ? this.getCursor() : -1;
        }
    }
}

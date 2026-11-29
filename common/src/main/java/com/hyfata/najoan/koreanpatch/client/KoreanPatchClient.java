package com.hyfata.najoan.koreanpatch.client;

import com.hyfata.najoan.koreanpatch.config.ConfigManager;
import com.hyfata.najoan.koreanpatch.storage.InputStatusStorage;
import com.hyfata.najoan.koreanpatch.driver.InputController;
import com.hyfata.najoan.koreanpatch.driver.InputManager;

public class KoreanPatchClient {
    public static volatile boolean loaded = false;

    public static void init() {
        KeyBinds.register();
    }

    public static void clientStarted() {
        InputManager.applyController(InputController.newController());
        ConfigManager.getInstance().init();
        InputStatusStorage.getInstance().load();
        loaded = true;
        Constants.LOG.info("Korean Patch Loaded");
    }
}
package com.hyfata.najoan.koreanpatch.driver;

public class InputManager {
    private static volatile InputController controller;

    public static void applyController(InputController controller) {
        InputManager.controller = controller;
    }

    public static InputController getController() {
        return controller;
    }
}

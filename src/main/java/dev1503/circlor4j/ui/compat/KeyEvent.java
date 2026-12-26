package dev1503.circlor4j.ui.compat;

import org.lwjgl.glfw.GLFW;
public record KeyEvent(int key, int scanCode, int modifiers) {
 public boolean hasShiftDown() { return (modifiers & GLFW.GLFW_MOD_SHIFT) != 0; }
 public boolean hasControlDown() { return (modifiers & (net.minecraft.client.Minecraft.ON_OSX ? GLFW.GLFW_MOD_SUPER : GLFW.GLFW_MOD_CONTROL)) != 0; }
 public boolean hasAltDown() { return (modifiers & GLFW.GLFW_MOD_ALT) != 0; }
 public boolean isEscape() { return key == GLFW.GLFW_KEY_ESCAPE; }
 public boolean isLeft() { return key == GLFW.GLFW_KEY_LEFT; }
 public boolean isRight() { return key == GLFW.GLFW_KEY_RIGHT; }
 public boolean isPaste() { return key == GLFW.GLFW_KEY_V && hasControlDown() && !hasAltDown() && !hasShiftDown(); }
}

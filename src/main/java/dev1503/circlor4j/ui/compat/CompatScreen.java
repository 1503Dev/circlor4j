package dev1503.circlor4j.ui.compat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public abstract class CompatScreen extends Screen {
 protected CompatScreen(Component title) { super(title); }
 public void extractBackground(GuiGraphicsExtractor graphics) {}
 public abstract void extractRenderState(GuiGraphicsExtractor graphics);
 @Override public void render(GuiGraphics graphics, int x, int y, float delta) {
  GuiGraphicsExtractor wrapper = new GuiGraphicsExtractor(graphics, x, y);
  extractBackground(wrapper);
  extractRenderState(wrapper);
 }
 @Override public boolean mouseClicked(double x, double y, int button) { return mouseClicked(new MouseButtonEvent(x,y,button), false); }
 @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) { return mouseDragged(new MouseButtonEvent(x,y,button),dx,dy); }
 @Override public boolean mouseReleased(double x, double y, int button) { return mouseReleased(new MouseButtonEvent(x,y,button)); }
 @Override public boolean keyPressed(int key,int scan,int mods) { return keyPressed(new KeyEvent(key,scan,mods)); }
 @Override public boolean charTyped(char c,int mods) { return charTyped(new CharacterEvent(c)); }
 public boolean mouseClicked(MouseButtonEvent event, boolean twice) { return super.mouseClicked(event.x(),event.y(),event.button()); }
 public boolean mouseDragged(MouseButtonEvent event,double dx,double dy) { return super.mouseDragged(event.x(),event.y(),event.button(),dx,dy); }
 public boolean mouseReleased(MouseButtonEvent event) { return super.mouseReleased(event.x(),event.y(),event.button()); }
 public boolean keyPressed(KeyEvent event) { return super.keyPressed(event.key(),event.scanCode(),event.modifiers()); }
 public boolean charTyped(CharacterEvent event) { return super.charTyped((char)event.codepoint(),0); }
}

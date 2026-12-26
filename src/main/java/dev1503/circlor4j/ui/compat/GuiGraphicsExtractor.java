package dev1503.circlor4j.ui.compat;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
public record GuiGraphicsExtractor(GuiGraphics graphics, int mouseX, int mouseY) {
 public int guiWidth() { return graphics.guiWidth(); }
 public int guiHeight() { return graphics.guiHeight(); }
 public void fill(int x,int y,int r,int b,int color) { graphics.fill(x,y,r,b,color); }
 public void fillGradient(int x,int y,int r,int b,int a,int c) { graphics.fillGradient(x,y,r,b,a,c); }
 public void outline(int x,int y,int w,int h,int color) { graphics.renderOutline(x,y,w,h,color); }
 public void enableScissor(int x,int y,int r,int b) { graphics.enableScissor(x,y,r,b); }
 public void disableScissor() { graphics.disableScissor(); }
 public void text(Font font,String text,int x,int y,int color) { text(font,text,x,y,color,true); }
 public void text(Font font,String text,int x,int y,int color,boolean shadow) { graphics.drawString(font,text,x,y,color,shadow); }
 public void item(ItemStack item,int x,int y) { graphics.renderItem(item,x,y); }
 /** Draw a popup in front of existing controls, including item icons and buffered text. */
 public void renderPopup(Runnable render) {
  graphics.flush();
  graphics.pose().pushPose();
  graphics.pose().translate(0, 0, 400);
  try {
   render.run();
  } finally {
   graphics.flush();
   graphics.pose().popPose();
  }
 }
 public Pose pose() { return new Pose(graphics.pose()); }
 public record Pose(PoseStack stack) {
  public void pushMatrix() { stack.pushPose(); }
  public void popMatrix() { stack.popPose(); }
  public void translate(float x,float y) { stack.translate(x,y,0); }
  public void scale(float x,float y) { stack.scale(x,y,1); }
  public void rotate(float angle) { stack.mulPose(Axis.ZP.rotation(angle)); }
 }
}

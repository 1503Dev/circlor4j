package dev1503.circlor4j.ui.compat;

public record CharacterEvent(int codepoint) {
 public boolean isAllowedChatCharacter() { return net.minecraft.util.StringUtil.isAllowedChatCharacter((char) codepoint); }
 public String codepointAsString() { return Character.toString(codepoint); }
}

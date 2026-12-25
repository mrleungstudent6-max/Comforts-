package lumien.custommainmenu.compat;

import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;

/** Button that draws itself. */
public abstract class BaseButton extends AbstractButton {
	private boolean hover;

	protected BaseButton(int x, int y, int width, int height, String narration) {
		super(x, y, width, height, Compat.literal(narration));
	}

	protected abstract void press();

	protected abstract void draw(Gfx gfx, int x, int y, boolean hovered);

	protected void hoverStarted() {}

	/** Replacement for the click sound, or null for the normal one. */
	protected String pressSound() {
		return null;
	}

	/** Under the mouse or selected with the keyboard. */
	public boolean hovered() {
		return hover && visible;
	}

	private void drawAt(Gfx gfx, int mouseX, int mouseY) {
		int left = getX(), top = getY();
		boolean now = mouseX >= left && mouseY >= top && mouseX < left + width && mouseY < top + height || isFocused();
		if (now && !hover) hoverStarted();
		hover = now;
		draw(gfx, left, top, now);
	}

	@Override
	public void playDownSound(SoundManager sounds) {
		String sound = pressSound();
		if (sound != null) Compat.playSound(sound);
		else super.playDownSound(sounds);
	}

	@Override
	public void onPress(InputWithModifiers input) {
		press();
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		drawAt(new Gfx(graphics), mouseX, mouseY);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		defaultButtonNarrationText(output);
	}
}

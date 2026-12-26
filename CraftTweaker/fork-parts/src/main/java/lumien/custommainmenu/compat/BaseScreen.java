package lumien.custommainmenu.compat;

import net.minecraft.client.gui.widget.button.AbstractButton;
import net.minecraft.client.gui.screen.Screen;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Hides how screens are drawn and get input in the different versions. */
public abstract class BaseScreen extends Screen {
	private static final int KEY_R = 82;

	protected BaseScreen(String title) {
		super(Compat.literal(title));
	}

	/** Drawn below the buttons. */
	protected abstract void drawBehind(Gfx gfx, int mouseX, int mouseY);

	/** Drawn above the buttons. */
	protected void drawFront(Gfx gfx, int mouseX, int mouseY) {}

	/** A left click that hit no button. */
	protected boolean clicked(double mouseX, double mouseY) {
		return false;
	}

	/** Ctrl + R */
	protected boolean reloadPressed() {
		return false;
	}

	protected void addButton(AbstractButton button) {
		super.addButton(button);
	}

	protected void drawVanillaBackground(Gfx gfx) {
		renderBackground(gfx.pose);
	}

	@Override
	public void render(MatrixStack pose, int mouseX, int mouseY, float partialTick) {
		drawBehind(new Gfx(pose), mouseX, mouseY);
		super.render(pose, mouseX, mouseY, partialTick);
		drawFront(new Gfx(pose), mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		return super.mouseClicked(mouseX, mouseY, button) || button == Compat.LEFT_BUTTON && clicked(mouseX, mouseY);
	}

	@Override
	public boolean keyPressed(int key, int scanCode, int modifiers) {
		return key == KEY_R && hasControlDown() && reloadPressed() || super.keyPressed(key, scanCode, modifiers);
	}
}

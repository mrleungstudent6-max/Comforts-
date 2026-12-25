package lumien.custommainmenu.compat;

import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import com.mojang.blaze3d.platform.InputConstants;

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
		addRenderableWidget(button);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		drawBehind(new Gfx(graphics), graphics.mouseX(), graphics.mouseY());
	}

	protected void drawVanillaBackground(Gfx gfx) {
		super.extractBackground(gfx.graphics);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		drawFront(new Gfx(graphics), graphics.mouseX(), graphics.mouseY());
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return super.mouseClicked(event, doubleClick) || event.button() == Compat.LEFT_BUTTON && clicked(event.x(), event.y());
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		boolean reload = event.key() == InputConstants.KEY_R;
		return reload && event.hasControlDown() && reloadPressed() || super.keyPressed(event);
	}
}

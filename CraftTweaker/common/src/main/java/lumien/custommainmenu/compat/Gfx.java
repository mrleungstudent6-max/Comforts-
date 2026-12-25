package lumien.custommainmenu.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.vertex.VertexConsumer;
import lumien.custommainmenu.mixin.GuiGraphicsAccessor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2f;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;

/** Drawing on the GUI. Everything except text ends up in {@link #quads}. */
public final class Gfx {
	private static final ResourceLocation WHITE = ResourceLocation.tryParse("custommainmenu:textures/gui/white.png");
	private final Font font = Minecraft.getInstance().font;

	public final GuiGraphics graphics;

	public Gfx(GuiGraphics graphics) {
		this.graphics = graphics;
	}

	public void quads(ResourceLocation texture, Quads quads) {
		if (quads.count() == 0) return;
		((GuiGraphicsAccessor) graphics).custommainmenu$renderState()
				.submitGuiElement(new QuadsState(texture, quads, new Matrix3x2f(graphics.pose())));
	}

	public void image(ResourceLocation texture, float x, float y, float width, float height, float u0, float v0, float u1, float v1, float alpha) {
		quads(texture, new Quads().rect(x, y, width, height, u0, v0, u1, v1, (int) (alpha * 255) << 24 | 0xFFFFFF));
	}

	public void fill(float x, float y, float width, float height, int argb) {
		gradient(x, y, width, height, argb, argb);
	}

	public void gradient(float x, float y, float width, float height, int top, int bottom) {
		quads(WHITE, new Quads().vertex(x, y, 0, 0, top).vertex(x, y + height, 0, 1, bottom)
				.vertex(x + width, y + height, 1, 1, bottom).vertex(x + width, y, 1, 0, top));
	}

	public int textWidth(String text) {
		return font.width(text);
	}

	public int lineHeight() {
		return font.lineHeight;
	}

	public void text(String text, int x, int y, int color, boolean shadow) {
		if (text.isEmpty()) return;
		if ((color & 0xFC000000) == 0) color |= 0xFF000000; // like old versions: no alpha means opaque
		graphics.drawString(font, text, x, y, color, shadow);
	}

	public void centeredText(String text, int x, int y, int color, boolean shadow) {
		text(text, x - textWidth(text) / 2, y, color, shadow);
	}

	public void push() {
		graphics.pose().pushMatrix();
	}

	public void pop() {
		graphics.pose().popMatrix();
	}

	public void translate(float x, float y) {
		graphics.pose().translate(x, y);
	}

	public void scale(float factor) {
		graphics.pose().scale(factor, factor);
	}

	public void rotate(float degrees) {
		graphics.pose().rotate((float) Math.toRadians(degrees));
	}

	/** Moves what follows (until {@link #pop}) in front of everything drawn before; newer versions do that by themselves. */
	public void toFront() {
	}

	/** The normal button texture in any size. */
	public void button(int x, int y, int width, int height, boolean active, boolean hovered) {
		ResourceLocation sprite = ResourceLocation.tryParse(!active ? "widget/button_disabled" : hovered ? "widget/button_highlighted" : "widget/button");
		sprite(sprite, x, y, width, height);
	}

	/** The normal language button. */
	public void languageButton(int x, int y, int width, int height, boolean hovered) {
		button(x, y, width, height, true, hovered);
		sprite(ResourceLocation.tryParse("icon/language"), x + (width - 15) / 2, y + (height - 15) / 2, 15, 15);
	}

	private void sprite(ResourceLocation sprite, int x, int y, int width, int height) {
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
	}

	private static final class QuadsState implements GuiElementRenderState {
		private final TextureSetup texture;
		private final Quads quads;
		private final Matrix3x2f pose;
		private final ScreenRectangle bounds;

		QuadsState(ResourceLocation id, Quads quads, Matrix3x2f pose) {
			AbstractTexture handle = Minecraft.getInstance().getTextureManager().getTexture(id);
			this.texture = TextureSetup.singleTexture(handle.getTextureView());
			this.quads = quads;
			this.pose = pose;
			float x0 = Float.MAX_VALUE, y0 = Float.MAX_VALUE, x1 = -Float.MAX_VALUE, y1 = -Float.MAX_VALUE;
			for (int i = 0; i < quads.count(); i++) {
				x0 = Math.min(x0, quads.x(i));
				y0 = Math.min(y0, quads.y(i));
				x1 = Math.max(x1, quads.x(i));
				y1 = Math.max(y1, quads.y(i));
			}
			int left = (int) Math.floor(x0), top = (int) Math.floor(y0);
			this.bounds = new ScreenRectangle(left, top, (int) Math.ceil(x1) - left, (int) Math.ceil(y1) - top).transformMaxBounds(pose);
		}

		@Override
		public void buildVertices(VertexConsumer buffer, float z) {
			for (int i = 0; i < quads.count(); i++) {
				buffer.addVertexWith2DPose(pose, quads.x(i), quads.y(i), z)
						.setUv(quads.u(i), quads.v(i)).setColor(quads.color(i));
			}
		}

		@Override
		public RenderPipeline pipeline() {
			return RenderPipelines.GUI_TEXTURED;
		}

		@Override
		public TextureSetup textureSetup() {
			return texture;
		}

		@Override
		public ScreenRectangle scissorArea() {
			return null;
		}

		@Override
		public ScreenRectangle bounds() {
			return bounds;
		}
	}
}

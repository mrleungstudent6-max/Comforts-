package lumien.custommainmenu.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.math.vector.Vector3f;

/** Drawing on the GUI. Everything except text ends up in {@link #quads}. */
public final class Gfx {
	private static final ResourceLocation WHITE = ResourceLocation.tryParse("custommainmenu:textures/gui/white.png");
	private final FontRenderer font = Minecraft.getInstance().font;

	public final MatrixStack pose;

	public Gfx(MatrixStack pose) {
		this.pose = pose;
	}

	public void quads(ResourceLocation texture, Quads quads) {
		if (quads.count() == 0) return;
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableTexture();
		RenderSystem.disableAlphaTest();
		RenderSystem.shadeModel(7425); // smooth, for gradients
		RenderSystem.color4f(1, 1, 1, 1);
		Minecraft.getInstance().getTextureManager().bind(texture);
		BufferBuilder buffer = Tessellator.getInstance().getBuilder();
		buffer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
		for (int i = 0; i < quads.count(); i++) {
			int color = quads.color(i);
			buffer.vertex(pose.last().pose(), quads.x(i), quads.y(i), 0).uv(quads.u(i), quads.v(i))
					.color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24).endVertex();
		}
		Tessellator.getInstance().end();
		RenderSystem.shadeModel(7424);
		RenderSystem.enableAlphaTest();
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
		if (shadow) font.drawShadow(pose, text, x, y, color);
		else font.draw(pose, text, x, y, color);
	}

	public void centeredText(String text, int x, int y, int color, boolean shadow) {
		text(text, x - textWidth(text) / 2, y, color, shadow);
	}

	public void push() {
		pose.pushPose();
	}

	public void pop() {
		pose.popPose();
	}

	public void translate(float x, float y) {
		pose.translate(x, y, 0);
	}

	public void scale(float factor) {
		pose.scale(factor, factor, 1);
	}

	public void rotate(float degrees) {
		pose.mulPose(Vector3f.ZP.rotationDegrees(degrees));
	}

	/** Moves what follows (until {@link #pop}) in front of everything drawn before; newer versions do that by themselves. */
	public void toFront() {
		pose.translate(0, 0, 400);
	}

	/** The normal button texture in any size. */
	public void button(int x, int y, int width, int height, boolean active, boolean hovered) {
		float v = !active ? 46 : hovered ? 86 : 66;
		ResourceLocation widgets = ResourceLocation.tryParse("textures/gui/widgets.png");
		if (width <= 200 && height <= 20) {
			// Four corners, so that all borders are visible
			float w = width / 2F, h = height / 2F, s = 1 / 256F;
			quads(widgets, new Quads()
					.rect(x, y, w, h, 0, v * s, w * s, (v + h) * s, -1)
					.rect(x + w, y, w, h, (200 - w) * s, v * s, 200 * s, (v + h) * s, -1)
					.rect(x, y + h, w, h, 0, (v + 20 - h) * s, w * s, (v + 20) * s, -1)
					.rect(x + w, y + h, w, h, (200 - w) * s, (v + 20 - h) * s, 200 * s, (v + 20) * s, -1));
		} else {
			float[] xs = {x, x + 3, x + width - 3, x + width}, ys = {y, y + 3, y + height - 3, y + height};
			float[] us = {0, 3, 197, 200}, vs = {v, v + 3, v + 17, v + 20};
			Quads quads = new Quads();
			for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) {
				quads.rect(xs[i], ys[j], xs[i + 1] - xs[i], ys[j + 1] - ys[j], us[i] / 256, vs[j] / 256, us[i + 1] / 256, vs[j + 1] / 256, -1);
			}
			quads(widgets, quads);
		}
	}

	/** The normal language button. */
	public void languageButton(int x, int y, int width, int height, boolean hovered) {
		float v = hovered ? 126 : 106;
		image(ResourceLocation.tryParse("textures/gui/widgets.png"), x, y, width, height, 0, v / 256, 20 / 256F, (v + 20) / 256, 1);
	}


}

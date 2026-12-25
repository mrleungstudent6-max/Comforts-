package lumien.custommainmenu.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;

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
		graphics.flush(); // text drawn before must stay below
		PoseStack pose = graphics.pose();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, texture);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		for (int i = 0; i < quads.count(); i++) {
			int color = quads.color(i);
			buffer.vertex(pose.last().pose(), quads.x(i), quads.y(i), 0).uv(quads.u(i), quads.v(i))
					.color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24).endVertex();
		}
		Tesselator.getInstance().end();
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
		graphics.pose().pushPose();
	}

	public void pop() {
		graphics.pose().popPose();
	}

	public void translate(float x, float y) {
		graphics.pose().translate(x, y, 0);
	}

	public void scale(float factor) {
		graphics.pose().scale(factor, factor, 1);
	}

	public void rotate(float degrees) {
		graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(degrees));
	}

	/** Moves what follows (until {@link #pop}) in front of everything drawn before; newer versions do that by themselves. */
	public void toFront() {
		graphics.pose().translate(0, 0, 400);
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
		RenderSystem.enableBlend();
		graphics.blitSprite(sprite, x, y, width, height);
	}

}

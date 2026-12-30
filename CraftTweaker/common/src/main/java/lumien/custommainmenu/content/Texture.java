package lumien.custommainmenu.content;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.imageio.ImageIO;
import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.config.Options;
import net.minecraft.resources.ResourceLocation;

/** Picture of a menu element. Only used on the render thread. */
public abstract class Texture {
	private static final long RETRY_MS = 1000;

	protected int width;
	protected int height;

	/** The texture to draw now, or null while there is none. */
	public abstract ResourceLocation id();

	/** Size in pixels, 0 while unknown. */
	public int width() {
		return width;
	}

	public int height() {
		return height;
	}

	public void close() {}

	public static Texture of(String name) {
		if (name.startsWith("web:")) return new Web(name.substring(4));
		if (name.startsWith("local:")) return new Local(name.substring(6));
		ResourceLocation id = ResourceLocation.tryParse(name);
		if (id == null) {
			CustomMainMenu.LOG.error("Invalid texture name {}: only lower case letters, digits and _ - . / are allowed", name);
			return new Missing();
		}
		return name.endsWith("apng") ? new Animated(id) : new Resource(id);
	}

	static byte[] toPng(BufferedImage image) throws IOException {
		// Write plain ARGB, Minecraft cannot read every PNG variant
		BufferedImage argb = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
		argb.getGraphics().drawImage(image, 0, 0, null);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(argb, "png", out);
		return out.toByteArray();
	}

	private static final class Missing extends Texture {
		@Override
		public ResourceLocation id() {
			return null;
		}
	}

	/** Texture of a mod or resource pack. */
	private static final class Resource extends Texture {
		private final ResourceLocation id;
		private long nextTry;

		Resource(ResourceLocation id) {
			this.id = id;
		}

		@Override
		public ResourceLocation id() {
			return id;
		}

		@Override
		public int width() {
			readSize();
			return width;
		}

		@Override
		public int height() {
			readSize();
			return height;
		}

		private void readSize() {
			if (width != 0 || System.currentTimeMillis() < nextTry) return;
			nextTry = System.currentTimeMillis() + RETRY_MS;
			try (InputStream input = Compat.openResource(id); DataInputStream data = new DataInputStream(input)) {
				data.readLong(); // PNG signature
				data.readLong(); // length and name of the header chunk
				width = data.readInt();
				height = data.readInt();
			} catch (IOException e) {
				CustomMainMenu.LOG.debug("Texture {} is not available", id);
			}
		}
	}

	/** A picture in config/CustomMainMenu/pictures. */
	private static final class Local extends Texture {
		private final String file;
		private boolean loaded;
		private ResourceLocation id;

		Local(String file) {
			this.file = file;
		}

		@Override
		public ResourceLocation id() {
			if (loaded) return id;
			loaded = true;
			java.nio.file.Path folder = lumien.custommainmenu.config.MenuConfigs.folder().resolve("pictures").toAbsolutePath().normalize();
			try {
				java.nio.file.Path path = folder.resolve(file).normalize();
				if (!path.startsWith(folder)) throw new IOException("Not in the folder pictures");
				BufferedImage image = ImageIO.read(path.toFile());
				if (image == null) throw new IOException("Not a supported picture");
				id = Compat.uploadTexture(toPng(image));
				width = image.getWidth();
				height = image.getHeight();
			} catch (IOException | RuntimeException e) {
				CustomMainMenu.LOG.error("Could not use the picture {}", file, e);
			}
			return id;
		}

		@Override
		public void close() {
			loaded = true;
			if (id != null) Compat.releaseTexture(id);
			id = null;
		}
	}

	private static final class Web extends Texture {
		private final String url;
		private boolean started;
		private boolean closed;
		private volatile BufferedImage downloaded;
		private ResourceLocation id;

		Web(String url) {
			this.url = url;
		}

		@Override
		public ResourceLocation id() {
			if (!Options.WEB_CONTENT.get() || closed) return null;
			if (!started) {
				started = true;
				String address = Placeholders.replace(url);
				Thread thread = new Thread(() -> {
					try {
						downloaded = ImageIO.read(new ByteArrayInputStream(TextSource.download(address)));
						if (downloaded == null) CustomMainMenu.LOG.error("Not a supported picture: {}", address);
					} catch (Exception e) {
						CustomMainMenu.LOG.error("Could not load the picture {}", address, e);
					}
				}, "CustomMainMenu picture");
				thread.setDaemon(true);
				thread.start();
			}
			BufferedImage image = downloaded;
			if (image != null) {
				downloaded = null;
				try {
					id = Compat.uploadTexture(toPng(image));
					width = image.getWidth();
					height = image.getHeight();
				} catch (IOException e) {
					CustomMainMenu.LOG.error("Could not use the picture {}", url, e);
				}
			}
			return id;
		}

		@Override
		public void close() {
			closed = true;
			if (id != null) Compat.releaseTexture(id);
		}
	}

	private static final class Animated extends Texture {
		private final ResourceLocation source;
		private ResourceLocation[] frames;
		private int[] frameEnds;
		private long nextTry;

		Animated(ResourceLocation source) {
			this.source = source;
		}

		@Override
		public ResourceLocation id() {
			if (frames == null) load();
			if (frames == null || frames.length == 0) return null;
			long time = System.currentTimeMillis() % Math.max(1, frameEnds[frames.length - 1]);
			int frame = 0;
			while (frame < frames.length - 1 && time >= frameEnds[frame]) frame++;
			return frames[frame];
		}

		private void load() {
			if (System.currentTimeMillis() < nextTry) return;
			nextTry = System.currentTimeMillis() + RETRY_MS;
			byte[] file;
			try (InputStream input = Compat.openResource(source)) {
				file = TextSource.read(input);
			} catch (IOException e) {
				CustomMainMenu.LOG.debug("Texture {} is not available", source);
				return;
			}
			try {
				List<Apng.Frame> decoded = Apng.read(file);
				ResourceLocation[] ids = new ResourceLocation[decoded.size()];
				int[] ends = new int[ids.length];
				int time = 0;
				for (int i = 0; i < ids.length; i++) {
					Apng.Frame frame = decoded.get(i);
					ids[i] = Compat.uploadTexture(toPng(frame.image));
					ends[i] = time += frame.durationMs;
					width = frame.image.getWidth();
					height = frame.image.getHeight();
				}
				frameEnds = ends;
				frames = ids;
			} catch (IOException | RuntimeException e) {
				CustomMainMenu.LOG.error("Could not read the animated picture {}", source, e);
				frames = new ResourceLocation[0];
			}
		}

		@Override
		public void close() {
			if (frames != null) for (ResourceLocation id : frames) Compat.releaseTexture(id);
			frames = new ResourceLocation[0];
		}
	}
}

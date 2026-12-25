package lumien.custommainmenu.compat;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.realmsclient.RealmsMainScreen;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.gui.ConfigScreen;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.core.Holder;
import net.minecraft.server.packs.resources.ResourceManager;
import com.mojang.blaze3d.Blaze3D;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.ChatOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

/** Everything whose name or signature depends on the Minecraft version and that is not drawing. */
public final class Compat {
	public static final int LEFT_BUTTON = com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
	private static int textureCounter;

	private Compat() {}

	public static Component literal(String text) {
		return Component.literal(text);
	}

	public static String minecraftVersion() {
		return SharedConstants.getCurrentVersion().name();
	}

	/** 0 means automatic. */
	public static int guiScale() {
		Options options = Minecraft.getInstance().options;
		if (options == null) return 0;
		return options.guiScale().get();
	}

	public static void setScreen(Screen screen) {
		Minecraft.getInstance().gui.setScreen(screen);
	}

	public static boolean isShiftDown() {
		return Minecraft.getInstance().hasShiftDown();
	}

	public static void initScreen(Screen screen, int width, int height) {
		screen.init(width, height);
	}

	public static boolean isVisible(AbstractButton button) {
		return button.isVisible();
	}

	public static void press(AbstractButton button) {
		button.onPress(new net.minecraft.client.input.KeyEvent(0, 0, 0, false));
	}

	public static InputStream openResource(Identifier id) throws IOException {
		return Minecraft.getInstance().getResourceManager().open(id);
	}

	public static Identifier uploadTexture(byte[] png) throws IOException {
		String name = "custommainmenu:dynamic/" + textureCounter++;
		Identifier id = Identifier.tryParse(name);
		NativeImage.read(png).close(); // fail here instead of later
		Minecraft.getInstance().getTextureManager().registerProvider(id, new TextureProvider2d() {
			@Override
			public TextureContents prepareState(ResourceManager resources, Identifier identifier) throws IOException {
				return new TextureContents(NativeImage.read(png), null);
			}
		});
		return id;
	}

	public static void releaseTexture(Identifier id) {
		Minecraft.getInstance().getTextureManager().release(id);
	}

	public static void playSound(String name) {
		Identifier id = Identifier.tryParse(name);
		if (id == null) return;
		SoundEvent sound = SoundEvent.createVariableRangeEvent(id);
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(sound), 1, 1));
	}

	public static void openLink(Screen parent, String link) {
		URI uri;
		try {
			uri = new URI(link);
			String scheme = uri.getScheme();
			if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) throw new IllegalArgumentException("Only http and https links are allowed");
		} catch (Exception e) {
			CustomMainMenu.LOG.error("Cannot open the link {}", link, e);
			return;
		}
		setScreen(new ConfirmLinkScreen(accepted -> {
			if (accepted) Blaze3D.openUri(uri);
			setScreen(parent);
		}, uri, false));
	}

	public static void openFolder(File folder) {
		Blaze3D.openPath(folder.toPath());
	}

	public static void loadWorld(Screen parent, String folder) {
		Minecraft.getInstance().createWorldOpenFlows().openWorld(folder, () -> setScreen(parent));
	}

	public static void connect(Screen parent, String name, String ip) {
		Minecraft minecraft = Minecraft.getInstance();
		ConnectScreen.startConnecting(parent, minecraft, ServerAddress.parseString(ip), new ServerData(name, ip, ServerData.Type.OTHER), false, null);
	}

	/** The screens the "openGui" action knows, except the mod list and custom menus. */
	public static void openGui(Screen parent, String name) {
		Minecraft minecraft = Minecraft.getInstance();
		Options options = minecraft.options;
		switch (name) {
			case "singleplayer":
				setScreen(new SelectWorldScreen(parent));
				break;
			case "singleplayer.createworld":
				CreateWorldScreen.openFresh(minecraft, () -> setScreen(parent));
				break;
			case "multiplayer":
				setScreen(new JoinMultiplayerScreen(parent));
				break;
			case "realms":
				setScreen(new RealmsMainScreen(parent));
				break;
			case "options":
				setScreen(new OptionsScreen(parent, options));
				break;
			case "languages":
				setScreen(new LanguageSelectScreen(parent, options, minecraft.getLanguageManager()));
				break;
			case "options.ressourcepacks": // spelling of the original mod
			case "options.resourcepacks":
				setScreen(new PackSelectionScreen(minecraft.getResourcePackRepository(), repository -> {
					options.updateResourcePacks(repository);
					setScreen(parent);
				}, minecraft.getResourcePackDirectory(), Component.translatable("resourcePack.title")));
				break;
			case "options.sounds":
				setScreen(new SoundOptionsScreen(parent, options));
				break;
			case "options.skinsettings":
				setScreen(new SkinCustomizationScreen(parent, options));
				break;
			case "options.video":
				setScreen(new VideoSettingsScreen(parent, minecraft, options));
				break;
			case "options.controls":
				setScreen(new ControlsScreen(parent, options));
				break;
			case "options.multiplayer":
				setScreen(new ChatOptionsScreen(parent, options));
				break;
			case "options.accessibility":
				setScreen(new AccessibilityOptionsScreen(parent, options));
				break;
			case "credits":
				setScreen(new CreditsAndAttributionScreen(parent));
				break;
			case "mainmenu":
				setScreen(new TitleScreen());
				break;
			case "custommainmenu.config":
				setScreen(new ConfigScreen(parent));
				break;
			default:
				CustomMainMenu.LOG.error("Unknown screen {}", name);
		}
	}
}

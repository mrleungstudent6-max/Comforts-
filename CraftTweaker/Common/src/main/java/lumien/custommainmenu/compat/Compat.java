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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.Util;
import net.minecraft.client.gui.screens.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.ChatOptionsScreen;
import net.minecraft.client.gui.screens.LanguageSelectScreen;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.SkinCustomizationScreen;
import net.minecraft.client.gui.screens.SoundOptionsScreen;
import net.minecraft.client.gui.screens.VideoSettingsScreen;
import net.minecraft.client.gui.screens.controls.ControlsScreen;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.TextComponent;

/** Everything whose name or signature depends on the Minecraft version and that is not drawing. */
public final class Compat {
	public static final int LEFT_BUTTON = 0;
	private static int textureCounter;

	private Compat() {}

	public static Component literal(String text) {
		return new TextComponent(text);
	}

	public static String minecraftVersion() {
		return SharedConstants.getCurrentVersion().getName();
	}

	/** 0 means automatic. */
	public static int guiScale() {
		Options options = Minecraft.getInstance().options;
		if (options == null) return 0;
		return options.guiScale;
	}

	public static void setScreen(Screen screen) {
		Minecraft.getInstance().setScreen(screen);
	}

	public static boolean isShiftDown() {
		return Screen.hasShiftDown();
	}

	public static void initScreen(Screen screen, int width, int height) {
		screen.init(Minecraft.getInstance(), width, height);
	}

	public static boolean isVisible(AbstractButton button) {
		return button.visible;
	}

	public static void press(AbstractButton button) {
		button.onPress();
	}

	public static InputStream openResource(ResourceLocation id) throws IOException {
		return Minecraft.getInstance().getResourceManager().getResource(id).getInputStream();
	}

	public static ResourceLocation uploadTexture(byte[] png) throws IOException {
		String name = "custommainmenu:dynamic/" + textureCounter++;
		ResourceLocation id = ResourceLocation.tryParse(name);
		Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(NativeImage.read(new ByteArrayInputStream(png))));
		return id;
	}

	public static void releaseTexture(ResourceLocation id) {
		Minecraft.getInstance().getTextureManager().release(id);
	}

	public static void playSound(String name) {
		ResourceLocation id = ResourceLocation.tryParse(name);
		if (id == null) return;
		SoundEvent sound = new SoundEvent(id);
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1, 1));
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
			if (accepted) Util.getPlatform().openUri(uri);
			setScreen(parent);
		}, link, false));
	}

	public static void openFolder(File folder) {
		Util.getPlatform().openFile(folder);
	}

	public static void loadWorld(Screen parent, String folder) {
		Minecraft.getInstance().loadLevel(folder);
	}

	public static void connect(Screen parent, String name, String ip) {
		Minecraft minecraft = Minecraft.getInstance();
		ConnectScreen.startConnecting(parent, minecraft, ServerAddress.parseString(ip), new ServerData(name, ip, false));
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
				setScreen(CreateWorldScreen.createFresh(parent));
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
				setScreen(new PackSelectionScreen(parent, minecraft.getResourcePackRepository(), repository -> {
					java.util.List<String> before = new java.util.ArrayList<>(options.resourcePacks);
					options.resourcePacks.clear();
					options.incompatibleResourcePacks.clear();
					repository.getSelectedPacks().forEach(pack -> {
						if (pack.isFixedPosition()) return;
						options.resourcePacks.add(pack.getId());
						if (!pack.getCompatibility().isCompatible()) options.incompatibleResourcePacks.add(pack.getId());
					});
					options.save();
					if (!options.resourcePacks.equals(before)) minecraft.reloadResourcePacks();
				}, minecraft.getResourcePackDirectory(), literal(net.minecraft.client.resources.language.I18n.get("resourcePack.title"))));
				break;
			case "options.sounds":
				setScreen(new SoundOptionsScreen(parent, options));
				break;
			case "options.skinsettings":
				setScreen(new SkinCustomizationScreen(parent, options));
				break;
			case "options.video":
				setScreen(new VideoSettingsScreen(parent, options));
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
				setScreen(new WinScreen(false, () -> setScreen(parent)));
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

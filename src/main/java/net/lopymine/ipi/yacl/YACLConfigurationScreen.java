package net.lopymine.ipi.yacl;

import dev.isxander.yacl3.api.*;
import lombok.experimental.ExtensionMethod;
import net.lopymine.ip.InventoryParticles;
import net.lopymine.ip.config.sub.InventoryParticlesCacheConfig.CacheInvalidateMode;
import net.lopymine.ipi.InventoryInteractions;
import net.lopymine.ipi.config.*;
import net.lopymine.ipi.config.sub.*;
import net.lopymine.ipi.config.sub.InventoryInteractionsItemsConfig.Mode;
import net.lopymine.ipi.yacl.screen.*;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.mossylib.yacl.api.*;
import net.lopymine.mossylib.yacl.extension.SimpleOptionExtension;
import net.minecraft.client.gui.screens.Screen;

@ExtensionMethod(SimpleOptionExtension.class)
public class YACLConfigurationScreen {

	private YACLConfigurationScreen() {
		throw new IllegalStateException("Screen class");
	}

	public static Screen createScreen(Screen parent) {
		InventoryInteractionsConfig defConfig = InventoryInteractionsConfig.getNewInstance();
		InventoryInteractionsConfig config = InventoryInteractionsConfig.getInstance();

		return SimpleYACLScreen.startBuilder(InventoryInteractions.MOD_ID, parent, config::saveAsync)
				.categories(getGeneralCategory(defConfig, config))
				.build();
	}

	private static SimpleCategory getGeneralCategory(InventoryInteractionsConfig defConfig, InventoryInteractionsConfig config) {
		return SimpleCategory.startBuilder("general")
				.groups(getMainGroup(defConfig.getMainConfig(), config.getMainConfig()))
				.groups(getItemsGroup(defConfig.getItemsConfig(), config.getItemsConfig()))
				.custom((builder) -> builder.group(getCacheGroup(defConfig.getCacheConfig(), config.getCacheConfig())));
	}

	private static SimpleGroup getMainGroup(InventoryInteractionsMainConfig defConfig, InventoryInteractionsMainConfig config) {
		return SimpleGroup.startBuilder("main").options(
				SimpleOption.<Boolean>startBuilder("mod_enabled")
						.withBinding(defConfig.isModEnabled(), config::isModEnabled, config::setModEnabled, false)
						.withController()
						.withDescription(SimpleContent.NONE),
				SimpleOption.<Integer>startBuilder("item_delay")
						.withBinding(defConfig.getItemDelay(), config::getItemDelay, config::setItemDelay, false)
						.withController(0, 250, 10, true)
						.withDescription(SimpleContent.NONE),
				SimpleOption.<DecorationsMode>startBuilder("decorations_mode")
						.withBinding(defConfig.getDecorationsMode(), config::getDecorationsMode, config::setDecorationsMode, false)
						.withController(DecorationsMode.class)
						.withDescription(SimpleContent.NONE),
				SimpleOption.<Boolean>startBuilder("debug_mode_enabled")
						.withBinding(defConfig.isDebugModeEnabled(), config::isDebugModeEnabled, config::setDebugModeEnabled, false)
						.withController()
						.withDescription(SimpleContent.NONE)
		);
	}

	private static SimpleGroup getItemsGroup(InventoryInteractionsItemsConfig defConfig, InventoryInteractionsItemsConfig config) {
		Option<String> itemsOption = SimpleOption.<String>startBuilder("items_list")
				.withBinding(defConfig.getItems(), config::getItems, config::setItems, false)
				.withController()
				.withDescription(SimpleContent.NONE)
				.build(InventoryInteractions.MOD_ID);

		return SimpleGroup.startBuilder("items_list").options(
				SimpleOption.<Mode>startBuilder("items_list_mode")
						.withBinding(defConfig.getMode(), config::getMode, config::setMode, false)
						.withController(Mode.class)
						.withDescription(SimpleContent.NONE)
						.build(InventoryInteractions.MOD_ID),
				itemsOption,
				ItemsSelectionOption.create("items_list_select", itemsOption)
		);
	}

	private static OptionGroup getCacheGroup(InventoryInteractionsCacheConfig defConfig, InventoryInteractionsCacheConfig config) {
		return SimpleGroup.startBuilder("cache").options(
				SimpleOption.<CacheInvalidateMode>startBuilder("invalidate_mode")
						.withBinding(defConfig.getInvalidateMode(), config::getInvalidateMode, config::setInvalidateMode, true)
						.withController(CacheInvalidateMode.class)
						.withDescription(SimpleContent.NONE)
		).options(
				SimpleOption.startButtonBuilder("invalidate_now", (screen, option) -> {
							ScreenUtils.set(CacheInvalidationScreen.create(screen));
						}).withDescription(SimpleContent.NONE)
						.build(InventoryInteractions.MOD_ID)
		).build(InventoryParticles.MOD_ID);
	}

}



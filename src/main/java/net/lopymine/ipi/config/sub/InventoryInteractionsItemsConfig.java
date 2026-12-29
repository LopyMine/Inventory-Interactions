package net.lopymine.ipi.config.sub;

import com.mojang.serialization.Codec;
import java.util.*;
import java.util.function.Supplier;
import lombok.*;
import net.lopymine.ip.InventoryParticles;
import net.lopymine.ipi.InventoryInteractions;
import net.lopymine.ipi.client.InventoryInteractionsClient;
import net.lopymine.mossylib.utils.CodecUtils;
import net.lopymine.mossylib.yacl.utils.EnumWithText;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;
import static com.mojang.serialization.codecs.RecordCodecBuilder.create;
import static net.lopymine.mossylib.utils.CodecUtils.option;

@Getter
public class InventoryInteractionsItemsConfig {

	public static final Codec<InventoryInteractionsItemsConfig> CODEC = create((instance) -> instance.group(
			option("mode", Mode.DISABLED, Mode.CODEC, InventoryInteractionsItemsConfig::getMode),
			option("items", "", Codec.STRING, InventoryInteractionsItemsConfig::getItems)
	).apply(instance, InventoryInteractionsItemsConfig::new));

	@Setter
	private Mode mode;
	private String items;

	@Getter(AccessLevel.NONE)
	private final Set<Identifier> ids = new HashSet<>();
	@Getter(AccessLevel.NONE)
	private final Set<String> mods = new HashSet<>();
	@Getter(AccessLevel.NONE)
	private final Set<TagKey<Item>> tags = new HashSet<>();

	public InventoryInteractionsItemsConfig(Mode mode, String items) {
		this.mode = mode;
		this.setItems(items);
	}

	public static Supplier<InventoryInteractionsItemsConfig> getNewInstance() {
		return () -> CodecUtils.parseNewInstanceHacky(CODEC);
	}

	public void setItems(String items) {
		this.items = items;
		this.ids.clear();
		this.mods.clear();
		this.tags.clear();

		for (String token : items.trim().split("\\s+")) {
			if (token.isEmpty()) {
				continue;
			}
			try {
				if (token.endsWith(":*")) {
					this.mods.add(token.substring(0, token.length() - 2));
				} else if (token.startsWith("#")) {
					this.tags.add(TagKey.create(Registries.ITEM, InventoryParticles.parseId(token.substring(1))));
				} else {
					this.ids.add(InventoryParticles.parseId(token));
				}
			} catch (Exception e) {
				InventoryInteractionsClient.LOGGER.warn("Invalid item in the items list: {}", token);
			}
		}
	}

	public boolean canAnimate(Item item) {
		return this.mode == Mode.DISABLED || (this.mode == Mode.WHITELIST) == this.isListed(item);
	}

	private boolean isListed(Item item) {
		Identifier id = BuiltInRegistries.ITEM.getKey(item);
		return this.ids.contains(id)
				|| this.mods.contains(id.getNamespace())
				|| this.tags.stream().anyMatch(item.builtInRegistryHolder()::is);
	}

	public enum Mode implements StringRepresentable, EnumWithText {

		DISABLED,
		WHITELIST,
		BLACKLIST;

		public static final Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);

		@Override
		public @NotNull String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}

		@Override
		public Component getText() {
			return InventoryInteractions.text("modmenu.option.items_list_mode." + this.getSerializedName());
		}
	}

}

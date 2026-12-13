package net.lopymine.ipi.family;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.*;
import lombok.*;
import net.lopymine.ipi.config.model.PhysicsModelConfig;
import net.lopymine.ipi.config.physics.PhysicsConfig;
import net.lopymine.ipi.resourcepack.manager.PhysicsModelsConfigsManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import static com.mojang.serialization.codecs.RecordCodecBuilder.create;
import static net.lopymine.mossylib.utils.CodecUtils.option;

@Getter
@Setter
@AllArgsConstructor
public class FamilyPhysicsModelConfig {

	public static final Codec<ArrayList<String>> COMPATIBLE_CODEC = Codec.either(Codec.BOOL, Codec.STRING.listOf()).xmap((either) -> {
		var mapped = either.mapLeft((bl) -> new ArrayList<>(List.of(bl ? "#all" : "#none")));
		return new ArrayList<>(mapped.right().orElseGet(() -> mapped.left().orElseThrow()));
	}, Either::right);

	public static final Codec<WhitelistAndBlacklist> LIST_CODEC = Codec.either(Codec.STRING.listOf(), WhitelistAndBlacklist.CODEC).xmap((either) -> {
		return either.left().map((list) -> new WhitelistAndBlacklist(new ArrayList<>(), new ArrayList<>(list)))
				.orElseGet(() -> either.right().orElseThrow());
	}, (lists) -> Either.left(lists.getWhitelist()));

	public static final Codec<FamilyPhysicsModelConfig> CODEC = create((instance) -> instance.group(
			option("special_markers", new WhitelistAndBlacklist(), LIST_CODEC, FamilyPhysicsModelConfig::getSpecialMarkers),
			option("keywords", new WhitelistAndBlacklist(), LIST_CODEC, FamilyPhysicsModelConfig::getKeywords),
			option("tags", new WhitelistAndBlacklist(), LIST_CODEC, FamilyPhysicsModelConfig::getTags),
			option("namespaces", new WhitelistAndBlacklist(), LIST_CODEC, FamilyPhysicsModelConfig::getNamespaces),
			option("base_texture", PhysicsModelConfig.DEFAULT_BASE_TEXTURE, Identifier.CODEC, FamilyPhysicsModelConfig::getBaseTexture),
			option("grab_corner", GrabCorner.ANY, GrabCorner.CODEC, FamilyPhysicsModelConfig::getGrabCorner),
			option("physics", PhysicsConfig.getNewInstance(), PhysicsConfig.CODEC, FamilyPhysicsModelConfig::getPhysics),
			option("family_groups", new ArrayList<>(), Codec.STRING, FamilyPhysicsModelConfig::getFamilyGroups),
			option("compatible", new ArrayList<>(), COMPATIBLE_CODEC, FamilyPhysicsModelConfig::getCompatibleGroups),
			option("priority", 1000, Codec.INT, FamilyPhysicsModelConfig::getPriority)
	).apply(instance, FamilyPhysicsModelConfig::new));

	private Identifier location;

	private WhitelistAndBlacklist specialMarkers;
	private WhitelistAndBlacklist keywords;
	private WhitelistAndBlacklist tags;
	private WhitelistAndBlacklist namespaces;
	private Identifier baseTexture;
	private GrabCorner grabCorner;
	private PhysicsConfig physics;
	private ArrayList<String> familyGroups;
	private ArrayList<String> compatibleGroups;
	private int priority;

	public FamilyPhysicsModelConfig(
			WhitelistAndBlacklist specialMarkers,
			WhitelistAndBlacklist keywords,
			WhitelistAndBlacklist tags,
			WhitelistAndBlacklist namespaces,
			Identifier baseTexture,
			GrabCorner grabCorner,
			PhysicsConfig physicsConfig,
			ArrayList<String> familyGroups,
			ArrayList<String> compatibleGroups,
			int priority
	) {
		this.specialMarkers   = specialMarkers;
		this.keywords         = keywords;
		this.tags             = tags;
		this.namespaces       = namespaces;
		this.baseTexture       = baseTexture;
		this.grabCorner       = grabCorner;
		this.physics          = physicsConfig;
		this.familyGroups     = familyGroups;
		this.compatibleGroups = compatibleGroups;
		this.priority         = priority;
	}

	public Identifier getBaseTextureInFolder() {
		return PhysicsModelsConfigsManager.getBaseTextureInFolder(this.baseTexture);
	}

	public enum GrabCorner implements StringRepresentable {

		ANY,
		BOTTOM,
		BOTTOM_LEFT,
		BOTTOM_RIGHT,
		TOP,
		TOP_LEFT,
		TOP_RIGHT,
		LEFT,
		RIGHT;

		public static final Codec<GrabCorner> CODEC = StringRepresentable.fromEnum(GrabCorner::values);


		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	@Getter
	@Setter
	@AllArgsConstructor
	public static class WhitelistAndBlacklist {

		public static final Codec<WhitelistAndBlacklist> CODEC = create((instance) -> instance.group(
				option("blacklist", new ArrayList<>(), Codec.STRING, WhitelistAndBlacklist::getBlacklist),
				option("whitelist", new ArrayList<>(), Codec.STRING, WhitelistAndBlacklist::getWhitelist)
		).apply(instance, WhitelistAndBlacklist::new));

		private ArrayList<String> blacklist;
		private ArrayList<String> whitelist;

		public WhitelistAndBlacklist() {
			this(new ArrayList<>(), new ArrayList<>());
		}
	}
}

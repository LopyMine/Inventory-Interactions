package net.lopymine.ipi.config;

import com.mojang.serialization.Codec;
import java.util.Locale;
import lombok.*;
import net.lopymine.ipi.InventoryInteractions;
import net.lopymine.mossylib.yacl.utils.EnumWithText;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

@Getter
@AllArgsConstructor
public enum DecorationsMode implements StringRepresentable, EnumWithText {

	ROTATE(false, false),
	STATIC_BAR(true, false),
	STATIC_COUNT(false, true),
	STATIC(true, true);

	public static final Codec<DecorationsMode> CODEC = StringRepresentable.fromEnum(DecorationsMode::values);

	private final boolean staticBar;
	private final boolean staticCount;

	@Override
	public @NotNull String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	@Override
	public Component getText() {
		return InventoryInteractions.text("modmenu.option.decorations_mode." + this.getSerializedName());
	}

}

package com.aksdes.signum;

import com.aksdes.signum.cache.SignTextCache;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.List;

public final class SignumDebugEntry implements DebugScreenEntry {

	public static final Identifier ID = Identifier.fromNamespaceAndPath(Signum.MOD_ID, "atlas");

	/** 26.4: строки F3 объединяются в группы с заголовком. Создаётся лениво — версия известна после инициализации мода. */
	private DebugGroup group;

	@Override
	public void display(final DebugScreenDisplayer displayer, final Level level, final LevelChunk clientChunk, final LevelChunk serverChunk) {
		if (!Signum.config.showDebugInfo) {
			return;
		}
		if (this.group == null) {
			this.group = DebugGroup.Builder.titled("Signum " + Signum.version).build();
		}
		final SignTextCache cache = Signum.cache;
		final String line;
		if (cache == null) {
			line = "unavailable" + (Signum.unavailableReason != null ? " (" + Signum.unavailableReason + ")" : "");
		} else if (!Signum.config.enabled) {
			line = "optimization off";
		} else {
			line = cache.debugLine();
		}
		displayer.addToGroup(this.group, List.of(line));
	}

	@Override
	public boolean isAllowed(final boolean reducedDebugInfo) {
		return true;
	}
}

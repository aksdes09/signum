package com.aksdes.signum.mixin;

import com.aksdes.signum.SignumDebugEntry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

/** Строка «Signum …» на экране F3 (во всех профилях отладочного экрана). В 26.4 записи F3 живут в реестре. */
@Mixin(DebugScreenEntries.class)
public abstract class DebugScreenEntriesMixin {

	@Shadow
	@Final
	@Mutable
	public static Map<DebugScreenProfile, Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus>> PROFILES;

	@Inject(method = "bootstrap", at = @At("RETURN"), require = 0)
	private static void signum$registerEntry(final WritableRegistry<DebugScreenEntry> registry, final CallbackInfo ci) {
		Registry.register(registry, SignumDebugEntry.ID, new SignumDebugEntry());
	}

	@Inject(method = "<clinit>", at = @At("RETURN"), require = 0)
	private static void signum$showInProfiles(final CallbackInfo ci) {
		final ResourceKey<DebugScreenEntry> key = ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, SignumDebugEntry.ID);
		final Map<DebugScreenProfile, Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus>> profiles = new HashMap<>();
		for (Map.Entry<DebugScreenProfile, Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus>> e : PROFILES.entrySet()) {
			final Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> entries = new HashMap<>(e.getValue());
			entries.put(key, DebugScreenEntryStatus.IN_OVERLAY);
			profiles.put(e.getKey(), entries);
		}
		PROFILES = profiles;
	}
}

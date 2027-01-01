package com.jagex.game.runetek5.client.loading;

import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub15;
import com.jagex.game.runetek5.deob.Static1;
import java.util.function.Consumer;

/** Executes one 592 loading stage per tick. A pending archive leaves the stage unchanged. */
public final class ClientLoading {

	private ClientLoading() {
	}

	public static void step(Consumer<byte[]> decodeDefaults, Consumer<String> showError) {
		checkSafeModeKey();
		advance(decodeDefaults, showError);
		// The normal network poll runs before loading. Let the socket writer
		// start this batch now, while the client draws the progress screen.
		if (MECType.aClass255_2 != null) MECType.aClass255_2.flushLoadingRequests();
	}

	static void advance(Consumer<byte[]> decodeDefaults, Consumer<String> showError) {
		switch (Static1.anInt5) {
			case 0: ArchiveLoading.prepareMemory(); break;
			case 10: ArchiveLoading.createCollisionMaps(); break;
			case 20: ArchiveLoading.registerArchives(); break;
			case 25: ArchiveLoading.prepareNatives(); break;
			case 30: ArchiveLoading.checkUpdates(); break;
			case 40: ArchiveLoading.loadDefaults(decodeDefaults); break;
			case 50: RendererLoading.prepareSound(); break;
			case 60: RendererLoading.loadCoreFonts(); break;
			case 70: RendererLoading.loadTitleScreen(); break;
			case 80: RendererLoading.loadTextures(); break;
			case 90: RendererLoading.announceRenderer(); break;
			case 95: RendererLoading.startRenderer(); break;
			case 100: RendererLoading.loadTitleResources(); break;
			case 110: DefinitionLoading.loadDefinitions(); break;
			case 120: LoginLoading.loadSprites(); break;
			case 130: LoginLoading.loadWordpack(); break;
			case 140: LoginLoading.loadInterfaces(); break;
			case 150: LoginLoading.loadInterfaceScripts(); break;
			case 160: LoginLoading.loadAdditionalFonts(); break;
			case 170: LoginLoading.loadWorldMap(); break;
			case 180: LoginLoading.loadWorldList(showError); break;
			case 190: LoginLoading.prepareLogin(); break;
			case 200: LoginLoading.finish(); break;
		}
	}

	private static void checkSafeModeKey() {
		if (!TextureOpBrightness.aClass50_Sub1_1.aBoolean297) {
			for (int index = 0; index < Class4_Sub6_Sub15.anInt3602; index++) {
				if (Class16_Sub2.aClass30Array4[index].method749() == 's' || Class16_Sub2.aClass30Array4[index].method749() == 'S') {
					TextureOpBrightness.aClass50_Sub1_1.aBoolean297 = true;
					break;
				}
			}
		}
	}
}

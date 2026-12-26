package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.deob.Class229;
import com.jagex.game.runetek5.graphics.map.worldmap.WorldMapElement;
import com.jagex.game.runetek5.scene.Class103;
import com.jagex.game.runetek5.toolkit.opengl.effect.CubeMapSpecularEffect;

/** Pure packed coordinate and marker helpers for the world map opcodes. */
public final class ScriptWorldMap {

	private ScriptWorldMap() {
	}

	public static int pack(int plane, int x, int y) {
		return plane << 28 | x << 14 | y;
	}

	public static int markerCount(Class103[] markers) {
		return markers.length;
	}

	public static int markerX(Class103[] markers, int index) {
		return markers[index].anInt3173;
	}

	public static int markerY(Class103[] markers, int index) {
		return markers[index].anInt3174;
	}

	public static int elementId(WorldMapElement element) {
		return element == null ? -1 : element.anInt1012;
	}

	public static int elementX(WorldMapElement element) {
		return element == null ? 0 : ScriptScene.x(element.anInt1023);
	}

	public static int elementY(WorldMapElement element) {
		return element == null ? 0 : ScriptScene.y(element.anInt1023);
	}

	public static String elementName(WorldMapElement element) {
		return element == null || element.aString15 == null ? "" : element.aString15;
	}

	public static int elementWidth(WorldMapElement element) {
		return element == null ? 0 : element.anInt1014 - element.anInt1010;
	}

	public static int elementHeight(WorldMapElement element) {
		return element == null ? 0 : element.anInt1019 - element.anInt1018;
	}

	public static boolean isValidMapMode(int mode) {
		return mode >= 1 && mode <= 2;
	}

	public static boolean isMapLoaded(int percent) {
		return percent == 100;
	}

	public static int elementZoom(WorldMapElement element) {
		return element == null ? -1 : element.anInt1016;
	}

	public static void setCountry(CubeMapSpecularEffect countries, int id, boolean add) {
		if (countries == null) {
			return;
		}
		Country country = countries.method2700((long) id);
		if (country != null && !add) {
			country.method5684();
			return;
		}
		if (country == null && add) {
			countries.method2703((long) id, new Country());
		}
	}

	public static boolean hasCountry(CubeMapSpecularEffect countries, int id) {
		if (countries == null) {
			return false;
		}
		return countries.method2700((long) id) != null;
	}

	public static boolean containsElement(Class229 elements, int id) {
		for (WorldMapElement element = (WorldMapElement) elements.method5089(); element != null; element = (WorldMapElement) elements.method5092()) {
			if (element.anInt1012 == id) {
				return true;
			}
		}
		return false;
	}

	public static int findMarker(Class103[] markers, int x, int y) {
		for (int i = 0; i < markers.length; i++) {
			Class103 marker = markers[i];
			if (marker.anInt3173 == x && marker.anInt3174 == y) {
				return i;
			}
		}
		return -1;
	}
}

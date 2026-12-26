package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.deob.Class229;
import com.jagex.game.runetek5.graphics.map.worldmap.WorldMapElement;
import com.jagex.game.runetek5.toolkit.opengl.effect.CubeMapSpecularEffect;
import com.jagex.game.runetek5.scene.Class103;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptWorldMapTest {

	@Test
	void packPlacesPlaneXAndYInTheExpectedBits() {
		assertEquals(0, ScriptWorldMap.pack(0, 0, 0));
		assertEquals(3 << 28 | 1234 << 14 | 5678, ScriptWorldMap.pack(3, 1234, 5678));
		assertEquals(2 << 28 | 3250 << 14 | 3260, ScriptWorldMap.pack(2, 3250, 3260));
	}

	@Test
	void packMatchesTheOriginalShiftAndOrMasking() {
		int packed = ScriptWorldMap.pack(-1, 0x3FFF, 0x3FFF);
		assertEquals(-1, packed);
		assertEquals(-1, ScriptScene.plane(packed));
		assertEquals(0x3FFF, ScriptScene.x(packed));
		assertEquals(0x3FFF, ScriptScene.y(packed));
	}

	@Test
	void markerHelpersReadAndFindMarkers() {
		Class103 first = new Class103();
		first.anInt3173 = 100;
		first.anInt3174 = 200;
		Class103 second = new Class103();
		second.anInt3173 = 300;
		second.anInt3174 = 400;
		Class103[] markers = new Class103[] { first, second };
		assertEquals(2, ScriptWorldMap.markerCount(markers));
		assertEquals(100, ScriptWorldMap.markerX(markers, 0));
		assertEquals(200, ScriptWorldMap.markerY(markers, 0));
		assertEquals(300, ScriptWorldMap.markerX(markers, 1));
		assertEquals(400, ScriptWorldMap.markerY(markers, 1));
		assertEquals(0, ScriptWorldMap.findMarker(markers, 100, 200));
		assertEquals(1, ScriptWorldMap.findMarker(markers, 300, 400));
		assertEquals(-1, ScriptWorldMap.findMarker(markers, 100, 400));
		assertEquals(-1, ScriptWorldMap.findMarker(markers, 300, 200));
		assertEquals(-1, ScriptWorldMap.findMarker(markers, 0, 0));
	}

	@Test
	void elementHelpersReadPackedCoordinatesAndZoom() {
		WorldMapElement element = new WorldMapElement(42, "pre", "Name", 1 << 28 | 123 << 14 | 456, -1, true, 5, 0);
		assertEquals(42, ScriptWorldMap.elementId(element));
		assertEquals(123, ScriptWorldMap.elementX(element));
		assertEquals(456, ScriptWorldMap.elementY(element));
		assertEquals(5, ScriptWorldMap.elementZoom(element));
		WorldMapElement zoomless = new WorldMapElement(7, "pre", "Other", 2 << 14 | 3, -1, true, 255, 0);
		assertEquals(0, ScriptWorldMap.elementZoom(zoomless));
	}

	@Test
	void elementHelpersUseTheOriginalDefaultsForAMissingElement() {
		assertEquals(-1, ScriptWorldMap.elementId(null));
		assertEquals(0, ScriptWorldMap.elementX(null));
		assertEquals(0, ScriptWorldMap.elementY(null));
		assertEquals(-1, ScriptWorldMap.elementZoom(null));
		assertEquals("", ScriptWorldMap.elementName(null));
	}

	@Test
	void elementHelpersReadTheBoundsWidthAndHeight() {
		WorldMapElement element = new WorldMapElement(1, "pre", "Name", 0, -1, true, 0, 0);
		element.anInt1010 = 100;
		element.anInt1014 = 350;
		element.anInt1018 = 200;
		element.anInt1019 = 500;
		assertEquals(250, ScriptWorldMap.elementWidth(element));
		assertEquals(300, ScriptWorldMap.elementHeight(element));
		assertEquals(0, ScriptWorldMap.elementWidth(null));
		assertEquals(0, ScriptWorldMap.elementHeight(null));
		WorldMapElement defaults = new WorldMapElement(1, "pre", "Name", 0, -1, true, 0, 0);
		assertEquals(-12800, ScriptWorldMap.elementWidth(defaults));
		assertEquals(-12800, ScriptWorldMap.elementHeight(defaults));
	}

	@Test
	void validMapModesAreOneAndTwo() {
		assertFalse(ScriptWorldMap.isValidMapMode(-1));
		assertFalse(ScriptWorldMap.isValidMapMode(0));
		assertTrue(ScriptWorldMap.isValidMapMode(1));
		assertTrue(ScriptWorldMap.isValidMapMode(2));
		assertFalse(ScriptWorldMap.isValidMapMode(3));
	}

	@Test
	void countryHelpersAddRemoveAndCheckIds() {
		CubeMapSpecularEffect countries = new CubeMapSpecularEffect(8);
		assertFalse(ScriptWorldMap.hasCountry(countries, 5));
		ScriptWorldMap.setCountry(countries, 5, true);
		assertTrue(ScriptWorldMap.hasCountry(countries, 5));
		ScriptWorldMap.setCountry(countries, 5, false);
		assertFalse(ScriptWorldMap.hasCountry(countries, 5));
		ScriptWorldMap.setCountry(countries, 5, false);
		assertFalse(ScriptWorldMap.hasCountry(countries, 5));
		ScriptWorldMap.setCountry(countries, 5, true);
		ScriptWorldMap.setCountry(countries, 5, true);
		assertTrue(ScriptWorldMap.hasCountry(countries, 5));
		assertFalse(ScriptWorldMap.hasCountry(null, 5));
		ScriptWorldMap.setCountry(null, 5, true);
	}

	@Test
	void mapIsLoadedOnlyAtOneHundredPercent() {
		assertFalse(ScriptWorldMap.isMapLoaded(-1));
		assertFalse(ScriptWorldMap.isMapLoaded(0));
		assertFalse(ScriptWorldMap.isMapLoaded(99));
		assertTrue(ScriptWorldMap.isMapLoaded(100));
		assertFalse(ScriptWorldMap.isMapLoaded(101));
	}

	@Test
	void containsElementFindsAnIdInARenderedElementList() {
		Class229 elements = new Class229();
		WorldMapElement first = new WorldMapElement(11, "pre", "First", 0, -1, true, 0, 0);
		WorldMapElement second = new WorldMapElement(22, "pre", "Second", 0, -1, true, 0, 0);
		elements.method5088(first);
		elements.method5088(second);
		assertTrue(ScriptWorldMap.containsElement(elements, 11));
		assertTrue(ScriptWorldMap.containsElement(elements, 22));
		assertFalse(ScriptWorldMap.containsElement(elements, 33));
		assertFalse(ScriptWorldMap.containsElement(new Class229(), 11));
	}

	@Test
	void elementNameReturnsTheDisplayNameOrEmptyString() {
		WorldMapElement named = new WorldMapElement(5, "pre", "Lumbridge", 0, -1, true, 0, 0);
		assertEquals("Lumbridge", ScriptWorldMap.elementName(named));
		WorldMapElement unnamed = new WorldMapElement(5, "pre", null, 0, -1, true, 0, 0);
		assertEquals("", ScriptWorldMap.elementName(unnamed));
	}
}

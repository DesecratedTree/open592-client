package com.jagex.game.runetek5.client.script;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptStringsTest {

	@Test
	void appendCharRejectsTheNullCharSentinel() {
		assertEquals("aZ", ScriptStrings.appendChar("a", 'Z'));
		assertThrows(RuntimeException.class, () -> ScriptStrings.appendChar("a", -1));
	}

	@Test
	void lengthCountsNullAsEmpty() {
		assertEquals(0, ScriptStrings.length(null));
		assertEquals(3, ScriptStrings.length("abc"));
	}

	@Test
	void characterChecksMatchTheOriginalRanges() {
		assertTrue(ScriptStrings.isPrintable(' '));
		assertTrue(ScriptStrings.isPrintable('~'));
		assertTrue(ScriptStrings.isPrintable('\u00a0'));
		assertTrue(ScriptStrings.isPrintable('\u00ff'));
		assertTrue(ScriptStrings.isPrintable('\u20ac'));
		assertTrue(ScriptStrings.isPrintable('\u0152'));
		assertTrue(ScriptStrings.isPrintable('\u2014'));
		assertTrue(ScriptStrings.isPrintable('\u0153'));
		assertTrue(ScriptStrings.isPrintable('\u0178'));
		assertFalse(ScriptStrings.isPrintable(0));
		assertFalse(ScriptStrings.isPrintable('\u0100'));

		assertTrue(ScriptStrings.isAlphanumeric('0'));
		assertTrue(ScriptStrings.isAlphanumeric('Z'));
		assertTrue(ScriptStrings.isAlphanumeric('a'));
		assertFalse(ScriptStrings.isAlphanumeric('_'));
		assertFalse(ScriptStrings.isAlphanumeric('\u00e9'));

		assertTrue(ScriptStrings.isLetter('A'));
		assertTrue(ScriptStrings.isLetter('z'));
		assertFalse(ScriptStrings.isLetter('0'));
		assertFalse(ScriptStrings.isLetter('\u00e9'));

		assertTrue(ScriptStrings.isDigit('5'));
		assertFalse(ScriptStrings.isDigit('a'));
		assertFalse(ScriptStrings.isDigit('\u0665'));
	}

	@Test
	void characterCaseConversionMatchesTheOriginalCast() {
		assertEquals('a', ScriptStrings.toLowerCase('A'));
		assertEquals('A', ScriptStrings.toUpperCase('a'));
		assertEquals('a', ScriptStrings.toLowerCase('a'));
		assertEquals('A', ScriptStrings.toUpperCase('A'));
	}

	@Test
	void compositionHelpersMatchTheOriginalOpCodes() {
		assertEquals("score:12", ScriptStrings.concatInt("score:", 12));
		assertEquals("score:-4", ScriptStrings.concatInt("score:", -4));
		assertEquals("Hello world", ScriptStrings.concat("Hello ", "world"));
		assertEquals("value:+3", ScriptStrings.appendSignedInt("value:", 3));
		assertEquals("value:-3", ScriptStrings.appendSignedInt("value:", -3));
		assertEquals("value:+0", ScriptStrings.appendSignedInt("value:", 0));
		assertEquals("hello", ScriptStrings.lowercase("HeLLo"));
		assertEquals("-12", ScriptStrings.fromInt(-12));
		assertEquals("0", ScriptStrings.fromInt(0));
	}

	@Test
	void chooseReturnsTheFirstTextOnlyWhenTheConditionIsTrue() {
		assertEquals("male", ScriptStrings.choose(true, "male", "female"));
		assertEquals("female", ScriptStrings.choose(false, "male", "female"));
	}

	@Test
	void escapeTagsReplacesAngleBracketsWithText() {
		assertEquals("", ScriptStrings.escapeTags(""));
		assertEquals("plain", ScriptStrings.escapeTags("plain"));
		assertEquals("<lt>lt<gt>", ScriptStrings.escapeTags("<lt>"));
		assertEquals("a<lt>b<gt>c", ScriptStrings.escapeTags("a<b>c"));
		assertEquals("<lt><gt><lt><gt>", ScriptStrings.escapeTags("<><>"));
	}

	@Test
	void formatLongMatchesTheLanguageSeparatorsAndGrouping() {
		assertEquals("0", ScriptStrings.formatLong(false, 0L, 0, 0));
		assertEquals("1234", ScriptStrings.formatLong(false, 1234L, 0, 0));
		assertEquals("1,234,567", ScriptStrings.formatLong(true, 1234567L, 0, 0));
		assertEquals("1.234.567", ScriptStrings.formatLong(true, 1234567L, 0, 1));
		assertEquals("1 234 567", ScriptStrings.formatLong(true, 1234567L, 0, 2));
		assertEquals("1,234.56", ScriptStrings.formatLong(true, 123456L, 2, 0));
		assertEquals("-1234", ScriptStrings.formatLong(false, -1234L, 0, 1));
		assertEquals("-1,234", ScriptStrings.formatLong(true, -1234L, 0, 0));
	}

	@Test
	void stripTagsDropsTextBetweenAngleBrackets() {
		assertEquals("Hello world", ScriptStrings.stripTags("Hello <col=ff0000>world"));
		assertEquals("ac", ScriptStrings.stripTags("a<b>c<unclosed"));
		assertEquals("", ScriptStrings.stripTags("<col=ffffff>"));
		assertEquals("xy", ScriptStrings.stripTags("x>y"));
	}
}

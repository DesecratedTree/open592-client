package net.runelite.client.plugins.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The plugin list's search: what a query in the search bar leaves in the list.
 *
 * <p>The keywords of a real entry are its name, description and tags, lowercased
 * and split on spaces ({@code PluginListItem} builds them that way), so the stub
 * below does the same and the cases read like the panel.
 */
class PluginSearchTest
{
	/** One plugin entry as the list panel builds it. */
	private static final class Entry implements SearchablePlugin
	{
		private final String name;
		private final List<String> keywords = new ArrayList<>();
		private final boolean pinned;

		private Entry(String name, boolean pinned, String... tags)
		{
			this.name = name;
			this.pinned = pinned;
			Collections.addAll(keywords, name.toLowerCase().split(" "));
			Collections.addAll(keywords, tags);
		}

		@Override
		public String getSearchableName()
		{
			return name;
		}

		@Override
		public List<String> getKeywords()
		{
			return keywords;
		}

		@Override
		public boolean isPinned()
		{
			return pinned;
		}
	}

	private static final Entry ATTACK = new Entry("Attack Styles", false, "combat");
	private static final Entry BANK = new Entry("Bank", false, "item");
	private static final Entry ZOOM = new Entry("Camera Zoom", true);

	private static List<Entry> all()
	{
		return new ArrayList<>(Arrays.asList(ATTACK, BANK, ZOOM));
	}

	private static List<String> names(List<Entry> plugins)
	{
		return plugins.stream().map(Entry::getSearchableName).collect(Collectors.toList());
	}

	@Test
	@DisplayName("an empty query is the whole list, with pinned plugins first")
	void emptyQueryShowsEverything()
	{
		assertEquals(Arrays.asList("Camera Zoom", "Attack Styles", "Bank"), names(PluginSearch.search(all(), "")));
	}

	@Test
	@DisplayName("a query filters on the plugin's name and its tags")
	void queryMatchesNameAndTags()
	{
		assertEquals(Collections.singletonList("Attack Styles"), names(PluginSearch.search(all(), "combat")));
		assertEquals(Collections.singletonList("Bank"), names(PluginSearch.search(all(), "bank")));
		assertEquals(Collections.singletonList("Camera Zoom"), names(PluginSearch.search(all(), "zoom")));
	}

	@Test
	@DisplayName("the query is matched regardless of case")
	void queryIsCaseInsensitive()
	{
		assertEquals(Collections.singletonList("Bank"), names(PluginSearch.search(all(), "BANK")));
	}

	@Test
	@DisplayName("every word of a query has to match")
	void allQueryWordsMustMatch()
	{
		// "Bank" carries both words, so it survives; "Attack Styles" carries neither.
		assertEquals(Collections.singletonList("Bank"), names(PluginSearch.search(all(), "bank item")));
		assertTrue(PluginSearch.search(all(), "bank combat").isEmpty());
	}

	@Test
	@DisplayName("a query nothing matches leaves the list empty")
	void unmatchedQueryEmptiesTheList()
	{
		assertTrue(PluginSearch.search(all(), "zzzz").isEmpty());
	}
}

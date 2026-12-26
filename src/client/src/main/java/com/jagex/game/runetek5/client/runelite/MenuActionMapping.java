package com.jagex.game.runetek5.client.runelite;

import net.runelite.api.MenuAction;

/**
 * Maps a 592 menu opcode onto RuneLite's {@link MenuAction}.
 *
 * <p>The opcode stored on a 592 menu entry is the same number RuneLite's enum
 * carries for the actions this revision has, so the table is a lookup rather
 * than an invented correspondence. Two adjustments are real, not cosmetic:
 *
 * <ul>
 *   <li>the client stores "deprioritised" entries as {@code opcode + 2000} and
 *       subtracts it again before dispatching, so it is normalised here too;</li>
 *   <li>opcodes this revision has no named action for resolve to
 *       {@code UNKNOWN}, which this class reports as null so the caller posts
 *       nothing rather than a guessed action.</li>
 * </ul>
 *
 * <p>Pure on purpose: table-tested, no deob statics.
 */
public final class MenuActionMapping {

	/** Added by the client to mark an entry as deprioritised. */
	public static final int DEPRIORITIZE_OFFSET = MenuAction.MENU_ACTION_DEPRIORITIZE_OFFSET;

	private MenuActionMapping() {
	}

	/**
	 * @param opcode the opcode stored on the 592 menu entry
	 * @return the matching action, or null when this revision names none
	 */
	public static MenuAction fromDeobOpcode(int opcode) {
		int normalised = opcode >= DEPRIORITIZE_OFFSET ? opcode - DEPRIORITIZE_OFFSET : opcode;
		MenuAction action = MenuAction.of(normalised);
		return action == MenuAction.UNKNOWN ? null : action;
	}

	/** Normalises the client's stored opcode, for callers that need the number. */
	public static int normalise(int opcode) {
		return opcode >= DEPRIORITIZE_OFFSET ? opcode - DEPRIORITIZE_OFFSET : opcode;
	}
}

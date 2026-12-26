package com.jagex.game.runetek5.cache.node;

import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.deob.Class183;
import org.openrs2.deob.annotation.OriginalMember;

/** Saves the successor before returning a node so callers may unlink it. */
public class DequeCursor {
	@OriginalMember(owner = "client!em", name = "e", descriptor = "Lclient!vu;")
	private Country aClass4_70;

	@OriginalMember(owner = "client!em", name = "f", descriptor = "Lclient!pk;")
	private Class183 aClass183_5;

	protected DequeCursor() {
	}

	public DequeCursor(Class183 deque) {
		bind(deque);
	}

	public final Country first() {
		aClass4_70 = aClass183_5.aClass4_207.aClass4_262;
		return next();
	}

	public final Country next() {
		Country node = aClass4_70;
		aClass4_70 = node == aClass183_5.aClass4_207 ? null : node.aClass4_262;
		return node == aClass183_5.aClass4_207 ? null : node;
	}

	protected final void bind(Class183 deque) {
		aClass183_5 = deque;
	}
}

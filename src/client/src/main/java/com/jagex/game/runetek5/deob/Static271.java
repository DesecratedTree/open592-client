package com.jagex.game.runetek5.deob;

import com.jagex.game.runetek5.cache.node.lru.LRUCache;
import com.jagex.game.runetek5.client.script.ClientScriptEngine;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

/** Original 592 entry points retained for compatibility. */
public final class Static271 {

	@OriginalMember(owner = "client!nr", name = "z", descriptor = "Lclient!fa;")
	public static final LRUCache aClass68_29 = new LRUCache(4);

	@OriginalMember(owner = "client!nr", name = "b", descriptor = "()V")
	public static void profileClear() {
	}

	@OriginalMember(owner = "client!nr", name = "a", descriptor = "(Lclient!op;)V")
	public static void executeHookInner(@OriginalArg(0) HookRequest hookRequest) {
		ClientScriptEngine.executeHook(hookRequest);
	}

	@OriginalMember(owner = "client!nr", name = "b", descriptor = "(IZ)V")
	public static void profileOutput() {
	}

	@OriginalMember(owner = "client!nr", name = "d", descriptor = "(I)V")
	public static void runInterfaceOnLoadScripts(@OriginalArg(0) int interfaceId) {
		ClientScriptEngine.runInterfaceOnLoad(interfaceId);
	}

	@OriginalMember(owner = "client!nr", name = "a", descriptor = "(Lclient!pn;II)V")
	public static void method3899(@OriginalArg(0) Class186 arg0, @OriginalArg(1) int arg1, @OriginalArg(2) int arg2) {
		ClientScriptEngine.runTrigger(arg0, arg1, arg2);
	}
}

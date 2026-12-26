package com.jagex.game.runetek5.client.bootstrap;

import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub25;
import com.jagex.game.runetek5.sign.SignLink;
import java.lang.reflect.Method;
import org.openrs2.deob.annotation.Pc;

/** Legacy JVM checks performed before creating the canvas. */
public final class RuntimeCompatibility {

	private RuntimeCompatibility() {
	}

	public static boolean supported(String vendor, String version) {
		if (vendor == null) {
			return true;
		}
		String name = vendor.toLowerCase();
		if (name.contains("sun") || name.contains("apple")) {
			return !version.equals("1.1") && !version.startsWith("1.1.")
				&& !version.equals("1.2") && !version.startsWith("1.2.");
		}
		return !name.contains("ibm") || (version != null && !version.equals("1.4.2"));
	}

	static boolean legacyJava5Flag(String version) {
		if (version == null || !version.startsWith("1.")) {
			return false;
		}
		int minor = 0;
		for (int i = 2; i < version.length(); i++) {
			char digit = version.charAt(i);
			if (digit < '0' || digit > '9') {
				break;
			}
			minor = minor * 10 + digit - '0';
		}
		return minor >= 5;
	}

	public static void configureApplet() {
		if (legacyJava5Flag(SignLink.aString24)) {
			Class4_Sub6_Sub25.aBoolean455 = true;
		}
		if (Class126.aClass66_4.anApplet1 != null) {
			@Pc(114) Method method = SignLink.aMethod2;
			if (method != null) {
				try {
					method.invoke(Class126.aClass66_4.anApplet1, Boolean.TRUE);
				} catch (@Pc(129) Throwable ignored) {
				}
			}
		}
	}
}

package com.jagex.game.runetek5.graphics;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;
import com.jagex.game.runetek5.deob.Static366;
import com.jagex.game.runetek5.js5.Js5ResourceProvider;
import com.jagex.game.runetek5.sign.SignLink;

/**
 * Loads the Jagex natives (jaclib and jaggl) from JS5 index 30.
 *
 * <p>This is the 592 client's native loading: index 30 is a named file store
 * whose archives are the per-platform paths published by the update server,
 * such as {@code windows/x86_64/jaclib.dll} or
 * {@code macos/universal/libjaclib.jnilib}. The client asks for the path that
 * matches the running JVM instead of guessing which group is which from the
 * binary, writes the library into the SignLink cache, and loads it from
 * there. The same client build therefore works everywhere instead of
 * shipping platform-specific DLLs/dylibs with it.</p>
 *
 * <p>{@link #prepare()} runs in the loading sequence as soon as index 30 is
 * available, before the other indexes are downloaded and before any toolkit
 * is created. It is deliberately non-blocking: one attempt per game-loop
 * frame, while the loop keeps pumping the JS5 socket, so the native archives
 * arrive in the normal request flow instead of stalling the loader.</p>
 */
public final class NativeLibraries {

	private static final int CACHE_ID = 32;
	private static final String CACHE_SUBDIRECTORY = "runescape";
	private static final long PREPARE_TIMEOUT = 15000L;

	private static final String[] LIBRARIES = { "jaclib", "jaggl" };

	private static final Set<String> installed = new HashSet<String>();
	private static final Set<String> loaded = new HashSet<String>();

	private static File cacheDirectory;
	private static boolean prepared;
	private static long prepareDeadline;

	private NativeLibraries() {
	}

	/**
	 * Advances native installation by one step. Call once per frame from the
	 * loading sequence: it requests the index-30 archives and returns true
	 * when every library for this platform is on disk and ready to load.
	 *
	 * @return whether the natives are installed (or no longer worth waiting
	 * for), so the client may continue loading.
	 */
	public static synchronized boolean prepare() {
		if (prepared) {
			return true;
		}
		if (Static366.aClass76_100 == null) {
			// No native archive was advertised: use an existing cached native or
			// the normal library-path/software-renderer fallback, without waiting.
			prepared = true;
			return true;
		}
		long now = System.currentTimeMillis();
		if (prepareDeadline == 0L) {
			prepareDeadline = now + PREPARE_TIMEOUT;
		}
		boolean complete = true;
		for (int i = 0; i < LIBRARIES.length; i++) {
			String library = LIBRARIES[i];
			if (installed.contains(library)) {
				continue;
			}
			String path = nativePath(library);
			if (path == null) {
				// No native exists for this platform; let the toolkit fall back.
				installed.add(library);
				continue;
			}
			File file = cachedFile(library);
			if (isNativeFile(file) || fetchInto(library, path, file)) {
				installed.add(library);
			} else {
				complete = false;
			}
		}
		if (complete) {
			prepared = true;
			return true;
		}
		if (now >= prepareDeadline) {
			System.out.println("[natives] timed out waiting for index 30; continuing");
			prepared = true;
			return true;
		}
		// Keep the request/socket moving even when this is called outside the
		// normal tick (the loading loop pumps these as well).
		pumpRequests();
		return false;
	}

	/**
	 * @return whether jaclib and jaggl for this platform can be installed
	 * from index 30 (or are already in the cache).
	 */
	public static synchronized boolean isAvailable() {
		for (int i = 0; i < LIBRARIES.length; i++) {
			String library = LIBRARIES[i];
			String path = nativePath(library);
			if (path == null) {
				continue;
			}
			File file = cachedFile(library);
			if (!isNativeFile(file) && !fetchInto(library, path, file)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Loads a Jagex native, installing the copy for this platform from index 30
	 * first and falling back to {@link System#loadLibrary(String)}.
	 */
	public static synchronized void load(String name) {
		if (loaded.contains(name)) {
			return;
		}
		File file = installBlocking(name);
		if (file != null && loadFile(file)) {
			loaded.add(name);
			System.out.println("[natives] loaded " + name + " from " + file.getPath());
			return;
		}
		System.out.println("[natives] falling back to java.library.path for " + name);
		System.loadLibrary(name);
		loaded.add(name);
	}

	/**
	 * Last-resort path for callers that did not go through {@link #prepare()}:
	 * retry the fetch for a short while, pumping the JS5 socket, because the
	 * worker only delivers a group once the socket loop runs.
	 */
	private static File installBlocking(String library) {
		String path = nativePath(library);
		File file = cachedFile(library);
		if (isNativeFile(file) || path == null) {
			return file;
		}
		if (Static366.aClass76_100 == null) {
			return null;
		}
		long deadline = System.currentTimeMillis() + 5000L;
		while (true) {
			if (fetchInto(library, path, file) || System.currentTimeMillis() >= deadline) {
				return isNativeFile(file) ? file : null;
			}
			pumpRequests();
			try {
				Thread.sleep(10L);
			} catch (InterruptedException ignored) {
				return null;
			}
		}
	}

	/**
	 * One request/read attempt for a named index-30 archive. Returns true once
	 * a valid native is in the cache.
	 */
	private static boolean fetchInto(String library, String path, File file) {
		Js5ResourceProvider provider = Static366.aClass76_100;
		if (provider == null || file == null) {
			return false;
		}
		try {
			// method2100 is the decoded master index's group count; until it is
			// non-zero the named lookup cannot resolve the archive yet.
			if (provider.method2100() <= 0) {
				return false;
			}
			int group = provider.method2099(path);
			if (group < 0) {
				return false;
			}
			// Ask for the archive even though the read below also requests it:
			// this keeps the prefetch queue aware that the group is wanted.
			provider.method2126(path);
			byte[] data = provider.method2109(path, "");
			if (data == null) {
				data = provider.method2122(group);
			}
			if (data == null || !isNativeBinary(data)) {
				return false;
			}
			if (!sameContent(file, data)) {
				write(file, data);
			}
			if (!isNativeFile(file)) {
				return false;
			}
			System.out.println("[natives] installed " + library + " from " + path + " (" + data.length + " bytes)");
			return true;
		} catch (Throwable throwable) {
			return false;
		}
	}

	private static void pumpRequests() {
		if (Class64_Sub1.aClass159_1 != null) {
			try {
				Class64_Sub1.aClass159_1.method3819();
			} catch (Throwable ignored) {
			}
		}
		if (MECType.aClass255_2 != null) {
			try {
				MECType.aClass255_2.loop();
			} catch (Throwable ignored) {
			}
		}
	}

	private static boolean loadFile(File file) {
		try {
			file = new File(file.getCanonicalPath());
		} catch (IOException ignored) {
		}
		try {
			System.load(file.getPath());
			return true;
		} catch (Throwable ignored) {
			return false;
		}
	}

	/**
	 * Builds the index 30 archive name for a library, e.g.
	 * {@code windows/x86_64/jaclib.dll}.
	 */
	static String nativePath(String library) {
		String osName = SignLink.aString25;
		if (osName == null) {
			osName = System.getProperty("os.name", "");
		}
		String osArch = SignLink.aString21;
		if (osArch == null) {
			osArch = System.getProperty("os.arch", "");
		}
		return nativePath(library, osName, osArch);
	}

	static String nativePath(String library, String osName, String osArch) {
		String fileName = libraryFileName(library, osName);
		if (fileName == null) {
			return null;
		}
		String os = osName.toLowerCase();
		String directory;
		if (os.startsWith("win")) {
			directory = "windows/";
		} else if (os.startsWith("linux")) {
			directory = "linux/";
		} else if (os.startsWith("mac")) {
			directory = "macos/";
		} else {
			return null;
		}
		String arch = osArch.toLowerCase();
		String architecture;
		if (arch.startsWith("amd64") || arch.startsWith("x86_64")) {
			architecture = "x86_64/";
		} else if (arch.startsWith("i386") || arch.startsWith("i486") || arch.startsWith("i586")
				|| arch.startsWith("i686") || arch.startsWith("x86")) {
			architecture = "x86/";
		} else if (arch.startsWith("ppc")) {
			architecture = "ppc/";
		} else {
			architecture = "universal/";
		}
		return directory + architecture + fileName;
	}

	static String libraryFileName(String library, String osName) {
		String os = osName.toLowerCase();
		if (os.startsWith("win")) {
			return library + ".dll";
		}
		if (os.startsWith("linux")) {
			return "lib" + library + ".so";
		}
		if (os.startsWith("mac")) {
			return "lib" + library + ".jnilib";
		}
		return null;
	}

	private static File cachedFile(String library) {
		String fileName = libraryFileName(library, currentOsName());
		if (fileName == null) {
			return null;
		}
		try {
			return SignLink.method1748(fileName, CACHE_ID, CACHE_SUBDIRECTORY);
		} catch (Throwable ignored) {
			File directory = cacheDirectory();
			return directory == null ? null : new File(directory, fileName);
		}
	}

	private static String currentOsName() {
		String osName = SignLink.aString25;
		return osName == null ? System.getProperty("os.name", "") : osName;
	}

	private static File cacheDirectory() {
		if (cacheDirectory != null) {
			return cacheDirectory;
		}
		String home = System.getProperty("user.home");
		File base = home == null || home.length() == 0
				? new File(System.getProperty("java.io.tmpdir", "."))
				: new File(home);
		File directory = new File(base, ".jagex_cache_" + CACHE_ID + File.separator + CACHE_SUBDIRECTORY);
		if (directory.isDirectory() || directory.mkdirs()) {
			cacheDirectory = directory;
			return directory;
		}
		File fallback = new File(new File(System.getProperty("java.io.tmpdir", ".")),
				".jagex_cache_" + CACHE_ID + File.separator + CACHE_SUBDIRECTORY);
		if (fallback.isDirectory() || fallback.mkdirs()) {
			cacheDirectory = fallback;
			return fallback;
		}
		return null;
	}

	/**
	 * A real native is much larger than the one-byte file SignLink's probe
	 * leaves behind, and starts with the platform's executable header.
	 */
	static boolean isNativeFile(File file) {
		if (file == null || !file.isFile() || file.length() < 64L) {
			return false;
		}
		FileInputStream in = null;
		try {
			in = new FileInputStream(file);
			byte[] header = new byte[4];
			return in.read(header) == 4 && isNativeMagic(header);
		} catch (Throwable ignored) {
			return false;
		} finally {
			close(in);
		}
	}

	static boolean isNativeBinary(byte[] data) {
		return data != null && data.length >= 64 && isNativeMagic(data);
	}

	private static boolean isNativeMagic(byte[] data) {
		if (data.length < 4) {
			return false;
		}
		int b0 = data[0] & 0xFF;
		int b1 = data[1] & 0xFF;
		int b2 = data[2] & 0xFF;
		int b3 = data[3] & 0xFF;
		if (b0 == 'M' && b1 == 'Z') {
			return true;
		}
		if (b0 == 0x7F && b1 == 'E' && b2 == 'L' && b3 == 'F') {
			return true;
		}
		// Mach-O and universal binaries, both byte orders.
		return (b0 == 0xCA && b1 == 0xFE && b2 == 0xBA && b3 == 0xBE)
				|| (b0 == 0xBE && b1 == 0xBA && b2 == 0xFE && b3 == 0xCA)
				|| (b0 == 0xFE && b1 == 0xED && b2 == 0xFA && b3 == 0xCE)
				|| (b0 == 0xCE && b1 == 0xFA && b2 == 0xED && b3 == 0xFE)
				|| (b0 == 0xFE && b1 == 0xED && b2 == 0xFA && b3 == 0xCF)
				|| (b0 == 0xCF && b1 == 0xFA && b2 == 0xED && b3 == 0xFE);
	}

	private static boolean sameContent(File file, byte[] data) {
		if (!file.isFile() || file.length() != data.length) {
			return false;
		}
		FileInputStream in = null;
		try {
			in = new FileInputStream(file);
			byte[] buffer = new byte[8192];
			int offset = 0;
			int read;
			while ((read = in.read(buffer)) != -1) {
				for (int i = 0; i < read; i++) {
					if (buffer[i] != data[offset + i]) {
						return false;
					}
				}
				offset += read;
			}
			return offset == data.length;
		} catch (Throwable ignored) {
			return false;
		} finally {
			close(in);
		}
	}

	/**
	 * Writes the library only when it changed: Windows locks a DLL once it is
	 * loaded, so replacing an identical copy would fail for no reason.
	 */
	private static boolean write(File file, byte[] data) {
		FileOutputStream out = null;
		try {
			out = new FileOutputStream(file);
			out.write(data);
			return true;
		} catch (Throwable ignored) {
			return false;
		} finally {
			close(out);
		}
	}

	private static void close(Closeable closeable) {
		if (closeable != null) {
			try {
				closeable.close();
			} catch (IOException ignored) {
			}
		}
	}
}

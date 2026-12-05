package com.jagex.game.runetek5.graphics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class NativeLibrariesTest {

	@Test
	void choosesWindowsX64Path() {
		assertEquals("windows/x86_64/jaclib.dll", NativeLibraries.nativePath("jaclib", "Windows 10", "amd64"));
	}

	@Test
	void choosesWindowsX86Path() {
		assertEquals("windows/x86/jaclib.dll", NativeLibraries.nativePath("jaclib", "Windows 7", "x86"));
	}

	@Test
	void choosesLinuxPath() {
		assertEquals("linux/x86_64/libjaclib.so", NativeLibraries.nativePath("jaclib", "Linux", "x86_64"));
	}

	@Test
	void choosesMacUniversalPath() {
		assertEquals("macos/universal/libjaclib.jnilib", NativeLibraries.nativePath("jaclib", "Mac OS X", "aarch64"));
	}

	@Test
	void choosesMacPpcPath() {
		assertEquals("macos/ppc/libjaclib.jnilib", NativeLibraries.nativePath("jaclib", "Mac OS X", "ppc"));
	}

	@Test
	void jagglUsesTheSamePlatformDirectory() {
		assertEquals("windows/x86_64/jaggl.dll", NativeLibraries.nativePath("jaggl", "Windows 10", "amd64"));
	}

	@Test
	void unsupportedPlatformHasNoPath() {
		assertNull(NativeLibraries.nativePath("jaclib", "Plan 9", "amd64"));
	}

	@Test
	void rejectsSignLinkProbeFile(@TempDir Path directory) throws IOException {
		File file = directory.resolve("jaclib.dll").toFile();
		Files.write(file.toPath(), new byte[] { 0 });
		assertFalse(NativeLibraries.isNativeFile(file));
	}

	@Test
	void acceptsPeNative(@TempDir Path directory) throws IOException {
		File file = directory.resolve("jaclib.dll").toFile();
		byte[] data = new byte[64];
		data[0] = 'M';
		data[1] = 'Z';
		Files.write(file.toPath(), data);
		assertTrue(NativeLibraries.isNativeFile(file));
		assertTrue(NativeLibraries.isNativeBinary(data));
	}

	@Test
	void rejectsTruncatedOrRandomData(@TempDir Path directory) throws IOException {
		File file = directory.resolve("jaclib.dll").toFile();
		byte[] data = new byte[64];
		Files.write(file.toPath(), data);
		assertFalse(NativeLibraries.isNativeFile(file));
		assertFalse(NativeLibraries.isNativeBinary(new byte[] { 'M', 'Z' }));
	}
}

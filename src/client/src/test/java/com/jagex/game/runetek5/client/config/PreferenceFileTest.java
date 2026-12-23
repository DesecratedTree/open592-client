package com.jagex.game.runetek5.client.config;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class PreferenceFileTest {

	@TempDir
	File directory;

	@Test
	void malformedEscapeDiscardsEvenTheValidPrefix() throws IOException {
		Files.write(new File(directory, "test.properties").toPath(),
				"enabled=true\nbroken=\\uZZZZ".getBytes(StandardCharsets.US_ASCII));
		PreferenceFile file = new PreferenceFile("test.properties", "test", directory);
		assertTrue(file.read().isEmpty());
		assertFalse(file.readBoolean("enabled", false));
	}

	@Test
	void unavailableDirectoryKeepsSessionFallback() throws IOException {
		File blocked = new File(directory, "blocked");
		Files.createFile(blocked.toPath());
		PreferenceFile file = new PreferenceFile("test.properties", "test", blocked);
		file.write(new Properties());
		assertTrue(file.readBoolean("enabled", true));
		assertFalse(file.readBoolean("enabled", false));
	}
}

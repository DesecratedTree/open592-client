package com.jagex.game.runetek5.client.render.hd;

/**
 * Capabilities of the current OpenGL context, probed once when it becomes
 * current. The values are immutable and only used on the render thread.
 */
public final class HdCapabilities {

	public static final HdCapabilities NONE = new HdCapabilities(0, 0, false, false, false, false, false, false, false);

	private final int majorVersion;

	private final int minorVersion;

	private final boolean shaderObjects;

	private final boolean vertexShader;

	private final boolean fragmentShader;

	private final boolean framebufferObject;

	private final boolean depthTexture;

	private final boolean floatTexture;

	private final boolean cubeMap;

	public HdCapabilities(int majorVersion, int minorVersion, boolean shaderObjects, boolean vertexShader,
			boolean fragmentShader, boolean framebufferObject, boolean depthTexture, boolean floatTexture,
			boolean cubeMap) {
		this.majorVersion = majorVersion;
		this.minorVersion = minorVersion;
		this.shaderObjects = shaderObjects;
		this.vertexShader = vertexShader;
		this.fragmentShader = fragmentShader;
		this.framebufferObject = framebufferObject;
		this.depthTexture = depthTexture;
		this.floatTexture = floatTexture;
		this.cubeMap = cubeMap;
	}

	/**
	 * Parses the leading {@code major.minor} pair from a GL_VERSION string.
	 * Returns {@code {0, 0}} when the string is missing or malformed.
	 */
	public static int[] parseVersion(String version) {
		if (version == null) {
			return new int[] {0, 0};
		}
		int end = 0;
		while (end < version.length() && Character.isDigit(version.charAt(end))) {
			end++;
		}
		if (end == 0) {
			return new int[] {0, 0};
		}
		int major = parseInt(version, 0, end);
		int minor = 0;
		if (end < version.length() && version.charAt(end) == '.') {
			int minorStart = end + 1;
			int minorEnd = minorStart;
			while (minorEnd < version.length() && Character.isDigit(version.charAt(minorEnd))) {
				minorEnd++;
			}
			if (minorEnd > minorStart) {
				minor = parseInt(version, minorStart, minorEnd);
			}
		}
		return new int[] {major, minor};
	}

	private static int parseInt(String value, int start, int end) {
		int result = 0;
		for (int index = start; index < end; index++) {
			result = result * 10 + (value.charAt(index) - '0');
		}
		return result;
	}

	public static boolean hasExtension(String extensions, String name) {
		if (extensions == null || name == null || name.length() == 0) {
			return false;
		}
		int index = 0;
		while (index < extensions.length()) {
			int space = extensions.indexOf(' ', index);
			int end = space < 0 ? extensions.length() : space;
			if (end - index == name.length() && extensions.regionMatches(index, name, 0, name.length())) {
				return true;
			}
			index = end + 1;
		}
		return false;
	}

	public int getMajorVersion() {
		return this.majorVersion;
	}

	public int getMinorVersion() {
		return this.minorVersion;
	}

	public boolean isShaderObjects() {
		return this.shaderObjects;
	}

	public boolean isVertexShader() {
		return this.vertexShader;
	}

	public boolean isFragmentShader() {
		return this.fragmentShader;
	}

	public boolean isFramebufferObject() {
		return this.framebufferObject;
	}

	public boolean isDepthTexture() {
		return this.depthTexture;
	}

	public boolean isFloatTexture() {
		return this.floatTexture;
	}

	public boolean isCubeMap() {
		return this.cubeMap;
	}

	/** True when a GLSL 1.20-compatible program can be compiled and linked. */
	public boolean supportsGpuShaders() {
		return this.shaderObjects && this.vertexShader && this.fragmentShader;
	}

	/** Per-effect capability gate; unsupported effects stay on the native path. */
	public boolean supports(HdFeature feature) {
		if (feature == null) {
			return false;
		}
		switch (feature) {
			case TERRAIN:
				return this.supportsGpuShaders();
			case MODELS:
				return this.supportsGpuShaders();
			case WATER:
				return this.supportsGpuShaders();
			case SHADOWS:
				return this.supportsGpuShaders() && this.framebufferObject && this.depthTexture;
			case LIGHTS:
				return this.supportsGpuShaders();
			default:
				return false;
		}
	}

	@Override
	public String toString() {
		return "HdCapabilities{gl=" + this.majorVersion + "." + this.minorVersion
				+ ", shaders=" + this.supportsGpuShaders()
				+ ", fbo=" + this.framebufferObject
				+ ", depthTex=" + this.depthTexture
				+ ", floatTex=" + this.floatTexture
				+ ", cubeMap=" + this.cubeMap + "}";
	}
}

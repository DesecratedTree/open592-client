package com.jagex.game.runetek5.cache.node;

import com.jagex.game.runetek5.cache.node.lru.CacheableNode;
import org.openrs2.deob.annotation.OriginalMember;

/** The cache shares the supplied payload with its caller. */
public class ByteArrayNode extends CacheableNode {
	@OriginalMember(owner = "client!mb", name = "F", descriptor = "[B")
	public final byte[] aByteArray57;

	public ByteArrayNode(byte[] bytes) {
		this.aByteArray57 = bytes;
	}

	public final byte[] bytes() {
		return aByteArray57;
	}
}

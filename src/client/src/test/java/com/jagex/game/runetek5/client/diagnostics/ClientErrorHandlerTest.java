package com.jagex.game.runetek5.client.diagnostics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientErrorHandlerTest {

	@Test
	void onlyNativeAllocationErrorsAreRecoverable() {
		assertTrue(ClientErrorHandler.nativeAllocationFailure("native allocation failed"));
		assertFalse(ClientErrorHandler.nativeAllocationFailure(null));
		assertFalse(ClientErrorHandler.nativeAllocationFailure("not native"));
		OutOfMemoryError heap = new OutOfMemoryError("Java heap space");
		assertSame(heap, assertThrows(OutOfMemoryError.class,
				() -> ClientErrorHandler.recover(heap, () -> fail("Unexpected diagnostic allocation"))));
	}
}

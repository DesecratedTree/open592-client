package com.jagex.game.runetek5.client.cycle;

import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.EnvironmentContext;
import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.client.frame.FramePresentation;
import com.jagex.game.runetek5.client.input.ClientInput;
import com.jagex.game.runetek5.client.login.LoginController;
import com.jagex.game.runetek5.client.network.NetworkStatistics;
import com.jagex.game.runetek5.config.material.texture.TextureType;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.sequence.SeqTypeList;
import com.jagex.game.runetek5.deob.Class136;
import com.jagex.game.runetek5.deob.Class174;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlVboArrayBuffer;
import java.util.GregorianCalendar;

/** One game tick. The shell owns pacing and FramePresentation owns camera movement. */
public final class ClientTick {

	private final Runnable pollJs5;
	private final Runnable load;
	private final Runnable login;

	public ClientTick(Runnable pollJs5, Runnable load, Runnable login) {
		this.pollJs5 = pollJs5;
		this.load = load;
		this.login = login;
	}

	public void run() {
		if (GameState.current() == GameState.FATAL_ERROR) {
			return;
		}
		Shadow.anInt5323++;
		if (Shadow.anInt5323 % 1000 == 1) {
			GregorianCalendar calendar = new GregorianCalendar();
			ParticleList.anInt4519 = calendar.get(11) * 600 + calendar.get(12) * 10 + calendar.get(13) / 6;
			MusicPatch.aRandom1.setSeed((long) ParticleList.anInt4519);
		}
		NetworkStatistics.sample(Shadow.anInt5323);
		pollJs5.run();
		if (Class64_Sub1.aClass159_1 != null) {
			Class64_Sub1.aClass159_1.method3819();
		}
		Class136.method3438();
		ClientInput.pollDevices();

		if (MonoStereoData.aClass19_16 != null) {
			MonoStereoData.aClass19_16.tick((int) Class168.now());
		}
		EnvironmentContext.method4605();
		ClientInput.dispatchEvents();
		advanceState();
		SeqTypeList.method1400(MonoStereoData.aClass19_16);
		Component.aClass183_47.method4136();
	}

	private void advanceState() {
		if (GameState.loading(GameState.current())) {
			load.run();
			GlVboArrayBuffer.method3660();
		} else if (GameState.loadingRegion(GameState.current())) {
			TextureType.method3275();
		}
		// Region completion may enter the login screen or world during this same tick.
		switch (GameState.current()) {
			case GameState.LOGIN_SCREEN:
				login.run();
				break;
			case GameState.LOGGED_IN:
				Class174.method4042();
				break;
			case GameState.RECONNECTING:
				LoginController.reconnect();
				break;
		}
	}
}

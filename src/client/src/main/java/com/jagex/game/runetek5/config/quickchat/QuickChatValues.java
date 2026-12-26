package com.jagex.game.runetek5.config.quickchat;
import com.jagex.game.runetek5.graphics.shader.Class267;

import com.jagex.game.runetek5.client.loading.loader.Js5GroupLoader;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpConstant;
import com.jagex.game.runetek5.deob.Class223;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub15;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub26;
import com.jagex.game.runetek5.entity.grounditem.ObjStackEntity;
import com.jagex.game.runetek5.deob.QuickChatValueType;
import com.jagex.game.runetek5.deob.Static340;
import com.jagex.game.runetek5.graphics.texture.TextureCombinerOp;
import com.jagex.game.runetek5.graphics.sprite.SpriteDrawQueue;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlElementsArrayBuffer;
import com.jagex.game.runetek5.toolkit.opengl.effect.BreakingWaterEffect;
import com.jagex.game.runetek5.tools.Isaac;
import com.jagex.game.runetek5.vardomain.PlayerVarDomain;

/** Wire IDs are sparse. Rebuild the original order on demand to avoid static initialization cycles. */
public final class QuickChatValues {
	private QuickChatValues() {
	}

	public static QuickChatValueType[] all() {
		return new QuickChatValueType[] {
				GlElementsArrayBuffer.aClass98_13,
				Class267.aClass98_18,
				BreakingWaterEffect.aClass98_4,
				PlayerVarDomain.aClass98_7,
				TextureCombinerOp.aClass98_11,
				SpriteDrawQueue.OPPLAYER8,
				Isaac.aClass98_5,
				Class4_Sub6_Sub15.aClass98_8,
				Static340.aClass98_15,
				ObjStackEntity.aClass98_3,
				Class223.aClass98_17,
				Class4_Sub6_Sub26.aClass98_12,
				Js5GroupLoader.aClass98_14,
				TextureOpConstant.aClass98_10
		};
	}

	public static QuickChatValueType find(int id) {
		for (QuickChatValueType type : all()) {
			if (type.anInt3060 == id) {
				return type;
			}
		}
		return null;
	}
}

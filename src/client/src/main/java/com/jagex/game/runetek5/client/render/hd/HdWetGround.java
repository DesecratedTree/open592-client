package com.jagex.game.runetek5.client.render.hd;

/** Fraction of diffuse colour lost and extra specular strength at full rain. */
enum HdWetGround {
	DRY(0, 0), GRASS(0.10f, 0.015f), DIRT(0.26f, 0.06f),
	PATH(0.20f, 0.17f), STONE(0.17f, 0.32f);

	final float darkening, sheen;

	HdWetGround(float darkening, float sheen) {
		this.darkening = darkening;
		this.sheen = sheen;
	}

	// Paving pools first. Porous dirt needs heavier rain before it holds water.
	float pooling(float rain) {
		float onset;
		switch (this) {
		case STONE: onset = 0.25f; break;
		case PATH: onset = 0.35f; break;
		case DIRT: onset = 0.55f; break;
		default: return 0;
		}
		return Math.max(0, Math.min(1, (rain - onset) / (1 - onset)));
	}

	static HdWetGround material(int id) {
		if (HdTerrainMaterial.isGrass(id)) return GRASS;
		if (HdTerrainMaterial.isDirt(id)) return DIRT;
		switch (HdMaterialMap.classify(id)) {
		case STONE: return STONE;
		case PATH: return PATH;
		case GRASS: return GRASS;
		default: return DRY;
		}
	}
}

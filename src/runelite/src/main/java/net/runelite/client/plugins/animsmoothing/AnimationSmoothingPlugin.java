/*
 * Copyright (c) 2018, Adam <Adam@sigterm.info>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package net.runelite.client.plugins.animsmoothing;

import com.GameClient;
import javax.inject.Inject;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

/**
 * Port of RuneLite's upstream Animation Smoothing plugin. The plugin starts
 * disabled; enabling it installs the interpolation filter, and stopping it
 * clears the filter. The 592 port has no generated AnimationID class, so the
 * excluded ids use the numeric values of the upstream constants, named in
 * the comments.
 */
@PluginDescriptor(
	name = "Animation Smoothing",
	description = "Show smoother player, NPC, and object animations",
	tags = {"npcs", "objects", "players"},
	enabledByDefault = false
)
public class AnimationSmoothingPlugin extends Plugin
{
	@Inject
	private GameClient client;

	@Override
	protected void startUp() throws Exception
	{
		update();
	}

	@Override
	protected void shutDown() throws Exception
	{
		client.setAnimationInterpolationFilter(null);
	}

	private void update()
	{
		client.setAnimationInterpolationFilter(AnimationSmoothingPlugin::isAnimationInterpolatable);
	}

	private static boolean isAnimationInterpolatable(int animId)
	{
		switch (animId)
		{
			case 6566: // DOG_UPDATE_JACKAL_DEFEND

			case 8266: // WYRM_WALK
			case 8267: // WYRM_READY
			case 8270: // WYRM_ATTACK_MELEE
			case 8271: // WYRM_ATTACK_MAGIC

			case 4652: // GIANT_UPDATE_BASIC_ATTACK

			case 5530: // GHOST_UPDATE_NORMAL_READY
			case 5531: // GHOST_UPDATE_NORMAL_WALK

			case 5583: // ZOMBIE_UPDATE_SIGN_WALK

			case 6818: // DUCK_REWORK_UNDERWATER_READY_AND_EXTRA

			case 244: // WILD_CAVE_CHAINMACE_READY

			case 1051: // ELEMENTAL_WHEEL_SPIN
			case 5857: // BRAIN_MILL_SAIL_ROTATE
			case 6495: // FAI_VARROCK_MILLSAIL
			case 7898: // DS2_LITHKREN_GENERATOR_WHEEL
			case 9450: // WATERWHEEL_CHUTE

			case 8977: // HUMAN_SPELLCAST_DEMONBANE

			case 367: // POH_NEXUS

			case 3558: // BURGH_BUCKET_DRIP

			case 4519: // KEYKEEPER

			case 9493: // TOA_SOT_CAST_B
			case 15305: // TOA_SOT_CAST_B_FEMALE

			case 8499: // BASILISK_KNIGHT_MELEE

			case 11291: // WGS_HEROIC_CLIMB_SUCCESS_TWO
				return false;

			default:
				return true;
		}
	}
}

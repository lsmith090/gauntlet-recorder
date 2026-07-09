package com.gauntletrecorder;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/**
 * Launches a developer-mode RuneLite client with this plugin sideloaded.
 * Run it with `./gradlew run`.
 */
public class GauntletRecorderTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(GauntletRecorderPlugin.class);
		RuneLite.main(args);
	}
}

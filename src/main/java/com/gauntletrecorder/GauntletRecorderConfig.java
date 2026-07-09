package com.gauntletrecorder;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("gauntletrecorder")
public interface GauntletRecorderConfig extends Config
{
	@ConfigItem(
		keyName = "chatConfirm",
		name = "Chat confirmation on login",
		description = "Print a chat line on login confirming the recorder is active and where it writes"
	)
	default boolean chatConfirm()
	{
		return true;
	}
}

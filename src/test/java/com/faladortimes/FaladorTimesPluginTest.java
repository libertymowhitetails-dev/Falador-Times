package com.faladortimes;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class FaladorTimesPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(FaladorTimesPlugin.class);
		RuneLite.main(args);
	}
}
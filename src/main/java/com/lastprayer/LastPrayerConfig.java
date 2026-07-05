package com.lastprayer;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("lastprayer")
public interface LastPrayerConfig extends Config
{
	@ConfigItem(
		keyName = "indicatorStyle",
		name = "Indicator style",
		description = "How the last used protection prayer is marked in the prayer book",
		position = 1
	)
	default LastPrayerIndicatorStyle indicatorStyle()
	{
		return LastPrayerIndicatorStyle.OUTLINE;
	}

	@Alpha
	@ConfigItem(
		keyName = "highlightColor",
		name = "Indicator color",
		description = "Color of the indicator on the last used protection prayer",
		position = 2
	)
	default Color highlightColor()
	{
		return Color.CYAN;
	}

	@Range(min = 1, max = 5)
	@ConfigItem(
		keyName = "borderWidth",
		name = "Line width",
		description = "Thickness of the indicator lines in pixels (outline, underline, and corners styles)",
		position = 3
	)
	default int borderWidth()
	{
		return 2;
	}

	@Range(min = 0, max = 60)
	@ConfigItem(
		keyName = "timeoutSeconds",
		name = "Timeout (seconds)",
		description = "Hides the indicator after this many seconds of no prayer activity. 0 = never timeout.",
		position = 4
	)
	default int timeoutSeconds()
	{
		return 0;
	}
}

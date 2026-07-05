package com.lastprayer;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum LastPrayerIndicatorStyle
{
	OUTLINE("Outline"),
	UNDERLINE("Underline"),
	CORNERS("Corners"),
	FILL("Fill"),
	DOT("Dot"),
	ARROW("Arrow");

	private final String name;

	@Override
	public String toString()
	{
		return name;
	}
}

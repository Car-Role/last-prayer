package com.lastprayer;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Prayer;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "Last Prayer",
	description = "Marks the protection prayer you last had active in the prayer book",
	tags = {"prayer", "protect", "overhead", "protection", "highlight"}
)
public class LastPrayerPlugin extends Plugin
{
	static final Prayer[] TRACKED_PRAYERS =
	{
		Prayer.PROTECT_FROM_MELEE,
		Prayer.PROTECT_FROM_MISSILES,
		Prayer.PROTECT_FROM_MAGIC
	};

	@Inject
	private Client client;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private LastPrayerOverlay overlay;

	@Getter
	private Prayer lastPrayer;

	// prayer active at the most recent tick; used to gate the overlay so a
	// one-frame gap during a prayer switch never flashes the indicator
	@Getter
	private Prayer lastTickActiveProtectionPrayer;

	// game tick when the protection prayer was last deactivated; -1 while a
	// prayer is active or none has been deactivated yet
	@Getter
	private int deactivateTick = -1;

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		lastPrayer = null;
		lastTickActiveProtectionPrayer = null;
		deactivateTick = -1;
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		// sample at tick boundaries so a prayer flicked on and off within a
		// single tick (which has no effect in game) is not recorded
		Prayer active = getActiveProtectionPrayer();
		lastTickActiveProtectionPrayer = active;
		if (active != null)
		{
			if (active != lastPrayer)
			{
				lastPrayer = active;
				log.debug("Last protection prayer is now: {}", active);
			}
			deactivateTick = -1;
		}
		else if (lastPrayer != null && deactivateTick == -1)
		{
			deactivateTick = client.getTickCount();
			log.debug("Protection prayer deactivated at tick {}", deactivateTick);
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN)
		{
			lastPrayer = null;
			lastTickActiveProtectionPrayer = null;
			deactivateTick = -1;
		}
	}

	private Prayer getActiveProtectionPrayer()
	{
		for (Prayer prayer : TRACKED_PRAYERS)
		{
			if (client.getVarbitValue(prayer.getVarbit()) != 0)
			{
				return prayer;
			}
		}
		return null;
	}

	@Provides
	LastPrayerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(LastPrayerConfig.class);
	}
}

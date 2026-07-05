package com.lastprayer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.EnumMap;
import java.util.Map;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Prayer;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

@Slf4j
class LastPrayerOverlay extends Overlay
{
	private static final Map<Prayer, String> PRAYER_NAMES = new EnumMap<>(Prayer.class);

	static
	{
		PRAYER_NAMES.put(Prayer.PROTECT_FROM_MELEE, "Protect from Melee");
		PRAYER_NAMES.put(Prayer.PROTECT_FROM_MISSILES, "Protect from Missiles");
		PRAYER_NAMES.put(Prayer.PROTECT_FROM_MAGIC, "Protect from Magic");
	}

	private static final int[] PRAYER_COMPONENTS =
	{
		InterfaceID.Prayerbook.PRAYER1,
		InterfaceID.Prayerbook.PRAYER2,
		InterfaceID.Prayerbook.PRAYER3,
		InterfaceID.Prayerbook.PRAYER4,
		InterfaceID.Prayerbook.PRAYER5,
		InterfaceID.Prayerbook.PRAYER6,
		InterfaceID.Prayerbook.PRAYER7,
		InterfaceID.Prayerbook.PRAYER8,
		InterfaceID.Prayerbook.PRAYER9,
		InterfaceID.Prayerbook.PRAYER10,
		InterfaceID.Prayerbook.PRAYER11,
		InterfaceID.Prayerbook.PRAYER12,
		InterfaceID.Prayerbook.PRAYER13,
		InterfaceID.Prayerbook.PRAYER14,
		InterfaceID.Prayerbook.PRAYER15,
		InterfaceID.Prayerbook.PRAYER16,
		InterfaceID.Prayerbook.PRAYER17,
		InterfaceID.Prayerbook.PRAYER18,
		InterfaceID.Prayerbook.PRAYER19,
		InterfaceID.Prayerbook.PRAYER20,
		InterfaceID.Prayerbook.PRAYER21,
		InterfaceID.Prayerbook.PRAYER22,
		InterfaceID.Prayerbook.PRAYER23,
		InterfaceID.Prayerbook.PRAYER24,
		InterfaceID.Prayerbook.PRAYER25,
		InterfaceID.Prayerbook.PRAYER26,
		InterfaceID.Prayerbook.PRAYER27,
		InterfaceID.Prayerbook.PRAYER28,
		InterfaceID.Prayerbook.PRAYER29,
		InterfaceID.Prayerbook.PRAYER30
	};

	private final Client client;
	private final LastPrayerPlugin plugin;
	private final LastPrayerConfig config;

	private final Map<Prayer, Integer> componentCache = new EnumMap<>(Prayer.class);

	private String lastDebugState;

	@Inject
	LastPrayerOverlay(Client client, LastPrayerPlugin plugin, LastPrayerConfig config)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Prayer lastPrayer = plugin.getLastPrayer();
		if (lastPrayer == null)
		{
			debugState("no last prayer recorded yet");
			return null;
		}

		// only the standard prayer book has the tracked protection prayers
		if (client.getVarbitValue(VarbitID.PRAYERBOOK) != 0)
		{
			debugState("non-standard prayer book active");
			return null;
		}

		// gate on tick-sampled state, not live varbits, so a one-frame gap
		// during a prayer switch (A off, B not yet on) never flashes the indicator
		if (plugin.getLastTickActiveProtectionPrayer() != null)
		{
			debugState("a protection prayer was active at the last tick");
			return null;
		}

		int timeoutSeconds = config.timeoutSeconds();
		if (timeoutSeconds > 0 && plugin.getDeactivateTick() != -1)
		{
			double elapsedSeconds = (client.getTickCount() - plugin.getDeactivateTick()) * 0.6;
			if (elapsedSeconds >= timeoutSeconds)
			{
				debugState("indicator timed out after " + elapsedSeconds + "s");
				return null;
			}
		}

		Widget prayerWidget = findPrayerWidget(lastPrayer);
		if (prayerWidget == null)
		{
			debugState("widget for " + lastPrayer + " not found");
			return null;
		}

		if (prayerWidget.isHidden())
		{
			debugState("widget for " + lastPrayer + " is hidden");
			return null;
		}

		Rectangle bounds = prayerWidget.getBounds();
		debugState("drawing indicator for " + lastPrayer + " at " + bounds);
		drawIndicator(graphics, bounds);
		return null;
	}

	private void drawIndicator(Graphics2D graphics, Rectangle bounds)
	{
		int lineWidth = config.borderWidth();
		graphics.setColor(config.highlightColor());
		graphics.setStroke(new BasicStroke(lineWidth));

		switch (config.indicatorStyle())
		{
			case OUTLINE:
				graphics.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);
				break;
			case UNDERLINE:
			{
				int y = bounds.y + bounds.height + 1;
				graphics.drawLine(bounds.x + 2, y, bounds.x + bounds.width - 2, y);
				break;
			}
			case CORNERS:
			{
				int len = bounds.width / 4;
				int x1 = bounds.x;
				int y1 = bounds.y;
				int x2 = bounds.x + bounds.width;
				int y2 = bounds.y + bounds.height;
				// top-left
				graphics.drawLine(x1, y1, x1 + len, y1);
				graphics.drawLine(x1, y1, x1, y1 + len);
				// top-right
				graphics.drawLine(x2 - len, y1, x2, y1);
				graphics.drawLine(x2, y1, x2, y1 + len);
				// bottom-left
				graphics.drawLine(x1, y2 - len, x1, y2);
				graphics.drawLine(x1, y2, x1 + len, y2);
				// bottom-right
				graphics.drawLine(x2, y2 - len, x2, y2);
				graphics.drawLine(x2 - len, y2, x2, y2);
				break;
			}
			case FILL:
			{
				Color color = config.highlightColor();
				if (color.getAlpha() == 255)
				{
					// keep the prayer icon visible under a fully opaque color
					color = new Color(color.getRed(), color.getGreen(), color.getBlue(), 100);
				}
				graphics.setColor(color);
				graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
				break;
			}
			case DOT:
			{
				int diameter = 6;
				int x = bounds.x + bounds.width - diameter - 1;
				int y = bounds.y + bounds.height - diameter - 1;
				graphics.fillOval(x, y, diameter, diameter);
				break;
			}
			case ARROW:
			{
				int size = 5;
				int cx = bounds.x + bounds.width / 2;
				int top = bounds.y + 1;
				graphics.fillPolygon(
					new int[]{cx - size, cx + size, cx},
					new int[]{top, top, top + size},
					3);
				break;
			}
		}
	}

	private Widget findPrayerWidget(Prayer prayer)
	{
		String prayerName = PRAYER_NAMES.get(prayer);

		// prayers can be reordered and filtered, so validate the cached
		// component still holds this prayer before using it
		Integer cached = componentCache.get(prayer);
		if (cached != null)
		{
			Widget widget = client.getWidget(cached);
			if (widget != null && widget.getName().contains(prayerName))
			{
				return widget;
			}
			componentCache.remove(prayer);
		}

		for (int componentId : PRAYER_COMPONENTS)
		{
			Widget widget = client.getWidget(componentId);
			if (widget != null && widget.getName().contains(prayerName))
			{
				componentCache.put(prayer, componentId);
				log.debug("Resolved {} to component {}", prayer, componentId);
				return widget;
			}
		}

		return null;
	}

	private void debugState(String state)
	{
		if (!state.equals(lastDebugState))
		{
			lastDebugState = state;
			log.debug("Overlay state: {}", state);
		}
	}
}

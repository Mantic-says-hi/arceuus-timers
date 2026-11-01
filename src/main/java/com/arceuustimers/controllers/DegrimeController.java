package com.arceuustimers.controllers;

import com.arceuustimers.ArceuusTimersPlugin;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;

import java.util.Objects;

public class DegrimeController extends SpellController {
	private static final int LOCK_IN_TICKS = 5;
	//Shows 3 on the lock in tick, landing on 0 with the full cast countdown
	private static final double LOCKED_IN_TIME_LEFT = 2.45;

	private final Client client;
	private int castTick;
	private WorldPoint castLocation;
	private boolean lockedIn;

	public DegrimeController(String fileName, double cooldown, String tooltip, InfoBoxManager manager, ArceuusTimersPlugin plugin, Client client) {
		super(fileName, cooldown, tooltip, manager, plugin);
		this.client = client;
	}

	public void windUp() {
		shutdown();
		castTick = client.getTickCount();
		castLocation = localLocation();
		lockedIn = false;
		createBox();
	}

	public void lockIn() {
		lockedIn = true;
		if (!active) createBox();
		box.setTimeLeft(LOCKED_IN_TIME_LEFT);
	}

	public void interrupt() {
		if (!lockedIn) shutdown();
	}

	@Override
	public void updateTime() {
		//The wind up can be cancelled without an animation change, so drop the box if the player moved or it never locked in
		if (active && !lockedIn && (client.getTickCount() > castTick + LOCK_IN_TICKS || !Objects.equals(localLocation(), castLocation))) {
			removeBox();
			return;
		}
		super.updateTime();
	}

	private WorldPoint localLocation() {
		Player local = client.getLocalPlayer();
		return local == null ? null : local.getWorldLocation();
	}
}

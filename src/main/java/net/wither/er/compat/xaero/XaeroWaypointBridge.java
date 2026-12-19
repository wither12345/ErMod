package net.wither.er.compat.xaero;

import net.mcreator.er.ErMod;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.module.MinimapSession;
import xaero.hud.minimap.waypoint.WaypointColor;
import xaero.hud.minimap.waypoint.WaypointPurpose;
import xaero.hud.minimap.waypoint.set.WaypointSet;
import xaero.hud.minimap.world.MinimapWorld;
import xaero.hud.minimap.world.state.MinimapWorldStateUpdater;

import java.io.IOException;
import java.util.Locale;

public final class XaeroWaypointBridge {
	private static final String TELEPORT_NAME_KEY = "block.er.teleport_waypoint";
	private static final String STATUE_NAME_KEY = "block.er.statueof_the_seven";
	private static boolean linkErrorLogged;

	private XaeroWaypointBridge() {
	}

	public static void logLinkError(LinkageError e) {
		if (!linkErrorLogged) {
			linkErrorLogged = true;
			ErMod.LOGGER.warn("Xaero's Minimap is installed but its waypoint API could not be loaded; Ley Line Map waypoints are disabled.", e);
		}
	}

	public static void addWaypoint(BlockPos pos, int type) {
		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
		MinimapSession session = BuiltInHudModules.MINIMAP.getCurrentSession();
		if (session == null)
			return;
		MinimapWorldStateUpdater updater = session.getWorldStateUpdater();
		if (updater != null)
			updater.update();
		MinimapWorld world = session.getWorldManager().getCurrentWorld();
		if (world == null)
			return;
		WaypointSet set = world.getCurrentWaypointSet();
		if (set == null)
			return;

		double division = session.getDimensionHelper().getDimensionDivision(world);
		int scaledX = Mth.floor((double) x * division);
		int scaledZ = Mth.floor((double) z * division);
		for (Waypoint existing : set.getWaypoints()) {
			if (existing.getX() == scaledX && existing.getY() == y && existing.getZ() == scaledZ)
				return;
		}

		boolean statue = type == 2;
		String name = I18n.get(statue ? STATUE_NAME_KEY : TELEPORT_NAME_KEY);
		String symbol = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT);
		Waypoint waypoint = new Waypoint(scaledX, y, scaledZ, name, symbol,
				statue ? WaypointColor.GOLD : WaypointColor.AQUA, WaypointPurpose.NORMAL);
		set.add(waypoint);
		try {
			session.getWorldManagerIO().saveWorld(world);
		} catch (IOException e) {
			ErMod.LOGGER.warn("Failed to save Xaero waypoint for Ley Line Map", e);
		}
	}
}

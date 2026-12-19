package net.wither.er.item.data;

import java.util.List;

public interface IMapItemSavedData {
    List<MapWaypoint> er$getWayPoints();

    void er$addWayPoint(MapWaypoint waypoint);

}
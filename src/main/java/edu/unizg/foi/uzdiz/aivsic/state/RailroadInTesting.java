package edu.unizg.foi.uzdiz.aivsic.state;

import edu.unizg.foi.uzdiz.aivsic.RailroadTransportationCompany;
import edu.unizg.foi.uzdiz.aivsic.composite.StationLeaf;

public class RailroadInTesting implements RailroadState {
    RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
    String name;

    @Override
    public boolean changeStateToTest(StationLeaf station, boolean isDirectionN) {
        return false;
    }

    @Override
    public boolean changeStateToActive(StationLeaf station, boolean isDirectionN) {
        int index = company.railroadMap.get(station.getRailroadMark()).indexOf(station);
        if (isDirectionN) {
            company.railroadMap.get(station.getRailroadMark()).get(index).setRailroadStatus(new RailroadActive());
        } else {
            company.railroadMap.get(station.getRailroadMark()).get(index).setRailroadStatusO(new RailroadActive());
        }
        return true;
    }


    @Override
    public boolean changeStateToClosed(StationLeaf station, boolean isDirectionN) {
        int index = company.railroadMap.get(station.getRailroadMark()).indexOf(station);
        if (isDirectionN) {
            company.railroadMap.get(station.getRailroadMark()).get(index).setRailroadStatus(new RailroadClosed());
        } else {
            company.railroadMap.get(station.getRailroadMark()).get(index).setRailroadStatusO(new RailroadClosed());
        }
        return true;
    }

    @Override
    public boolean changeStateToFaulty(StationLeaf station, boolean isDirectionN) {
        int index = company.railroadMap.get(station.getRailroadMark()).indexOf(station);
        if (isDirectionN) {
            company.railroadMap.get(station.getRailroadMark()).get(index).setRailroadStatus(new RailroadFaulty());
        } else {
            company.railroadMap.get(station.getRailroadMark()).get(index).setRailroadStatusO(new RailroadFaulty());
        }
        return true;
    }
}

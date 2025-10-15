package edu.unizg.foi.uzdiz.aivsic.state;

import edu.unizg.foi.uzdiz.aivsic.composite.StationLeaf;

public interface RailroadState {
    boolean changeStateToTest(StationLeaf station, boolean isDirectionN);

    boolean changeStateToActive(StationLeaf station, boolean isDirectionN);

    boolean changeStateToClosed(StationLeaf station, boolean isDirectionN);

    boolean changeStateToFaulty(StationLeaf station, boolean isDirectionN);
}

package edu.unizg.foi.uzdiz.aivsic.composite;

import java.util.List;

public interface TrainScheduleComponent {
    void display();

    List<StationLeaf> getStations();
}

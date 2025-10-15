package edu.unizg.foi.uzdiz.aivsic.composite;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class StageComposite implements TrainScheduleComponent {
    private StationLeaf startStation;
    private StationLeaf endStation;
    private String railroad;
    private String direction;
    private LocalTime departureTime;
    private LocalTime rideTime;
    private String stageType;
    private String activeDays;
    private List<TrainScheduleComponent> stations = new ArrayList<>();

    public StageComposite(StationLeaf startStation, StationLeaf endStation, String railroad, String direction, LocalTime departureTime, LocalTime rideTime, String stageType, String activeDays) {
        this.startStation = startStation;
        this.endStation = endStation;
        this.railroad = railroad;
        this.direction = direction;
        this.departureTime = departureTime;
        this.rideTime = rideTime;
        this.stageType = stageType;
        this.activeDays = activeDays;
    }


    public StationLeaf getStartStation() {
        return startStation;
    }

    public void setStartStation(StationLeaf startStation) {
        this.startStation = startStation;
    }

    public String getStageType() {
        return stageType;
    }

    public void setStageType(String stageType) {
        this.stageType = stageType;
    }

    public StationLeaf getEndStation() {
        return endStation;
    }

    public void setEndStation(StationLeaf endStation) {
        this.endStation = endStation;
    }

    public String getRailroad() {
        return railroad;
    }

    public void setRailroad(String railroad) {
        this.railroad = railroad;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    public LocalTime getRideTime() {
        return rideTime;
    }

    public void setRideTime(LocalTime rideTime) {
        this.rideTime = rideTime;
    }

    public String getActiveDays() {
        return activeDays;
    }

    public void setActiveDays(String activeDays) {
        this.activeDays = activeDays;
    }

    public void addStation(TrainScheduleComponent station) {
        stations.add(station);
    }

    @Override
    public void display() {
        stations.forEach(TrainScheduleComponent::display);
    }

    @Override
    public List<StationLeaf> getStations() {
        List<StationLeaf> stationNames = new ArrayList<>();
        stations.forEach(station -> stationNames.addAll(station.getStations()));
        return stationNames;
    }
}

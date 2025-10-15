package edu.unizg.foi.uzdiz.aivsic.composite;

import edu.unizg.foi.uzdiz.aivsic.observer.TrainObserver;
import edu.unizg.foi.uzdiz.aivsic.observer.TrainObserverSubject;
import edu.unizg.foi.uzdiz.aivsic.state.RailroadState;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StationLeaf implements TrainScheduleComponent, TrainObserverSubject {
    public RailroadState railroadStatus;
    public RailroadState railroadStatusO;
    private String stationName;
    private String railroadMark;
    private String stationType;
    private Boolean stationStatus;
    private Boolean passengerAcceptance;
    private Boolean cargoAcceptance;
    private String railroadCategory;
    private Integer platformNumber;
    private String railroadType;
    private Integer trackNumber;
    private Double loadPerAxel;
    private Double loadPerLength;
    private Integer railroadLength;
    private Integer normalTime;
    private Integer fastTime;
    private Integer superFastTime;
    private List<TrainObserver> observers = new ArrayList<>();

    public StationLeaf(String stationName, String railroadMark, String stationType, Boolean stationStatus, Boolean passengerAcceptance, Boolean cargoAcceptance, String railroadCategory, Integer platformNumber, String railroadType, Integer trackNumber, Double loadPerAxel, Double loadPerLength, RailroadState railroadStatus, Integer railroadLength, Integer normalTime, Integer fastTime, Integer superFastTime) {
        this.stationName = stationName;
        this.railroadMark = railroadMark;
        this.stationType = stationType;
        this.stationStatus = stationStatus;
        this.passengerAcceptance = passengerAcceptance;
        this.cargoAcceptance = cargoAcceptance;
        this.railroadCategory = railroadCategory;
        this.platformNumber = platformNumber;
        this.railroadType = railroadType;
        this.trackNumber = trackNumber;
        this.loadPerAxel = loadPerAxel;
        this.loadPerLength = loadPerLength;
        this.railroadStatus = railroadStatus;
        this.railroadLength = railroadLength;
        this.normalTime = normalTime;
        this.fastTime = fastTime;
        this.superFastTime = superFastTime;
        this.railroadStatusO = railroadStatus;
    }

    public StationLeaf() {

    }

    public Integer getNormalTime() {
        return normalTime;
    }

    public void setNormalTime(Integer normalTime) {
        this.normalTime = normalTime;
    }

    public Integer getFastTime() {
        return fastTime;
    }

    public void setFastTime(Integer fastTime) {
        this.fastTime = fastTime;
    }

    public Integer getSuperFastTime() {
        return superFastTime;
    }

    public void setSuperFastTime(Integer superFastTime) {
        this.superFastTime = superFastTime;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public String getRailroadMark() {
        return railroadMark;
    }

    public void setRailroadMark(String railroadMark) {
        this.railroadMark = railroadMark;
    }

    public String getStationType() {
        return stationType;
    }

    public void setStationType(String stationType) {
        this.stationType = stationType;
    }

    public Boolean getStationStatus() {
        return stationStatus;
    }

    public void setStationStatus(Boolean stationStatus) {
        this.stationStatus = stationStatus;
    }

    public Boolean getPassengerAcceptance() {
        return passengerAcceptance;
    }

    public void setPassengerAcceptance(Boolean passengerAcceptance) {
        this.passengerAcceptance = passengerAcceptance;
    }

    public Boolean getCargoAcceptance() {
        return cargoAcceptance;
    }

    public void setCargoAcceptance(Boolean cargoAcceptance) {
        this.cargoAcceptance = cargoAcceptance;
    }

    public String getRailroadCategory() {
        return railroadCategory;
    }

    public void setRailroadCategory(String railroadCategory) {
        this.railroadCategory = railroadCategory;
    }

    public int getPlatformNumber() {
        return platformNumber;
    }

    public void setPlatformNumber(Integer platformNumber) {
        this.platformNumber = platformNumber;
    }

    public void setPlatformNumber(int platformNumber) {
        this.platformNumber = platformNumber;
    }

    public String getRailroadType() {
        return railroadType;
    }

    public void setRailroadType(String railroadType) {
        this.railroadType = railroadType;
    }

    public int getTrackNumber() {
        return trackNumber;
    }

    public void setTrackNumber(Integer trackNumber) {
        this.trackNumber = trackNumber;
    }

    public void setTrackNumber(int trackNumber) {
        this.trackNumber = trackNumber;
    }

    public Double getLoadPerAxel() {
        return loadPerAxel;
    }

    public void setLoadPerAxel(Double loadPerAxel) {
        this.loadPerAxel = loadPerAxel;
    }

    public Double getLoadPerLength() {
        return loadPerLength;
    }

    public void setLoadPerLength(Double loadPerLength) {
        this.loadPerLength = loadPerLength;
    }

    public RailroadState getRailroadStatus() {
        return railroadStatus;
    }

    public void setRailroadStatus(RailroadState railroadStatus) {
        this.railroadStatus = railroadStatus;
    }

    public RailroadState getRailroadStatusO() {
        return railroadStatusO;
    }

    public void setRailroadStatusO(RailroadState railroadStatusO) {
        this.railroadStatusO = railroadStatusO;
    }

    public int getRailroadLength() {
        return railroadLength;
    }

    public void setRailroadLength(Integer railroadLength) {
        this.railroadLength = railroadLength;
    }

    public void setRailroadLength(int railroadLength) {
        this.railroadLength = railroadLength;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StationLeaf station = (StationLeaf) o;
        return Objects.equals(stationName, station.stationName) &&
                Objects.equals(railroadMark, station.railroadMark) &&
                Objects.equals(stationType, station.stationType) &&
                Objects.equals(stationStatus, station.stationStatus) &&
                Objects.equals(passengerAcceptance, station.passengerAcceptance) &&
                Objects.equals(cargoAcceptance, station.cargoAcceptance) &&
                Objects.equals(railroadCategory, station.railroadCategory) &&
                Objects.equals(platformNumber, station.platformNumber) &&
                Objects.equals(railroadType, station.railroadType) &&
                Objects.equals(trackNumber, station.trackNumber) &&
                Objects.equals(loadPerAxel, station.loadPerAxel) &&
                Objects.equals(loadPerLength, station.loadPerLength) &&
                Objects.equals(railroadStatus, station.railroadStatus) &&
                Objects.equals(railroadLength, station.railroadLength);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stationName, railroadMark, stationType, stationStatus,
                passengerAcceptance, cargoAcceptance, railroadCategory, platformNumber,
                railroadType, trackNumber, loadPerAxel, loadPerLength, railroadStatus, railroadLength);
    }

    @Override
    public void display() {
        System.out.println("Station name: " + stationName);
    }

    @Override
    public List<StationLeaf> getStations() {
        return List.of(this);
    }

    @Override
    public void addObserver(TrainObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(TrainObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        for (TrainObserver observer : observers) {
            observer.update(message);
        }
    }

    public void trainArrival(String trainNumber) {
        notifyObservers("Dolazak vlaka " + trainNumber + " na stanicu " + stationName);
    }
}

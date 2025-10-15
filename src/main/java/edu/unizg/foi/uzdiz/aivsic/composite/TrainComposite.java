package edu.unizg.foi.uzdiz.aivsic.composite;

import edu.unizg.foi.uzdiz.aivsic.observer.TrainObserver;
import edu.unizg.foi.uzdiz.aivsic.observer.TrainObserverSubject;

import java.util.ArrayList;
import java.util.List;

public class TrainComposite implements TrainScheduleComponent, TrainObserverSubject {

    private String trainNumber;
    ;
    private String trainDirection;
    private List<StageComposite> stages = new ArrayList<>();
    private List<TrainObserver> observers = new ArrayList<>();

    public TrainComposite(String trainNumber, String trainType, String activeDays, String trainDirection) {
        this.trainNumber = trainNumber;

        this.trainDirection = trainDirection;
    }

    public String getTrainNumber() {
        return trainNumber;
    }

    public void setTrainNumber(String trainNumber) {
        this.trainNumber = trainNumber;
    }

    public String getTrainDirection() {
        return trainDirection;
    }

    public void setTrainDirection(String trainDirection) {
        this.trainDirection = trainDirection;
    }

    public void addStage(StageComposite stage) {
        stages.add(stage);
    }

    public List<StageComposite> getStages() {
        return stages;
    }


    @Override
    public void display() {
        System.out.println("Train number: " + trainNumber);
        stages.forEach(TrainScheduleComponent::display);
    }

    @Override
    public List<StationLeaf> getStations() {
        List<StationLeaf> stationNames = new ArrayList<>();
        stages.forEach(stage -> stationNames.addAll(stage.getStations()));
        return stationNames;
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

    public void statusUpdate(String status) {
        notifyObservers("Vlak " + trainNumber + ": " + status);
    }
}

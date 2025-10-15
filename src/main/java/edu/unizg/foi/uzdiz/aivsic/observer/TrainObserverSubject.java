package edu.unizg.foi.uzdiz.aivsic.observer;

public interface TrainObserverSubject {
    void addObserver(TrainObserver observer);

    void removeObserver(TrainObserver observer);

    void notifyObservers(String message);
}

package edu.unizg.foi.uzdiz.aivsic.mediator;

import edu.unizg.foi.uzdiz.aivsic.composite.TrainComposite;
import edu.unizg.foi.uzdiz.aivsic.observer.User;

public interface Mediator {
    void notifyTrainArrival(String trainNumber, String stationName);

    void addUserToGroup(String groupName, User user);

    void addTrainToGroup(String groupName, TrainComposite train);
}

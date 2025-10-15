package edu.unizg.foi.uzdiz.aivsic.mediator;

import edu.unizg.foi.uzdiz.aivsic.composite.TrainComposite;
import edu.unizg.foi.uzdiz.aivsic.observer.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrainTrackingMediator implements Mediator {
    private Map<String, List<User>> userGroups = new HashMap<>();
    private Map<String, List<TrainComposite>> trainGroups = new HashMap<>();

    @Override
    public void notifyTrainArrival(String trainNumber, String stationName) {
        trainGroups.forEach((group, trains) -> {
            for (TrainComposite train : trains) {
                if (train.getTrainNumber().equals(trainNumber)) {
                    List<User> users = userGroups.get(group);
                    if (users != null) {
                        for (User user : users) {
                            user.update("MEDIATOR za korisnika " + user.getName() + " " + user.getSurname() + " - Vlak " + trainNumber + " je stigao na stanicu " + stationName);
                        }
                    }
                }
            }
        });
    }

    @Override
    public void addUserToGroup(String groupName, User user) {
        userGroups.computeIfAbsent(groupName, k -> new ArrayList<>()).add(user);
        System.out.println("Korisnik " + user.getName() + " " + user.getSurname() + " dodan je u grupu " + groupName);

    }

    @Override
    public void addTrainToGroup(String groupName, TrainComposite train) {
        trainGroups.computeIfAbsent(groupName, k -> new ArrayList<>()).add(train);
        System.out.println("Vlak " + train.getTrainNumber() + " dodan je u grupu " + groupName);
    }
}

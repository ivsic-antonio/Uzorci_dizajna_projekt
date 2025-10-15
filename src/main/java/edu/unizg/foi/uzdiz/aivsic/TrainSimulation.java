package edu.unizg.foi.uzdiz.aivsic;

import edu.unizg.foi.uzdiz.aivsic.composite.StageComposite;
import edu.unizg.foi.uzdiz.aivsic.composite.StationLeaf;
import edu.unizg.foi.uzdiz.aivsic.composite.TrainComposite;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class TrainSimulation {
    private TrainComposite train;
    private int timeCoefficient;
    private boolean simulationRunning = true;

    public TrainSimulation(TrainComposite train, int timeCoefficient) {
        this.train = train;
        this.timeCoefficient = timeCoefficient;
    }

    public void startSimulation() {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        List<StationLeaf> route = new ArrayList<>();
        List<StageComposite> stages = new ArrayList<>();

        stages = train.getStages();
        stages.sort(Comparator.comparing(StageComposite::getDepartureTime));

        stages.forEach(stage -> {
            route.addAll(stage.getStations());
        });

        LocalTime virtualTime = stages.getFirst().getDepartureTime();
        LocalTime arrivalTime = virtualTime;

        int currentStationIndex = 0;
        Scanner scanner = new Scanner(System.in);

        System.out.println("Simulacija za vlak " + train.getTrainNumber() + " sa koeficijentom " + timeCoefficient + " je započela.");

        Thread inputThread = new Thread(() -> {
            while (simulationRunning) {
                if (scanner.hasNextLine() && scanner.nextLine().equalsIgnoreCase("X")) {
                    System.out.println("Simulacija je prekinuta od strane korisnika.");
                    simulationRunning = false;
                }
            }
        });
        inputThread.setDaemon(true);
        inputThread.start();

        while (currentStationIndex < route.size() && simulationRunning) {
            StationLeaf currentStation = route.get(currentStationIndex);

            if (virtualTime.equals(arrivalTime)) {
                String message = "Vlak " + train.getTrainNumber() + " je stigao na stanicu " +
                        currentStation.getStationName() + " (Pruga: " + currentStation.getRailroadMark() + ") u " + virtualTime;
                train.notifyObservers(message);
                currentStation.notifyObservers("Stanica " + currentStation.getStationName() + ": vlak " + train.getTrainNumber() + "je stigao u " + virtualTime);
                company.mediator.notifyTrainArrival(train.getTrainNumber(), currentStation.getStationName());
                System.out.println(message);

                if (currentStationIndex + 1 < route.size()) {
                    arrivalTime = arrivalTime.plusMinutes(route.get(currentStationIndex + 1).getNormalTime());
                } else {
                    currentStationIndex++;
                    continue;
                }
                if (currentStationIndex != 0) {
                    if (currentStation.getStationName() == route.get(currentStationIndex - 1).getStationName()) {
                        if (currentStationIndex + 1 < route.size()) {
                            arrivalTime = arrivalTime.plusMinutes(route.get(currentStationIndex + 1).getNormalTime());
                        } else {
                            currentStationIndex++;
                            continue;
                        }
                    }
                }
                currentStationIndex++;
            }

            try {
                Thread.sleep(1000 / timeCoefficient);
                virtualTime = virtualTime.plus(1, ChronoUnit.MINUTES);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        if (simulationRunning && route.get(currentStationIndex - 1) == route.getLast()) {
            System.out.println("Vlak je stigao na odredište.");
            simulationRunning = false;
        } else {
            System.out.println("Simulacija prekinuta prije dolaska na odredište.");
        }

    }
}
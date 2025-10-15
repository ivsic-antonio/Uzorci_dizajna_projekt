package edu.unizg.foi.uzdiz.aivsic.factoryMethode;

public class CSVLoaderFactory {
    public static CSVLoader getLoader(String option) {
        return switch (option) {
            case "--zs" -> new StationLoader();
            case "--zps" -> new RailroadVehicleLoader();
            case "--zk" -> new CompositionLoader();
            case "--zod" -> new DayMarkLoader();
            case "--zvr" -> new TrainTimetableLoader();
            default -> throw new IllegalArgumentException("Unknown option: " + option);
        };
    }
}


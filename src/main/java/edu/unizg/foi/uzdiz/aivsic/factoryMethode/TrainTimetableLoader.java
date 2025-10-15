package edu.unizg.foi.uzdiz.aivsic.factoryMethode;

import edu.unizg.foi.uzdiz.aivsic.RailroadTransportationCompany;
import edu.unizg.foi.uzdiz.aivsic.composite.StageComposite;
import edu.unizg.foi.uzdiz.aivsic.composite.StationLeaf;
import edu.unizg.foi.uzdiz.aivsic.composite.TrainComposite;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;

public class TrainTimetableLoader extends CSVLoader {
    RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
    Integer errorNumber = 0;

    @Override
    public void loadData(String fileName) {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName, StandardCharsets.UTF_8))) {
            String line;
            Boolean isHeaderChecked = false;
            StringBuilder errorMsg = new StringBuilder();

            while ((line = br.readLine()) != null) {
                if (line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] values = line.split(";");

                if (values.length == 0) {
                    continue;
                }

                if (!isHeaderChecked) {
                    if (isRowHeader(values)) {
                        isHeaderChecked = true;
                        continue;
                    }

                    isHeaderChecked = true;
                }

                if (!checkNumberOfAttributes(fileName, errorMsg, line, values)) {
                    continue;
                } else {
                    createTrain(fileName, errorMsg, line, values);
                }
            }
        } catch (Exception e) {
            if (e.equals(FileNotFoundException.class)) {
                System.out.println("Datoteka " + fileName + " ne postoji!");
            } else {
                System.out.println("Nepoznata greška!");
            }
        }

        isTrainValid();
    }

    private void isTrainValid() {
        List<TrainComposite> invalidTrains = new ArrayList<>();

        company.trains.forEach(train -> {
            List<StageComposite> stages = train.getStages();

            stages.sort(Comparator.comparing(StageComposite::getDepartureTime));

            for (int i = 0; i < stages.size() - 1; i++) {
                StageComposite currentStage = stages.get(i);
                StageComposite nextStage = stages.get(i + 1);

                Duration durationDeparture = Duration.between(LocalTime.MIDNIGHT, currentStage.getDepartureTime());
                Duration durationRideTime = Duration.between(LocalTime.MIDNIGHT, currentStage.getRideTime());

                Duration durationArrival = durationDeparture.plus(durationRideTime);
                LocalTime arrivalTime = LocalTime.MIDNIGHT.plus(durationArrival);

                if (nextStage.getDepartureTime().isBefore(arrivalTime)) {
                    System.out.println("Greška - Vlak " + train.getTrainNumber() + " nije ispravan!");
                    invalidTrains.add(train);
                    break;
                }
            }
        });

        invalidTrains.forEach(train -> {
            company.trains.remove(train);
        });
    }

    private void createTrain(String fileName, StringBuilder errorMsg, String line, String[] data) {
        boolean isRailroadMarkValid = checkRailroadMarkAttribute(fileName, errorMsg, line, data[0].trim());
        boolean isDirectionValid = checkDirectionAttribute(fileName, errorMsg, line, data[1].trim());
        boolean isStartStationValid = checkStartStationAttribute(fileName, errorMsg, line, data[2].trim(), data[0].trim());
        boolean isEndStationValid = checkEndStationAttribute(fileName, errorMsg, line, data[3].trim(), data[0].trim());
        boolean isTrainNumberValid = checkTrainNumberAttribute(fileName, errorMsg, line, data[4].trim());
        boolean isTrainTypeValid = checkTrainTypeAttribute(fileName, errorMsg, line, data[5].trim());
        boolean isDepartureTimeValid = checkDepartureTimeAttribute(fileName, errorMsg, line, data[6].trim());
        boolean isRideTimeValid = checkRideTimeAttribute(fileName, errorMsg, line, data[7].trim());
        boolean isDayMarkValid = true;

        if (data.length == 9) {
            isDayMarkValid = checkDayMarkAttribute(fileName, errorMsg, line, data[8].trim());
        }


        if (isRailroadMarkValid && isDirectionValid && isStartStationValid && isEndStationValid &&
                isTrainNumberValid && isTrainTypeValid && isDepartureTimeValid && isRideTimeValid && isDayMarkValid) {
            String trainType = "";
            String activeDays = "PoUSrČPeSuN";
            if (data[5].isEmpty()) {
                trainType = "N";
            } else {
                trainType = data[5].trim();
            }

            if (data.length == 9) {
                if (!data[8].isEmpty()) {
                    Integer dayMarkInt = Integer.parseInt(data[8].trim());

                    activeDays = company.activeDays.get(dayMarkInt);
                }
            }
            TrainComposite train = new TrainComposite(data[4].trim(), trainType, activeDays, data[1].trim());

            String railroad = data[0].trim();
            String direction = data[1].trim();
            String startStationName = data[2].trim();
            String endStationName = data[3].trim();

            String departureTimeString = "0";
            String rideTimeString = "0";

            LocalTime departureTime;
            LocalTime rideTime;

            if (data[6].trim().length() == 4) {
                departureTime = LocalTime.parse(departureTimeString + data[6].trim());
            } else {
                departureTime = LocalTime.parse(data[6].trim());
            }

            if (data[7].trim().length() == 4) {
                rideTime = LocalTime.parse(rideTimeString + data[7].trim());
            } else {
                rideTime = LocalTime.parse(data[7].trim());
            }


            StationLeaf startStation = getStartStation(railroad, direction, startStationName);
            StationLeaf endStation = getEndStation(railroad, direction, endStationName);

            StageComposite stage = new StageComposite(startStation, endStation, railroad, direction, departureTime, rideTime, trainType, activeDays);

            List<StationLeaf> stations = getStationsOnStage(railroad, direction, startStation, endStation);

            stations.forEach(station -> {
                stage.addStation(station);
            });

            AtomicReference<Boolean> isTrainAdded = new AtomicReference<>(false);
            AtomicReference<TrainComposite> existingTrain = new AtomicReference<>();
            AtomicReference<Integer> index = new AtomicReference<>();

            company.trains.forEach(trainInList -> {
                if (trainInList.getTrainNumber().equals(train.getTrainNumber())) {
                    index.set(company.trains.indexOf(trainInList));
                    company.trains.get(index.get()).addStage(stage);
                    isTrainAdded.set(true);
                }
            });

            if (!isTrainAdded.get()) {
                train.addStage(stage);
                company.trains.add(train);
            }
        }

    }

    private StationLeaf getStartStation(String railroad, String direction, String startStationName) {
        AtomicReference<StationLeaf> startStation = new AtomicReference<>();
        if (startStationName.isEmpty()) {
            if (direction.equals("N")) {
                startStation.set(company.railroadMap.get(railroad).getFirst());
            } else {
                startStation.set(company.railroadMap.get(railroad).getLast());
            }
        } else {
            company.railroadMap.get(railroad).forEach(station -> {
                if (station.getStationName().equals(startStationName)) {
                    startStation.set(station.getStations().getFirst());
                }
            });
        }

        return startStation.get();
    }

    private StationLeaf getEndStation(String railroad, String direction, String endStationName) {
        AtomicReference<StationLeaf> endStation = new AtomicReference<>();

        if (endStationName.isEmpty()) {
            if (direction.equals("N")) {
                endStation.set(company.railroadMap.get(railroad).getLast());
            } else {
                endStation.set(company.railroadMap.get(railroad).getFirst());
            }
        } else {
            company.railroadMap.get(railroad).forEach(station -> {
                if (station.getStationName().equals(endStationName)) {
                    endStation.set(station.getStations().getLast());
                }
            });
        }

        return endStation.get();
    }

    private List<StationLeaf> getStationsOnStage(String railroad, String direction, StationLeaf startStation, StationLeaf endStation) {
        List<StationLeaf> stations = new ArrayList<>();

        if (direction.equals("N")) {
            List<StationLeaf> allStations = company.railroadMap.get(railroad);
            Integer startingIndex = allStations.indexOf(startStation);
            Integer endingIndex = allStations.indexOf(endStation);

            for (int i = startingIndex; i <= endingIndex; i++) {
                stations.add(allStations.get(i));
            }
        } else {
            List<StationLeaf> allStations = company.railroadMap.get(railroad);
            allStations = allStations.reversed();
            Integer startingIndex = allStations.indexOf(startStation);
            Integer endingIndex = allStations.indexOf(endStation);

            for (int i = startingIndex; i <= endingIndex; i++) {
                stations.add(allStations.get(i));
            }
        }

        return stations;
    }

    private boolean checkDayMarkAttribute(String fileName, StringBuilder errorMsg, String line, String dayMark) {
        if (dayMark.isEmpty()) {
            return true;
        } else {
            try {
                Integer dayMarkInt = Integer.parseInt(dayMark);

                if (company.activeDays.containsKey(dayMarkInt)) {
                    return true;
                } else {
                    company.numberOfSystemErrors++;
                    errorNumber++;
                    errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                    errorMsg.append(line).append("\n");
                    errorMsg.append("Vrijednost atributa \"Oznaka dana\" nije ispravna. Oznaka dana ").append(dayMarkInt).append(" ne postoji.");
                    System.out.println(errorMsg);
                    errorMsg.setLength(0);

                    return false;
                }
            } catch (NumberFormatException e) {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"Oznaka dana\" nije ispravna. Očekivana vrijednost je cijeli broj, a pronađeno je ").append(dayMark).append(".");
                System.out.println(errorMsg);
                errorMsg.setLength(0);

                return false;
            }
        }
    }

    private boolean checkRideTimeAttribute(String fileName, StringBuilder errorMsg, String line, String rideTime) {
        if (rideTime.isEmpty()) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Trajanje vožnje\" nije ispravna.");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        } else {
            String hours = rideTime.split(":")[0];
            String minutes = rideTime.split(":")[1];

            try {
                Integer hoursInt = Integer.parseInt(hours);

                if (hoursInt < 0 || hoursInt > 23) {
                    company.numberOfSystemErrors++;
                    errorNumber++;
                    errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                    errorMsg.append(line).append("\n");
                    errorMsg.append("Vrijednost atributa \"Trajanje vožnje\" nije ispravna. Očekivane vrijednosti za sat su između 0 i 23, a pronađeno je ").append(hoursInt).append(".");
                    System.out.println(errorMsg);
                    errorMsg.setLength(0);

                    return false;
                }

            } catch (NumberFormatException e) {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"Trajanje vožnje\" nije ispravna. Očekivane vrijednosti za sat je cijeli broj, a pronađeno je ").append(hours).append(".");
                System.out.println(errorMsg);
                errorMsg.setLength(0);

                return false;
            }

            try {
                Integer minutesInt = Integer.parseInt(minutes);

                if (minutesInt < 0 || minutesInt > 59) {
                    company.numberOfSystemErrors++;
                    errorNumber++;
                    errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                    errorMsg.append(line).append("\n");
                    errorMsg.append("Vrijednost atributa \"Trajanje vožnje\" nije ispravna. Očekivane vrijednosti za minute su između 0 i 59, a pronađeno je ").append(minutesInt).append(".");
                    System.out.println(errorMsg);
                    errorMsg.setLength(0);

                    return false;
                }

            } catch (NumberFormatException e) {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"Trajanje vožnje\" nije ispravna. Očekivane vrijednosti za minute je cijeli broj, a pronađeno je ").append(minutes).append(".");
                System.out.println(errorMsg);
                errorMsg.setLength(0);

                return false;
            }

            return true;
        }
    }

    private boolean checkDepartureTimeAttribute(String fileName, StringBuilder errorMsg, String line, String departureTime) {
        if (departureTime.isEmpty()) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Vrijeme polaska\" nije ispravna.");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        } else {
            String[] time = departureTime.split(":");
            String hours = time[0];
            String minutes = time[1];

            try {
                Integer hoursInt = Integer.parseInt(hours);

                if (hoursInt < 0 || hoursInt > 23) {
                    company.numberOfSystemErrors++;
                    errorNumber++;
                    errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                    errorMsg.append(line).append("\n");
                    errorMsg.append("Vrijednost atributa \"Vrijeme polaska\" nije ispravna. Očekivane vrijednosti za sat su između 0 i 23, a pronađeno je ").append(hoursInt).append(".");
                    System.out.println(errorMsg);
                    errorMsg.setLength(0);

                    return false;
                }

            } catch (NumberFormatException e) {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"Vrijeme polaska\" nije ispravna. Očekivane vrijednosti za sat je cijeli broj, a pronađeno je ").append(hours).append(".");
                System.out.println(errorMsg);
                errorMsg.setLength(0);

                return false;
            }

            try {
                Integer minutesInt = Integer.parseInt(minutes);

                if (minutesInt < 0 || minutesInt > 59) {
                    company.numberOfSystemErrors++;
                    errorNumber++;
                    errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                    errorMsg.append(line).append("\n");
                    errorMsg.append("Vrijednost atributa \"Vrijeme polaska\" nije ispravna. Očekivane vrijednosti za minute su između 0 i 59, a pronađeno je ").append(minutesInt).append(".");
                    System.out.println(errorMsg);
                    errorMsg.setLength(0);

                    return false;
                }

            } catch (NumberFormatException e) {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"Vrijeme polaska\" nije ispravna. Očekivane vrijednosti za minute je cijeli broj, a pronađeno je ").append(minutes).append(".");
                System.out.println(errorMsg);
                errorMsg.setLength(0);

                return false;
            }

            return true;
        }
    }

    private boolean checkTrainTypeAttribute(String fileName, StringBuilder errorMsg, String line, String trainType) {
        if (trainType.isEmpty()) {
            return true;
        } else {
            if (trainType.equals("N") || trainType.equals("U") || trainType.equals("B")) {
                return true;
            } else {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"Vrsta vlaka\" nije ispravna. Očekivane vrijednosti su N, U ili B, a pronađeno je ").append(trainType).append(".");
                System.out.println(errorMsg);
                errorMsg.setLength(0);

                return false;
            }
        }
    }

    private boolean checkTrainNumberAttribute(String fileName, StringBuilder errorMsg, String line, String trainNumber) {
        if (trainNumber.isEmpty()) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Oznaka vlaka\" nije ispravna. ").append(trainNumber).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        } else {
            return true;
        }
    }

    private boolean checkEndStationAttribute(String fileName, StringBuilder errorMsg, String line, String endStation, String railroadMark) {
        if (endStation.isEmpty()) {
            return true;
        } else {
            List<StationLeaf> stations = company.railroadMap.get(railroadMark);

            for (StationLeaf station : stations) {
                if (station.getStationName().equals(endStation)) {
                    return true;
                }
            }
        }

        company.numberOfSystemErrors++;
        errorNumber++;
        errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
        errorMsg.append(line).append("\n");
        errorMsg.append("Vrijednost atributa \"Odredišna stanica\" nije ispravna. Stanica ").append(endStation).append(" nije na pruzi ").append(railroadMark).append(".");
        System.out.println(errorMsg);
        errorMsg.setLength(0);

        return false;
    }

    private boolean checkStartStationAttribute(String fileName, StringBuilder errorMsg, String line, String startStation, String railroadMark) {
        if (startStation.isEmpty()) {
            return true;
        } else {
            List<StationLeaf> stations = company.railroadMap.get(railroadMark);

            for (StationLeaf station : stations) {
                if (station.getStationName().equals(startStation)) {
                    return true;
                }
            }
        }

        company.numberOfSystemErrors++;
        errorNumber++;
        errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
        errorMsg.append(line).append("\n");
        errorMsg.append("Vrijednost atributa \"Polazna stanica\" nije ispravna. Stanica ").append(startStation).append(" nije na pruzi ").append(railroadMark).append(".");
        System.out.println(errorMsg);
        errorMsg.setLength(0);

        return false;
    }

    private boolean checkDirectionAttribute(String fileName, StringBuilder errorMsg, String line, String direction) {
        if (direction.equals("O") || direction.equals("N")) {
            return true;
        } else {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Smjer\" nije ispravna. Očekivane vrijednosti su N ili O, a pronađeno je ").append(direction).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
    }

    private boolean checkRailroadMarkAttribute(String fileName, StringBuilder errorMsg, String line, String railroadMark) {
        if (company.railroadMap.containsKey(railroadMark)) {
            return true;
        } else {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Oznaka pruge\" nije ispravna. Pruga sa oznakom ").append(railroadMark).append(" ne postoji.");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
    }


    private Boolean isRowHeader(String[] data) {
        String dataString = String.join("-", data);

        Matcher stationHeaderMatcher = company.regexPatterns.trainTimetableHeaderRegexPattern.matcher(dataString);

        return stationHeaderMatcher.matches();
    }

    private boolean checkNumberOfAttributes(String fileName, StringBuilder errorMsg, String line, String[] values) {
        if (values.length < 5 || values.length > 9) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Broj atributa nije ispravan. Očekivani broj atributa je između 5 i 9, a pronađeno je ").append(values.length).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }
}

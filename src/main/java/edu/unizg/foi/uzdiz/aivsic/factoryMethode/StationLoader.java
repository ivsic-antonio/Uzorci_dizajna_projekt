package edu.unizg.foi.uzdiz.aivsic.factoryMethode;

import edu.unizg.foi.uzdiz.aivsic.RailroadTransportationCompany;
import edu.unizg.foi.uzdiz.aivsic.composite.StationLeaf;
import edu.unizg.foi.uzdiz.aivsic.state.*;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

public class StationLoader extends CSVLoader {
    RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
    Integer errorNumber = 0;


    private Boolean isRowHeader(String[] data) {
        String dataString = String.join("-", data);

        Matcher stationHeaderMatcher = company.regexPatterns.stationHeaderRegexPattern.matcher(dataString);

        return stationHeaderMatcher.matches();
    }

    private void createStation(String fileName, StringBuilder errorMsg, String line, String[] data) {
        boolean stationStatusBoolean;
        boolean passengerAcceptanceBoolean;
        boolean cargoAcceptanceBoolean;
        Integer fastTimeInt = null;
        Integer superFastTimeInt = null;

        boolean isStationTypeValid = checkStationTypeAttribute(fileName, errorMsg, line, data[2]);
        boolean isStationStatusValid = checkStationStatusAttribute(fileName, errorMsg, line, data[3]);
        boolean isPassengerAcceptanceValid = checkPassengerAcceptanceAttribute(fileName, errorMsg, line, data[4]);
        boolean isCargoAcceptanceValid = checkCargoAcceptanceAttribute(fileName, errorMsg, line, data[5]);
        boolean isRailroadCategoryValid = checkRailroadCategoryAttribute(fileName, errorMsg, line, data[6]);
        boolean isPlatformNumberValid = checkPlatformNumberAttribute(fileName, errorMsg, line, data[7]);
        boolean isRailroadTypeValid = checkRailroadTypeAttribute(fileName, errorMsg, line, data[8]);
        boolean isTrackNumberValid = checkTrackNumberAttribute(fileName, errorMsg, line, data[9]);
        boolean isLoadPerAxelValid = checkLoadPerAxelAttribute(fileName, errorMsg, line, data[10].replace(",", "."));
        boolean isLoadPerLengthValid = checkLoadPerLengthAttribute(fileName, errorMsg, line, data[11].replace(",", "."));
        boolean isRailroadStatusValid = checkRailroadStatusAttribute(fileName, errorMsg, line, data[12]);
        boolean isRailroadLengthValid = checkRailroadLengthAttribute(fileName, errorMsg, line, data[13]);
        boolean isRailroadNormalTimeValid = checkRailroadNormalTime(fileName, errorMsg, line, data[14]);
        boolean isRailroadFastTimeValid = true;
        boolean isRailroadSuperFastTimeValid = true;

        if (data.length == 16) {
            isRailroadFastTimeValid = checkRailroadFastTime(fileName, errorMsg, line, data[15]);
            if (!data[15].isEmpty()) {
                fastTimeInt = Integer.parseInt(data[15]);
            }
        }

        if (data.length == 17) {
            isRailroadSuperFastTimeValid = checkRailroadSuperFastTime(fileName, errorMsg, line, data[16]);
            if (!data[16].isEmpty()) {
                superFastTimeInt = Integer.parseInt(data[16]);
            }
        }


        if (isStationTypeValid && isStationStatusValid && isPassengerAcceptanceValid && isCargoAcceptanceValid
                && isRailroadCategoryValid && isPlatformNumberValid && isRailroadTypeValid && isTrackNumberValid
                && isLoadPerAxelValid && isLoadPerLengthValid && isRailroadStatusValid && isRailroadLengthValid
                && isRailroadNormalTimeValid && isRailroadFastTimeValid && isRailroadSuperFastTimeValid) {

            stationStatusBoolean = data[3].equals("O");
            passengerAcceptanceBoolean = data[4].equals("DA");
            cargoAcceptanceBoolean = data[5].equals("DA");

            var stationData = new StationLeaf(data[0], data[1], data[2], stationStatusBoolean,
                    passengerAcceptanceBoolean, cargoAcceptanceBoolean, data[6],
                    Integer.parseInt(data[7]), data[8], Integer.parseInt(data[9]),
                    Double.parseDouble(data[10].replace(",", ".")),
                    Double.parseDouble(data[11].replace(",", ".")),
                    getRailroadState(data[12].trim()), Integer.parseInt(data[13]), Integer.parseInt(data[14]), fastTimeInt,
                    superFastTimeInt);

            company.railroadMap.computeIfAbsent(stationData.getRailroadMark(), k -> new ArrayList<>()).add(stationData);
        }
    }

    private RailroadState getRailroadState(String state) {
        return switch (state) {
            case "I" -> new RailroadActive();
            case "K" -> new RailroadFaulty();
            case "T" -> new RailroadInTesting();
            case "Z" -> new RailroadClosed();
            default -> null;
        };
    }

    private boolean checkStationTypeAttribute(String fileName, StringBuilder errorMsg, String line, String stationType) {
        if (!(stationType.equals("staj.") || stationType.equals("kol."))) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Vrsta stanice\" nije ispravna. Očekivane vrijednosti su staj.(stajalište) ili kol.(kolodvor), a pronađeno je ").append(stationType).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }

    private boolean checkStationStatusAttribute(String fileName, StringBuilder errorMsg, String line, String stationStatus) {
        if (!(stationStatus.equals("O") || stationStatus.equals("Z"))) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Status stanice\" nije ispravna. Očekivane vrijednosti su O ili Z, a pronađeno je ").append(stationStatus).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }

    private boolean checkPassengerAcceptanceAttribute(String fileName, StringBuilder errorMsg, String line, String passengerAcceptance) {
        if (!(passengerAcceptance.equals("DA") || passengerAcceptance.equals("NE"))) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Putnici ul/iz\" nije ispravna. Očekivane vrijednosti su DA ili NE, a pronađeno je ").append(passengerAcceptance).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }

    private boolean checkCargoAcceptanceAttribute(String fileName, StringBuilder errorMsg, String line, String cargoAcceptance) {
        if (!(cargoAcceptance.equals("DA") || cargoAcceptance.equals("NE"))) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Roba ut/ist\" nije ispravna. Očekivane vrijednosti su DA ili NE, a pronađeno je ").append(cargoAcceptance).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
        return true;
    }

    private boolean checkRailroadCategoryAttribute(String fileName, StringBuilder errorMsg, String line, String railroadCategory) {
        if (!(railroadCategory.equals("L") || railroadCategory.equals("R") || railroadCategory.equals("M"))) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Kategorija pruge\" nije ispravna. Očekivane vrijednosti su L, R ili M, a pronađeno je ").append(railroadCategory).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
        return true;
    }

    private boolean checkPlatformNumberAttribute(String fileName, StringBuilder errorMsg, String line, String platformNumber) {
        try {
            Integer platformNumberInt = Integer.parseInt(platformNumber);

            if (platformNumberInt < 1 || platformNumberInt > 99) {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"Broj platforme\" nije ispravna. Očekivana vrijednost je rasponu od 1 do 99, a pronađeno je ").append(platformNumberInt).append(".");
                System.out.println(errorMsg);
                errorMsg.setLength(0);

                return false;
            }

            return true;
        } catch (NumberFormatException e) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Broj platforme\" nije ispravna. Očekivana vrijednost je cijeli broj, a pronađeno je ").append(platformNumber).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
    }

    private boolean checkRailroadTypeAttribute(String fileName, StringBuilder errorMsg, String line, String railroadType) {
        if (!(railroadType.equals("K") || railroadType.equals("E"))) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Vrsta pruge\" nije ispravna. Očekivane vrijednosti su K ili E, a pronađeno je ").append(railroadType).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }

    private boolean checkTrackNumberAttribute(String fileName, StringBuilder errorMsg, String line, String trackNumber) {
        try {
            Integer trackNumberInt = Integer.parseInt(trackNumber);

            if (trackNumberInt < 1 || trackNumberInt > 2) {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"Broj kolosjeka\" nije ispravna. Očekivana vrijednost je rasponu od 1 do 2, a pronađeno je ").append(trackNumberInt).append(".");
                System.out.println(errorMsg);
                errorMsg.setLength(0);

                return false;
            }

            return true;

        } catch (NumberFormatException e) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Broj kolosjeka\" nije ispravna. Očekivana vrijednost je cijeli broj, a pronađeno je ").append(trackNumber).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
    }

    private boolean checkLoadPerAxelAttribute(String fileName, StringBuilder errorMsg, String line, String loadPerAxel) {
        try {
            Double loadPerAxelDouble = Double.parseDouble(loadPerAxel);

            if (loadPerAxelDouble < 10D || loadPerAxelDouble > 50D) {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"D0 po osovini\" nije ispravna. Očekivana vrijednost je rasponu od 10 do 50, a pronađeno je ").append(loadPerAxelDouble).append(".");
                System.out.println(errorMsg);
                errorMsg.setLength(0);

                return false;
            }

            return true;

        } catch (NumberFormatException e) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"DO po osovini\" nije ispravna. Očekivana vrijednost je decimalan broj, a pronađeno je ").append(loadPerAxel).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
    }

    private boolean checkLoadPerLengthAttribute(String fileName, StringBuilder errorMsg, String line, String loadPerLength) {
        try {
            Double loadPerLengthDouble = Double.parseDouble(loadPerLength);

            if (loadPerLengthDouble < 2D || loadPerLengthDouble > 10D) {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"D0 po duznom m\" nije ispravna. Očekivana vrijednost je rasponu od 2 do 10, a pronađeno je ").append(loadPerLengthDouble).append(".");
                System.out.println(errorMsg);
                errorMsg.setLength(0);

                return false;
            }

            return true;
        } catch (NumberFormatException e) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"DO po duznom m\" nije ispravna. Očekivana vrijednost je decimalan broj, a pronađeno je ").append(loadPerLength).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
    }

    private boolean checkRailroadStatusAttribute(String fileName, StringBuilder errorMsg, String line, String railroadStatus) {
        if (!(railroadStatus.equals("I") || railroadStatus.equals("K") || railroadStatus.equals("Z") || railroadStatus.equals("T"))) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Status pruge\" nije ispravna. Očekivane vrijednosti su I, K, T ili Z, a pronađeno je ").append(railroadStatus).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }

    private boolean checkRailroadLengthAttribute(String fileName, StringBuilder errorMsg, String line, String railroadLength) {
        try {
            Integer railroadLengthInt = Integer.parseInt(railroadLength);

            if (railroadLengthInt < 0 || railroadLengthInt > 999) {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"Dužina\" nije ispravna. Očekivana vrijednost je rasponu od 0 do 999, a pronađeno je ").append(railroadLengthInt).append(".");
                System.out.println(errorMsg);
                errorMsg.setLength(0);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Dužina\" nije ispravna. Očekivana vrijednost je cijeli broj, a pronađeno je ").append(railroadLength).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
    }

    private boolean checkRailroadNormalTime(String fileName, StringBuilder errorMsg, String line, String railroadNormalTime) {
        try {
            Integer.parseInt(railroadNormalTime);
            return true;
        } catch (
                NumberFormatException e
        ) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Vrijeme normalni vlak\" nije ispravna. Očekivana vrijednost je cijeli broj, a pronađeno je ").append(railroadNormalTime).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
    }

    private boolean checkRailroadFastTime(String fileName, StringBuilder errorMsg, String line, String railroadFastTime) {
        if (railroadFastTime.isEmpty()) {
            return true;
        }

        try {
            Integer.parseInt(railroadFastTime);
            return true;
        } catch (
                NumberFormatException e
        ) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Vrijeme ubrzani vlak\" nije ispravna. Očekivana vrijednost je cijeli broj, a pronađeno je ").append(railroadFastTime).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
    }

    private boolean checkRailroadSuperFastTime(String fileName, StringBuilder errorMsg, String line, String railroadSuperFastTime) {
        if (railroadSuperFastTime.isEmpty()) {
            return true;
        }

        try {
            Integer.parseInt(railroadSuperFastTime);
            return true;
        } catch (
                NumberFormatException e
        ) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Vrijeme brzi vlak\" nije ispravna. Očekivana vrijednost je cijeli broj, a pronađeno je ").append(railroadSuperFastTime).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }
    }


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
                    createStation(fileName, errorMsg, line, values);
                }
            }
        } catch (Exception e) {
            if (e.equals(FileNotFoundException.class)) {
                System.out.println("Datoteka " + fileName + " ne postoji!");
            } else {
                System.out.println("Nepoznata greška!");
            }
        }

        railroadValidityCheck();

        company.railroadGraph = company.graph.buildGraph(company.railroadMap);
    }

    private boolean checkNumberOfAttributes(String fileName, StringBuilder errorMsg, String line, String[] values) {
        if (values.length < 15 || values.length > 17) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Broj atributa nije ispravan. Očekivani broj atributa je između 15 i 17, a pronađeno je ").append(values.length).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }

    private void railroadValidityCheck() {
        List<String> invalidRailroads = new ArrayList<>();
        company.railroadMap.forEach((railroad, stations) -> {
            if (stations.size() < 2) {
                invalidRailroads.add(railroad);
            }
            if (stations.size() == 2) {
                if (stations.get(0).getStationName().equals(stations.get(1).getStationName())) {
                    invalidRailroads.add(railroad);
                }
            }
        });

        invalidRailroads.forEach(railroad -> company.railroadMap.remove(railroad));
    }
}

package edu.unizg.foi.uzdiz.aivsic.factoryMethode;

import edu.unizg.foi.uzdiz.aivsic.RailroadTransportationCompany;
import edu.unizg.foi.uzdiz.aivsic.builder.RailroadVehicle;
import edu.unizg.foi.uzdiz.aivsic.builder.RailroadVehicleBuilder;
import edu.unizg.foi.uzdiz.aivsic.builder.RailroadVehicleBuilderImpl;
import edu.unizg.foi.uzdiz.aivsic.builder.RailroadVehicleDirector;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;


public class RailroadVehicleLoader extends CSVLoader {
    RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
    Integer errorNumber = 0;

    private Boolean isRowHeader(String[] data) {
        String dataString = String.join("-", data);

        Matcher vehicleHeaderMatcher = company.regexPatterns.vehicleHeaderRegexPattern.matcher(dataString);

        return vehicleHeaderMatcher.matches();
    }

    private void createRailroadVehicle(String fileName, StringBuilder errorMsg, String line, String[] data) {

        boolean isPurposeValid = checkPurpose(fileName, errorMsg, line, data[4].trim());
        boolean isTransportTypeValid = checkTransportType(fileName, errorMsg, line, data[5].trim());
        boolean isPropulsionTypeValid = checkPropulsionType(fileName, errorMsg, line, data[6].trim());
        boolean isMaxSpeedValid = checkMaxSpeed(fileName, errorMsg, line, data[7].trim());
        boolean isMaxPowerValid = checkMaxPower(fileName, errorMsg, line, data[8].trim().replace(",", "."));
        boolean isStatusValid = checkStatus(fileName, errorMsg, line, data[17].trim());

        if (isPurposeValid && isTransportTypeValid && isPropulsionTypeValid &&
                isMaxSpeedValid && isMaxPowerValid && isStatusValid) {

            RailroadVehicleBuilder builder = new RailroadVehicleBuilderImpl();
            RailroadVehicleDirector director = new RailroadVehicleDirector(builder);

            RailroadVehicle vehicle = director.constructRailroadVehicle(data);

            if (vehicle != null) {
                company.railroadVehicles.add(vehicle);
            }
        }
    }

    private boolean checkPurpose(String fileName, StringBuilder errorMsg, String line, String purpose) {
        if (!(purpose.trim().equals("PSVPVK") || purpose.trim().equals("PSVP") ||
                purpose.trim().equals("PSBP"))) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Najmena\" nije ispravna. Očekivane vrijednosti su PSVPVK, PSBP ili PSVP, a pronađeno je ").append(purpose.trim()).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }

    private boolean checkTransportType(String fileName, StringBuilder errorMsg, String line, String transportType) {
        if (!(transportType.trim().equals("N") || transportType.trim().equals("P") ||
                transportType.trim().equals("TA") || transportType.trim().equals("TK") ||
                transportType.trim().equals("TRS") || transportType.trim().equals("TTS"))) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Vrsta prijevoza\" nije ispravna. Očekivane vrijednosti su N, P, TA, TK, TRS ili TTS, a pronađeno je ").append(transportType.trim()).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }

    private boolean checkPropulsionType(String fileName, StringBuilder errorMsg, String line, String propulsionType) {
        if (!(propulsionType.trim().equals("N") || propulsionType.trim().equals("D") ||
                propulsionType.trim().equals("E"))) {

            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Vrsta pogona\" nije ispravna. Očekivane vrijednosti su N, D ili E, a pronađeno je ").append(propulsionType.trim()).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }

    private boolean checkMaxSpeed(String fileName, StringBuilder errorMsg, String line, String maxSpeed) {
        try {
            Integer maxSpeedInt = Integer.parseInt(maxSpeed);

            if (maxSpeedInt < 1 || maxSpeedInt > 200) {
                company.numberOfSystemErrors++;
                errorNumber++;
                errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                errorMsg.append(line).append("\n");
                errorMsg.append("Vrijednost atributa \"Maks brzina\" nije ispravna. Očekivana vrijednost je rasponu od 1 do 200, a pronađeno je ").append(maxSpeedInt).append(".");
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
            errorMsg.append("Vrijednost atributa \"Maks brzina\" nije ispravna. Očekivana vrijednost je cijeli broj, a pronađeno je ").append(maxSpeed).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }

    }

    private boolean checkMaxPower(String fileName, StringBuilder errorMsg, String line, String maxPower) {
        try {
            Double maxPowerDouble = Double.parseDouble(maxPower);

            if (maxPowerDouble < 0D || maxPowerDouble > 10D) {
                if (maxPowerDouble == -1) {
                    return true;
                } else {
                    company.numberOfSystemErrors++;
                    errorNumber++;
                    errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
                    errorMsg.append(line).append("\n");
                    errorMsg.append("Vrijednost atributa \"Maks snaga\" nije ispravna. Očekivana vrijednost je rasponu od 0 do 10 ili -1, a pronađeno je ").append(maxPowerDouble).append(".");
                    System.out.println(errorMsg);
                    errorMsg.setLength(0);

                    return false;
                }
            }

            return true;
        } catch (NumberFormatException e) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Maks snaga\" nije ispravna. Očekivana vrijednost je decimalni broj ili -1, a pronađeno je ").append(maxPower).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        }

    }

    private boolean checkStatus(String fileName, StringBuilder errorMsg, String line, String status) {
        if (!(status.trim().equals("I") || status.trim().equals("K"))) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Status\" nije ispravna. Očekivane vrijednosti su I ili K, a pronađeno je ").append(status.trim()).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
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
                    createRailroadVehicle(fileName, errorMsg, line, values);
                }
            }
        } catch (Exception e) {
            if (e.equals(FileNotFoundException.class)) {
                System.out.println("Datoteka " + fileName + " ne postoji!");
            } else {
                System.out.println("Nepoznata greška!");
            }
        }
    }

    private boolean checkNumberOfAttributes(String fileName, StringBuilder errorMsg, String line, String[] values) {
        if (values.length != 18) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Broj atributa nije ispravan. Očekivani broj atributa je 18, a pronađeno je ").append(values.length).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }
}

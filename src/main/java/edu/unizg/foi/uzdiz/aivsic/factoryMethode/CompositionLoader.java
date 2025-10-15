package edu.unizg.foi.uzdiz.aivsic.factoryMethode;

import edu.unizg.foi.uzdiz.aivsic.Composition;
import edu.unizg.foi.uzdiz.aivsic.RailroadTransportationCompany;
import edu.unizg.foi.uzdiz.aivsic.builder.RailroadVehicle;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

public class CompositionLoader extends CSVLoader {
    RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
    Integer errorNumber = 0;

    private Boolean isRowHeader(String[] data) {
        String dataString = String.join("-", data);

        Matcher compositionHeaderMatcher = company.regexPatterns.compositionHeaderRegexPattern.matcher(dataString);

        return compositionHeaderMatcher.matches();
    }

    private void createRailroadComposition(String fileName, StringBuilder errorMsg, String line, String[] data) {

        boolean isVehicleValid = doesVehicleExist(fileName, errorMsg, line, data[1]);
        boolean isRoleValid = checkRole(fileName, errorMsg, line, data[2]);

        if (isVehicleValid && isRoleValid) {
            RailroadVehicle compositionVehicle = new RailroadVehicle();
            for (RailroadVehicle vehicle : company.railroadVehicles) {
                if (vehicle.getVehicleMark().equals(data[1].trim())) {
                    compositionVehicle = vehicle;
                }
            }
            Composition composition = new Composition(compositionVehicle, data[2].trim());

            company.compositionMap.computeIfAbsent(data[0].trim(), k -> new ArrayList<>()).add(composition);
        }
    }

    private boolean doesVehicleExist(String fileName, StringBuilder errorMsg, String line, String vehicleMark) {
        List<String> vehicles = new ArrayList<String>();
        company.railroadVehicles.forEach(vehicle -> {
            vehicles.add(vehicle.getVehicleMark());
        });

        if (!vehicles.contains(vehicleMark.trim())) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Prijevozno sredstvo sa oznakom: ").append(vehicleMark.trim()).append(" ne postoji.");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }

    private boolean checkRole(String fileName, StringBuilder errorMsg, String line, String role) {
        if (!(role.trim().equals("P") || role.trim().equals("V"))) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Uloga\" nije ispravna. Očekivane vrijednosti su P ili V, a pronađeno je ").append(role.trim()).append(".");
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
                    createRailroadComposition(fileName, errorMsg, line, values);
                }
            }
        } catch (Exception e) {
            if (e.equals(FileNotFoundException.class)) {
                System.out.println("Datoteka " + fileName + " ne postoji!");
            } else {
                System.out.println("Nepoznata greška!");
            }
        }

        compositionValidityCheck();
    }

    private boolean checkNumberOfAttributes(String fileName, StringBuilder errorMsg, String line, String[] values) {
        if (values.length != 3) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Broj atributa nije ispravan. Očekivani broj atributa je 3, a pronađeno je ").append(values.length).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }

    private void compositionValidityCheck() {
        List<String> invalidCompositions = new ArrayList<>();
        company.compositionMap.forEach((composition, vehicles) -> {
            if (vehicles.size() < 2) {
                invalidCompositions.add(composition);
            }

            if (vehicles.size() > 1) {
                if (!vehicles.getFirst().getRole().equals("P")) {
                    invalidCompositions.add(composition);
                }
            }
        });

        invalidCompositions.forEach(invalidComposition -> company.compositionMap.remove(invalidComposition));
    }

}
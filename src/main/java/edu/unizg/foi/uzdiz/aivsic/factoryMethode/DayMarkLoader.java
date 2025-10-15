package edu.unizg.foi.uzdiz.aivsic.factoryMethode;

import edu.unizg.foi.uzdiz.aivsic.RailroadTransportationCompany;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;

public class DayMarkLoader extends CSVLoader {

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
                    addDayMark(fileName, errorMsg, line, values);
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

    private void addDayMark(String fileName, StringBuilder errorMsg, String line, String[] values) {
        boolean isDayMarkValid = checkDayMarkAttribute(fileName, errorMsg, line, values[0].trim());
        boolean isDayFormatValid = checkDayFormat(fileName, errorMsg, line, values[1].trim());

        if (isDayMarkValid && isDayFormatValid) {
            Integer dayMark = Integer.parseInt(values[0].trim());
            String dayFormat = values[1].trim();

            company.activeDays.putIfAbsent(dayMark, dayFormat);
        }
    }

    private boolean checkDayFormat(String fileName, StringBuilder errorMsg, String line, String dayFormat) {
        Matcher dayFormatMatcher = company.regexPatterns.daysFormatRegexPattern.matcher(dayFormat);

        if (!dayFormatMatcher.matches()) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Vrijednost atributa \"Dani vožnje\" nije ispravna. Očekivana vrijednost je kombinacija (Po, U, Sr, Č, Pe, Su, N), a pronađeno je ").append(dayFormat).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);

            return false;
        } else {
            return true;
        }
    }

    private boolean checkDayMarkAttribute(String fileName, StringBuilder errorMsg, String line, String dayMark) {
        try {
            Integer dayMarkInt = Integer.parseInt(dayMark);

            return true;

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

    private Boolean isRowHeader(String[] data) {
        String dataString = String.join("-", data);

        Matcher vehicleHeaderMatcher = company.regexPatterns.daysHeaderRegexPattern.matcher(dataString);

        return vehicleHeaderMatcher.matches();
    }

    private boolean checkNumberOfAttributes(String fileName, StringBuilder errorMsg, String line, String[] values) {
        if (values.length != 2) {
            company.numberOfSystemErrors++;
            errorNumber++;
            errorMsg.append("Greška ").append(company.numberOfSystemErrors).append(" ").append(errorNumber).append(". greška u datoteci ").append(fileName).append(":\n");
            errorMsg.append(line).append("\n");
            errorMsg.append("Broj atributa nije ispravan. Očekivani broj atributa je 2, a pronađeno je ").append(values.length).append(".");
            System.out.println(errorMsg);
            errorMsg.setLength(0);
            return false;
        }
        return true;
    }
}

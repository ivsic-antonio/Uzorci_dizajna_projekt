package edu.unizg.foi.uzdiz.aivsic;

import java.util.regex.Pattern;

public class RegexPatterns {
    String stationHeaderRegex = "^Stanica-Oznaka pruge-Vrsta stanice-Status stanice-Putnici ul/iz-Roba ut/ist-Kategorija pruge-Broj perona-Vrsta pruge-Broj kolosjeka-DO po osovini-DO po duznom m-Status pruge-Dužina-Vrijeme normalni vlak-Vrijeme ubrzani vlak-Vrijeme brzi vlak$";
    public Pattern stationHeaderRegexPattern = Pattern.compile(stationHeaderRegex);

    String vehicleHeaderRegex = "^Oznaka-Opis-Proizvođač-Godina-Namjena-Vrsta prijevoza-Vrsta pogona-Maks brzina-Maks snaga-Broj sjedećih mjesta-Broj stajaćih mjesta-Broj bicikala-Broj kreveta-Broj automobila-Nosivost-Površina-Zapremina-Status$";
    public Pattern vehicleHeaderRegexPattern = Pattern.compile(vehicleHeaderRegex);

    String compositionHeaderRegex = "^Oznaka-Oznaka prijevoznog sredstva-Uloga$";
    public Pattern compositionHeaderRegexPattern = Pattern.compile(compositionHeaderRegex);

    String daysHeaderRegex = "^Oznaka dana-Dani vožnje$";
    public Pattern daysHeaderRegexPattern = Pattern.compile(daysHeaderRegex);

    String trainTimetableHeaderRegex = "Oznaka pruge-Smjer-Polazna stanica-Odredišna stanica-Oznaka vlaka-Vrsta vlaka-Vrijeme polaska-Trajanje vožnje-Oznaka dana$";
    public Pattern trainTimetableHeaderRegexPattern = Pattern.compile(trainTimetableHeaderRegex);

    String daysFormatRegex = "^(Po)?(U)?(Sr)?(Č)?(Pe)?(Su)?(N)?$";
    public Pattern daysFormatRegexPattern = Pattern.compile(daysFormatRegex);

    String inputDKRegex = "^DK\\s[A-ZČĆŽŠĐ][a-zčćžšđ]+\\s[A-ZČĆŽŠĐ][a-zčćžšđ]+(\\s[A-ZČĆŽŠĐ][a-zčćžšđ]+){0,2}$";
    Pattern inputDKRegexPattern = Pattern.compile(inputDKRegex);

    String inputISPNRegex = "ISP [MLR][0-9]{3} N";
    Pattern inputISPNRegexPattern = Pattern.compile(inputISPNRegex);

    String inputISPORegex = "ISP [MLR][0-9]{3} O";
    Pattern inputISPORegexPattern = Pattern.compile(inputISPORegex);

    String inputISI2SRegex = "^ISI2S\\s(.+)\\s-\\s(.+)$";
    Pattern inputISI2SRegexPattern = Pattern.compile(inputISI2SRegex);

    String inputIKRegex = "IK \\d{4}";
    Pattern inputIKRegexPattern = Pattern.compile(inputIKRegex);

    String inputPKRegex = "^PK$";
    Pattern inputPKRegexPattern = Pattern.compile(inputPKRegex);

    String inputIEVRegex = "^IEV [A-Za-z0-9-][A-Za-z0-9 -]{2,6}$";
    Pattern inputIEVRegexPattern = Pattern.compile(inputIEVRegex);

    String inputIVRegex = "^IV$";
    Pattern inputIVRegexPattern = Pattern.compile(inputIVRegex);

    String inputIEVDRegex = "^IEVD (Po)?(U)?(Sr)?(Č)?(Pe)?(Su)?(N)?$";
    Pattern inputIEVDRegexPattern = Pattern.compile(inputIEVDRegex);

    String inputIVRVRegex = "^IVRV [A-Za-z0-9-][A-Za-z0-9 -]{2,6}$";
    Pattern inputIVRVRegexPattern = Pattern.compile(inputIVRVRegex);

    String inputDPKRegex = "^DPK\\s+[A-Za-zčćžšđČĆŽŠĐ]+\\s+[A-Za-zčćžšđČĆŽŠĐ]+\\s+-\\s+\\w+(\\s+-\\s+[A-Za-zčćžšđČĆŽŠĐ]+)?$";
    Pattern inputDPKRegexPattern = Pattern.compile(inputDPKRegex);

    String inputSVVRegex = "^SVV\\s\\w+\\s-\\s(Po|U|Sr|Č|Pe|Su|N)\\s-\\s\\d+$";
    Pattern inputSVVRegexPattern = Pattern.compile(inputSVVRegex);

    String inputDKGRegex = "^DKG\\s+[A-Za-zčćžšđČĆŽŠĐ]+\\s+[A-Za-zčćžšđČĆŽŠĐ]+\\s+-\\s+\\w+$";
    Pattern inputDKGRegexPattern = Pattern.compile(inputDKGRegex);

    String inputDVGRegex = "^DVG\\s+\\w+\\s+-\\s+\\w+$";
    Pattern inputDVGRegexPattern = Pattern.compile(inputDVGRegex);

    String inputCVPRegex = "^CVP\\s" + "(\\d{1,2},\\d{1,2})\\s" + "(\\d{1,2},\\d{1,2})\\s" + "(\\d{1,2},\\d{1,2})\\s" +
            "(\\d{1,2},\\d{1,2})\\s" + "(\\d{1,2},\\d{1,2})\\s" + "(\\d{1,2},\\d{1,2})$";
    Pattern inputCVPRegexPattern = Pattern.compile(inputCVPRegex);

    String inputKKPV2SRegex = "^KKPV2S\\s" + "([A-Za-z]{0,2}\\s?\\d{3,4})\\s-\\s" + "([A-Za-zĆČĐŠŽćčšđž\\s]+)\\s-\\s" +
            "([A-Za-zĆČĐŠŽćčšđž\\s]+)\\s-\\s" + "(\\d{2}\\.\\d{2}\\.\\d{4}\\.)\\s-\\s" + "(WM|B|V)$";
    Pattern inputKKPV2SRegexPattern = Pattern.compile(inputKKPV2SRegex);

    String inputIKKPVRegex = "^IKKPV" + "(\\s\\d*)?$";
    Pattern inputIKKPVRegexPattern = Pattern.compile(inputIKKPVRegex);

    String inputUKP2SRegex = "^UKP2S\\s([A-Za-zĆČĐŠŽćčšđž\\s]+)\\s-\\s([A-Za-zĆČĐŠŽćčšđž\\s]+)\\s-\\s(\\d{2}\\.\\d{2}\\.\\d{4}\\.)\\s-\\s(\\d{1,2}:\\d{2})\\s-\\s(\\d{1,2}:\\d{2})\\s-\\s(WM|B|V)$";
    Pattern inputUKP2SRegexPattern = Pattern.compile(inputUKP2SRegex);

    String inputPSP2SRegex = "^PSP2S\\s([MLR]\\d+)\\s-\\s([A-Za-zĆČĐŠŽćčšđž\\s]+)\\s-\\s([A-Za-zĆČĐŠŽćčšđž\\s]+)\\s-\\s(K|I|T|Z)$";
    Pattern inputPSP2SRegexPattern = Pattern.compile(inputPSP2SRegex);

    String inputIRPSRegex = "^IRPS\\s(K|I|T|Z)(\\s([MLR]\\d+))?$";
    Pattern inputIRPSRegexPattern = Pattern.compile(inputIRPSRegex);

    String inputUNDURegex = "^UNDO$";
    Pattern inputUNDURegexPattern = Pattern.compile(inputUNDURegex);
}


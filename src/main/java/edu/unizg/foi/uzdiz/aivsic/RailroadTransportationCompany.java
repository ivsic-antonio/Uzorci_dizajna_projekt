package edu.unizg.foi.uzdiz.aivsic;

import edu.unizg.foi.uzdiz.aivsic.builder.RailroadVehicle;
import edu.unizg.foi.uzdiz.aivsic.command.CommandInvoker;
import edu.unizg.foi.uzdiz.aivsic.command.TicketPurchaseCommand;
import edu.unizg.foi.uzdiz.aivsic.composite.StageComposite;
import edu.unizg.foi.uzdiz.aivsic.composite.StationLeaf;
import edu.unizg.foi.uzdiz.aivsic.composite.TrainComposite;
import edu.unizg.foi.uzdiz.aivsic.factoryMethode.CSVLoader;
import edu.unizg.foi.uzdiz.aivsic.factoryMethode.CSVLoaderFactory;
import edu.unizg.foi.uzdiz.aivsic.mediator.TrainTrackingMediator;
import edu.unizg.foi.uzdiz.aivsic.memento.Ticket;
import edu.unizg.foi.uzdiz.aivsic.memento.TicketCaretaker;
import edu.unizg.foi.uzdiz.aivsic.observer.User;
import edu.unizg.foi.uzdiz.aivsic.state.RailroadActive;
import edu.unizg.foi.uzdiz.aivsic.state.RailroadClosed;
import edu.unizg.foi.uzdiz.aivsic.state.RailroadFaulty;
import edu.unizg.foi.uzdiz.aivsic.state.RailroadInTesting;
import edu.unizg.foi.uzdiz.aivsic.strategy.PriceCalculationInTrain;
import edu.unizg.foi.uzdiz.aivsic.strategy.PriceCalculationRegister;
import edu.unizg.foi.uzdiz.aivsic.strategy.PriceCalculationStrategy;
import edu.unizg.foi.uzdiz.aivsic.strategy.PriceCalculationWeb;

import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;

public final class RailroadTransportationCompany {

    private static volatile RailroadTransportationCompany INSTANCE;
    public List<RailroadVehicle> railroadVehicles;
    public Integer numberOfSystemErrors;
    public Map<String, List<StationLeaf>> railroadMap;
    public Map<String, List<Composition>> compositionMap;
    public Graph graph;
    public Graph railroadGraph;
    public RegexPatterns regexPatterns = new RegexPatterns();
    public Map<String, User> users = new HashMap<>();
    public Map<Integer, String> activeDays = new HashMap<>();
    public List<TrainComposite> trains = new ArrayList<>();
    public TrainTrackingMediator mediator = new TrainTrackingMediator();
    public TicketCaretaker ticketCaretaker = new TicketCaretaker();
    public Double normalBasePrice = 0.0;
    public Double fastBasePrice = 0.0;
    public Double superFastBasePrice = 0.0;
    public Double weekendDiscount = 0.0;
    public Double webDiscount = 0.0;
    public Double trainPenalty = 0.0;
    CommandInvoker invoker = new CommandInvoker();

    private RailroadTransportationCompany() {
    }

    public static RailroadTransportationCompany getInstance() {
        if (INSTANCE == null)
            synchronized (RailroadTransportationCompany.class) {
                if (INSTANCE == null)
                    INSTANCE = new RailroadTransportationCompany();
            }
        return INSTANCE;
    }

    public static void main(String[] args) {
        System.setProperty("file.encoding", "UTF-8");
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        company.initializeLists();
        company.numberOfSystemErrors = 0;

        String stationFile = null;
        String vehicleFile = null;
        String compositionFile = null;
        String activeDaysFile = null;
        String trainTimeTableFile = null;

        for (int i = 0; i < args.length - 1; i++) {
            if (Objects.equals(args[i], "--zs")) {
                stationFile = args[i + 1];
            }
            if (Objects.equals(args[i], "--zps")) {
                vehicleFile = args[i + 1];
            }
            if (Objects.equals(args[i], "--zk")) {
                compositionFile = args[i + 1];
            }
            if (Objects.equals(args[i], "--zvr")) {
                trainTimeTableFile = args[i + 1];
            }
            if (Objects.equals(args[i], "--zod")) {
                activeDaysFile = args[i + 1];
            }
        }

        if (stationFile == null || vehicleFile == null || compositionFile == null || activeDaysFile == null || trainTimeTableFile == null) {
            System.out.println("Greška: Neispravni argumenti pokretanje.");
            System.out.println(
                    "Primjer argumenata za pokretanje: --zs DZ_1_stanice.csv --zps DZ_1_vozila.csv --zk DZ_1_kompozicije.csv");
            System.exit(1);
        }

        CSVLoader stationLoader = CSVLoaderFactory.getLoader("--zs");
        stationLoader.loadData(stationFile);

        CSVLoader vehicleLoader = CSVLoaderFactory.getLoader("--zps");
        vehicleLoader.loadData(vehicleFile);

        CSVLoader compositionLoader = CSVLoaderFactory.getLoader("--zk");
        compositionLoader.loadData(compositionFile);

        CSVLoader activeDaysLoader = CSVLoaderFactory.getLoader("--zod");
        activeDaysLoader.loadData(activeDaysFile);

        CSVLoader trainTimeTableLoader = CSVLoaderFactory.getLoader("--zvr");
        trainTimeTableLoader.loadData(trainTimeTableFile);

        Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);

        interactiveMode(sc);
    }

    private static void interactiveMode(Scanner sc) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        String userInput;
        while (true) {
            userInput = sc.nextLine();
            Matcher inputISPNMatcher = company.regexPatterns.inputISPNRegexPattern.matcher(userInput);
            Matcher inputISPOMatcher = company.regexPatterns.inputISPORegexPattern.matcher(userInput);
            Matcher inputISI2SMatcher = company.regexPatterns.inputISI2SRegexPattern.matcher(userInput);
            Matcher inputIKMatcher = company.regexPatterns.inputIKRegexPattern.matcher(userInput);
            Matcher inputDKMatcher = company.regexPatterns.inputDKRegexPattern.matcher(userInput);
            Matcher inputPKMatcher = company.regexPatterns.inputPKRegexPattern.matcher(userInput);
            Matcher inputIEVMatcher = company.regexPatterns.inputIEVRegexPattern.matcher(userInput);
            Matcher inputIVMatcher = company.regexPatterns.inputIVRegexPattern.matcher(userInput);
            Matcher inputIEVDMatcher = company.regexPatterns.inputIEVDRegexPattern.matcher(userInput);
            Matcher inputIVRVMatcher = company.regexPatterns.inputIVRVRegexPattern.matcher(userInput);
            Matcher inputDPKMatcher = company.regexPatterns.inputDPKRegexPattern.matcher(userInput);
            Matcher inputSVVMatcher = company.regexPatterns.inputSVVRegexPattern.matcher(userInput);
            Matcher inputDKGMatcher = company.regexPatterns.inputDKGRegexPattern.matcher(userInput);
            Matcher inputDVGMatcher = company.regexPatterns.inputDVGRegexPattern.matcher(userInput);
            Matcher inputCPVMatcher = company.regexPatterns.inputCVPRegexPattern.matcher(userInput);
            Matcher inputKKPV2SMatcher = company.regexPatterns.inputKKPV2SRegexPattern.matcher(userInput);
            Matcher inputIKKPVMatcher = company.regexPatterns.inputIKKPVRegexPattern.matcher(userInput);
            Matcher inputUKP2SMatcher = company.regexPatterns.inputUKP2SRegexPattern.matcher(userInput);
            Matcher inputPSP2SMatcher = company.regexPatterns.inputPSP2SRegexPattern.matcher(userInput);
            Matcher inputIRPSMatcher = company.regexPatterns.inputIRPSRegexPattern.matcher(userInput);
            Matcher inputUNDOMatcher = company.regexPatterns.inputUNDURegexPattern.matcher(userInput);
            switch (userInput) {
                case "IP" -> railroadTaleView(company);
                case "Q" -> {
                    sc.close();
                    System.exit(0);
                }
                default -> {
                    if (inputISPNMatcher.matches()) {
                        stationsOnRailroadTableViewN(userInput, company);
                    } else if (inputISPOMatcher.matches()) {
                        stationsOnRailroadTableViewO(userInput, company);
                    } else if (inputISI2SMatcher.matches()) {
                        stationsBetweenStationsTableView(inputISI2SMatcher);
                    } else if (inputIKMatcher.matches()) {
                        railroadCompositionTableView(userInput, company);
                    } else if (inputDKMatcher.matches()) {
                        addUser(userInput);
                    } else if (inputPKMatcher.matches()) {
                        usersTableView();
                    } else if (inputIEVMatcher.matches()) {
                        stagesForTrainTableView(userInput);
                    } else if (inputIVMatcher.matches()) {
                        trainTimeTableTableView();
                    } else if (inputIEVDMatcher.matches()) {
                        stagesForDaysTableView(userInput);
                    } else if (inputIVRVMatcher.matches()) {
                        trainScheduleTableView(userInput);
                    } else if (inputDPKMatcher.matches()) {
                        addObserverToTrain(userInput);
                    } else if (inputSVVMatcher.matches()) {
                        runSimulation(userInput);
                    } else if (inputDKGMatcher.matches()) {
                        addUserToGroup(userInput);
                    } else if (inputDVGMatcher.matches()) {
                        addTrainToGroup(userInput);
                    } else if (inputCPVMatcher.matches()) {
                        setPrices(inputCPVMatcher);
                    } else if (inputKKPV2SMatcher.matches()) {
                        createTicket(inputKKPV2SMatcher);
                    } else if (inputIKKPVMatcher.matches()) {
                        ticketsTableView(inputIKKPVMatcher);
                    } else if (inputUKP2SMatcher.matches()) {
                        ticketsComparisonTableView(inputUKP2SMatcher);
                    } else if (inputPSP2SMatcher.matches()) {
                        changeRailroadStatus(inputPSP2SMatcher);
                    } else if (inputIRPSMatcher.matches()) {
                        stagesWithStatusTableView(inputIRPSMatcher);
                    } else if (inputUNDOMatcher.matches()) {
                        company.invoker.undoLastCommand();
                    } else {
                        System.out.println("Nepoznata komanda! Pokušajte ponovno!");
                    }
                }
            }
        }
    }

    private static void ticketsComparisonTableView(Matcher inputUKP2SMatcher) {
        String startStationName = inputUKP2SMatcher.group(1).trim();
        String destinationStationName = inputUKP2SMatcher.group(2).trim();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");
        LocalDate date = LocalDate.parse(inputUKP2SMatcher.group(3).trim(), formatter);
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        LocalTime startTime = null;
        int startL = inputUKP2SMatcher.group(4).trim().length();
        int endL = inputUKP2SMatcher.group(5).trim().length();
        if (startL == 4) {
            String time = "0" + inputUKP2SMatcher.group(4).trim();
            startTime = LocalTime.parse(time);
        } else {
            startTime = LocalTime.parse(inputUKP2SMatcher.group(4).trim());
        }
        LocalTime endTime = null;
        if (endL == 4) {
            String time = "0" + inputUKP2SMatcher.group(5).trim();
            endTime = LocalTime.parse(time);
        } else {
            endTime = LocalTime.parse(inputUKP2SMatcher.group(5).trim());
        }
        String ticketType = inputUKP2SMatcher.group(6).trim();

        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        TrainComposite train = null;
        List<StationLeaf> stations = new ArrayList<>();
        List<StationLeaf> ticketStations = new ArrayList<>();
        List<Ticket> tickets = new ArrayList<>();

        int startStationIndex = 0;
        int destinationStationIndex = 0;
        int rideLength = 0;
        int departureTime = 0;
        int arrivalTime = 0;
        double basePrice = 0.0;

        boolean isTrainValid = false;

        for (TrainComposite currentTrain : company.trains) {
            train = currentTrain;
            stations = train.getStations();

            boolean isStartStationValid = false;
            boolean isDestinationStationValid = false;
            int time = 0;
            for (int i = 0; i < stations.size(); i++) {
                time += stations.get(i).getNormalTime();
                if (stations.get(i).getStationName().equals(startStationName)) {
                    startStationIndex = i;
                    departureTime = time;
                    isStartStationValid = true;
                }
                if (stations.get(i).getStationName().equals(destinationStationName)) {
                    destinationStationIndex = i;
                    arrivalTime = time;
                    isDestinationStationValid = true;
                }
            }

            if (!isStartStationValid || !isDestinationStationValid) {
            } else {
                boolean isRouteValid = true;

                if (train.getTrainDirection().equals("N")) {
                    for (int i = startStationIndex + 1; i <= destinationStationIndex; i++) {
                        if (!(stations.get(i).railroadStatus instanceof RailroadActive)) {
                            isRouteValid = false;
                        } else {
                            rideLength += stations.get(i).getRailroadLength();
                        }
                    }
                } else {
                    for (int i = startStationIndex; i < destinationStationIndex; i++) {
                        if (!(stations.get(i + 1).railroadStatusO instanceof RailroadActive)) {
                            isRouteValid = false;
                        } else {
                            rideLength += stations.get(i).getRailroadLength();
                        }

                    }
                }

                if (isRouteValid) {
                    for (int i = startStationIndex; i <= destinationStationIndex; i++) {
                        ticketStations.add(stations.get(i));
                    }
                    List<StageComposite> stages = train.getStages();
                    stages.sort(Comparator.comparing(StageComposite::getDepartureTime));

                    LocalTime rideTime = null;
                    LocalTime ticketDepartureTime = null;
                    LocalTime ticketArrivalTime = null;
                    boolean end = false;
                    String trainType = "";
                    boolean isDayValid = true;
                    boolean isTimeValid = true;

                    for (StageComposite stage : stages) {
                        if (!isDayActive(stage.getActiveDays(), dayOfWeek)) {
                            isDayValid = false;
                        } else {
                            isDayValid = true;
                            if (stage.getDepartureTime().isBefore(startTime) && stage.getDepartureTime().isAfter(endTime) &&
                                    (stage.getDepartureTime().plusHours(stage.getRideTime().getHour()).plusMinutes(stage.getRideTime().getMinute()).isAfter(endTime)) &&
                                    (stage.getDepartureTime().plusHours(stage.getRideTime().getHour()).plusMinutes(stage.getRideTime().getMinute()).isBefore(startTime))) {
                                isTimeValid = false;
                            } else {
                                rideTime = stage.getDepartureTime();
                                LocalTime lastTime = null;
                                String stageRailroad = stage.getRailroad();
                                for (int j = 0; j < stage.getStations().size(); j++) {
                                    StationLeaf currentStation = stage.getStations().get(j);
                                    if (currentStation.getStationName().equals(ticketStations.getFirst().getStationName()) &&
                                            stageRailroad.equals(ticketStations.getFirst().getRailroadMark())) {
                                        if (j != 0) {
                                            if (stage.getDirection().equals("O")) {
                                                currentStation = stage.getStations().get(j - 1);
                                            }
                                        }
                                        if (stage.getStageType().equals("N")) {
                                            rideTime = rideTime.plusMinutes(currentStation.getNormalTime());
                                        } else if (stage.getStageType().equals("U")) {
                                            rideTime = rideTime.plusMinutes(currentStation.getFastTime());
                                        } else {
                                            rideTime = rideTime.plusMinutes(currentStation.getSuperFastTime());
                                        }

                                        if (ticketStations.getFirst().getStationName().equals(stage.getStartStation().getStationName())) {
                                            ticketDepartureTime = stage.getDepartureTime();
                                        } else {
                                            ticketDepartureTime = rideTime;
                                        }

                                    } else {
                                        lastTime = rideTime;
                                        if (stage.getStageType().equals("N")) {
                                            rideTime = rideTime.plusMinutes(currentStation.getNormalTime());
                                        } else if (stage.getStageType().equals("U")) {
                                            if (currentStation.getFastTime() != null) {
                                                rideTime = rideTime.plusMinutes(currentStation.getFastTime());
                                            }
                                        } else {
                                            if (currentStation.getSuperFastTime() != null) {
                                                rideTime = rideTime.plusMinutes(currentStation.getSuperFastTime());
                                            }
                                        }
                                    }
                                    if (currentStation.getStationName().equals(ticketStations.getLast().getStationName()) &&
                                            stageRailroad.equals(ticketStations.getLast().getRailroadMark())) {
                                        if (stage.getDirection().equals("O")) {
                                            ticketArrivalTime = lastTime;
                                        } else {
                                            ticketArrivalTime = rideTime;
                                        }
                                        trainType = stage.getStageType();
                                        end = true;
                                    }
                                    if (end) {
                                        break;
                                    }
                                }
                                if (end) {
                                    break;
                                }
                            }
                        }
                    }

                    if (isDayValid && isTimeValid) {
                        basePrice = switch (trainType) {
                            case "U" -> rideLength * company.fastBasePrice;
                            case "B" -> rideLength * company.superFastBasePrice;
                            default -> rideLength * company.normalBasePrice;
                        };

                        boolean isWeekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;

                        PriceCalculationStrategy priceCalculation = switch (ticketType) {
                            case "WM" -> new PriceCalculationWeb();
                            case "V" -> new PriceCalculationInTrain();
                            default -> new PriceCalculationRegister();
                        };

                        tickets.add(addTicket(currentTrain.getTrainNumber(), trainType, startStationName, destinationStationName, date, ticketDepartureTime, ticketArrivalTime, basePrice, priceCalculation, isWeekend, company, ticketType));
                    }
                }
            }
        }

        String leftAlignFormat = "| %-8s | %-11s | %-52s | %13s | %15s | %15s | %14s | %6s | %14s | %-18s | %-22s |%n";

        System.out.format(
                "+----------+-------------+------------------------------------------------------+---------------+-----------------+-----------------+----------------+--------+----------------+--------------------+------------------------+%n");
        System.out.format(
                "| Vlak     | Vrsta vlaka | Relacija                                             | Datum polaska | Vrijeme polaska | Vrijeme dolaska | Izvorna cijena | Popust | Konačna cijena | Način kupnje karte | Datum i vrijeme kupnje |%n");
        System.out.format(
                "+----------+-------------|------------------------------------------------------+---------------+-----------------+-----------------+----------------+--------+----------------+--------------------+------------------------+%n");

        for (Ticket ticket : tickets) {
            if (ticket.getDepartureTime() != null) {
                if (ticket.getDepartureTime().isBefore(startTime) || ticket.getDepartureTime().isAfter(endTime) ||
                        ticket.getArrivalTime().isAfter(endTime)) {
                } else {
                    System.out.format(leftAlignFormat, ticket.getTrainMark(), ticket.getTrainType(),
                            ticket.getStartStationName() + " - " + ticket.getDestinationStationName(), ticket.getDateOfTravel(),
                            ticket.getDepartureTime(), ticket.getArrivalTime(), String.format("%.2f", ticket.getBaseTicketPrice()) + " €",
                            String.format("%.0f", ticket.getTicketDiscount()) + "%", String.format("%.2f", ticket.getFinalTicketPrice()) + " €",
                            ticket.getTicketPurchaseType(),
                            ticket.getTicketPurchaseDateAndTime().toLocalDate() + " " + ticket.getTicketPurchaseDateAndTime().getHour() + ":" + ticket.getTicketPurchaseDateAndTime().getMinute() + ":" + ticket.getTicketPurchaseDateAndTime().getSecond());
                    System.out.format(
                            "+----------+-------------|------------------------------------------------------+---------------+-----------------+-----------------+----------------+--------+----------------+--------------------+------------------------+%n");
                }
            }
        }
    }

    private static void stagesWithStatusTableView(Matcher inputIRPSMatcher) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        String status = inputIRPSMatcher.group(1).trim();

        if (inputIRPSMatcher.group(2) != null) {
            String railroadMark = inputIRPSMatcher.group(2).trim();
            switch (status) {
                case "K":
                    createTableFaulty(railroadMark, status);
                    break;
                case "T":
                    createTableTesting(railroadMark, status);
                    break;
                case "Z":
                    createTableClosed(railroadMark, status);
                    break;
                case "I":
                    createTableActive(railroadMark, status);
                    break;
            }
        } else {
            switch (status) {
                case "K":
                    createTableFaulty(null, status);
                    break;
                case "T":
                    createTableTesting(null, status);
                    break;
                case "Z":
                    createTableClosed(null, status);
                    break;
                case "I":
                    createTableActive(null, status);
                    break;
            }
        }
    }

    private static void createTableFaulty(String railroadMark, String status) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        List<StationLeaf> stations = new ArrayList<>();

        List<StationLeaf> stationsWithStatus = new ArrayList<>();

        String leftAlignFormat = "| %5s | %-52s | %6s |%n";

        System.out.format(
                "+-------+------------------------------------------------------+--------+%n");
        System.out.format(
                "| Pruga | Relacija                                             | Status |%n");
        System.out.format(
                "+-------+------------------------------------------------------+--------+%n");

        for (List<StationLeaf> railroad : company.railroadMap.values()) {
            stations = railroad;
            for (int i = 0; i < stations.size(); i++) {
                StationLeaf currentStation = stations.get(i);
                StationLeaf nextStation = null;

                if (i < stations.size() - 1) {
                    nextStation = stations.get(i + 1);
                }

                if (nextStation != null && nextStation.railroadStatus instanceof RailroadFaulty) {
                    stationsWithStatus.add(currentStation);
                } else {
                    if (!stationsWithStatus.isEmpty()) {
                        stationsWithStatus.add(currentStation);

                        if (railroadMark != null && railroadMark.equals(currentStation.getRailroadMark())) {
                            System.out.format(leftAlignFormat, railroadMark, stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                            System.out.format(
                                    "+-------+------------------------------------------------------+--------+%n");
                        }
                        if (railroadMark == null) {
                            System.out.format(leftAlignFormat, stationsWithStatus.getFirst().getRailroadMark(), stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                            System.out.format(
                                    "+-------+------------------------------------------------------+--------+%n");
                        }

                        stationsWithStatus.clear();
                    }
                }
            }
            boolean hasTwoTracks = false;
            for (StationLeaf station : stations) {
                if (station.getTrackNumber() == 2) {
                    hasTwoTracks = true;
                    break;
                }
            }

            if (hasTwoTracks) {
                reversedDirectionFaulty(railroadMark, status, stations.reversed(), stationsWithStatus, leftAlignFormat);
            }
        }

    }

    private static void reversedDirectionFaulty(String railroadMark, String status, List<StationLeaf> stations, List<StationLeaf> stationsWithStatus, String leftAlignFormat) {
        for (int i = 0; i < stations.size(); i++) {
            StationLeaf currentStation = stations.get(i);
            StationLeaf nextStation = null;

            if (i < stations.size() - 1) {
                nextStation = stations.get(i + 1);
            }

            if (nextStation != null && nextStation.railroadStatusO instanceof RailroadFaulty) {
                stationsWithStatus.add(currentStation);
            } else {
                if (!stationsWithStatus.isEmpty()) {
                    stationsWithStatus.add(currentStation);

                    if (railroadMark != null && railroadMark.equals(currentStation.getRailroadMark())) {
                        System.out.format(leftAlignFormat, railroadMark, stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                        System.out.format(
                                "+-------+------------------------------------------------------+--------+%n");
                    }
                    if (railroadMark == null) {
                        System.out.format(leftAlignFormat, stationsWithStatus.getFirst().getRailroadMark(), stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                        System.out.format(
                                "+-------+------------------------------------------------------+--------+%n");
                    }
                    stationsWithStatus.clear();
                }
            }
        }
    }

    private static void reversedDirectionActive(String railroadMark, String status, List<StationLeaf> stations, List<StationLeaf> stationsWithStatus, String leftAlignFormat) {
        for (int i = 0; i < stations.size(); i++) {
            StationLeaf currentStation = stations.get(i);
            StationLeaf nextStation = null;

            if (i < stations.size() - 1) {
                nextStation = stations.get(i + 1);
            }

            if (nextStation != null && nextStation.railroadStatusO instanceof RailroadActive) {
                stationsWithStatus.add(currentStation);
            } else {
                if (!stationsWithStatus.isEmpty()) {
                    stationsWithStatus.add(currentStation);

                    if (railroadMark != null && railroadMark.equals(currentStation.getRailroadMark())) {
                        System.out.format(leftAlignFormat, railroadMark, stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                        System.out.format(
                                "+-------+------------------------------------------------------+--------+%n");
                    }
                    if (railroadMark == null) {
                        System.out.format(leftAlignFormat, stationsWithStatus.getFirst().getRailroadMark(), stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                        System.out.format(
                                "+-------+------------------------------------------------------+--------+%n");
                    }
                    stationsWithStatus.clear();
                }
            }
        }
    }

    private static void reversedDirectionClosed(String railroadMark, String status, List<StationLeaf> stations, List<StationLeaf> stationsWithStatus, String leftAlignFormat) {
        for (int i = 0; i < stations.size(); i++) {
            StationLeaf currentStation = stations.get(i);
            StationLeaf nextStation = null;

            if (i < stations.size() - 1) {
                nextStation = stations.get(i + 1);
            }

            if (nextStation != null && nextStation.railroadStatusO instanceof RailroadClosed) {
                stationsWithStatus.add(currentStation);
            } else {
                if (!stationsWithStatus.isEmpty()) {
                    stationsWithStatus.add(currentStation);

                    if (railroadMark != null && railroadMark.equals(currentStation.getRailroadMark())) {
                        System.out.format(leftAlignFormat, railroadMark, stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                        System.out.format(
                                "+-------+------------------------------------------------------+--------+%n");
                    }
                    if (railroadMark == null) {
                        System.out.format(leftAlignFormat, stationsWithStatus.getFirst().getRailroadMark(), stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                        System.out.format(
                                "+-------+------------------------------------------------------+--------+%n");
                    }
                    stationsWithStatus.clear();
                }
            }
        }
    }

    private static void reversedDirectionTesting(String railroadMark, String status, List<StationLeaf> stations, List<StationLeaf> stationsWithStatus, String leftAlignFormat) {
        for (int i = 0; i < stations.size(); i++) {
            StationLeaf currentStation = stations.get(i);
            StationLeaf nextStation = null;

            if (i < stations.size() - 1) {
                nextStation = stations.get(i + 1);
            }

            if (nextStation != null && nextStation.railroadStatusO instanceof RailroadInTesting) {
                stationsWithStatus.add(currentStation);
            } else {
                if (!stationsWithStatus.isEmpty()) {
                    stationsWithStatus.add(currentStation);

                    if (railroadMark != null && railroadMark.equals(currentStation.getRailroadMark())) {
                        System.out.format(leftAlignFormat, railroadMark, stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                        System.out.format(
                                "+-------+------------------------------------------------------+--------+%n");
                    }
                    if (railroadMark == null) {
                        System.out.format(leftAlignFormat, stationsWithStatus.getFirst().getRailroadMark(), stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                        System.out.format(
                                "+-------+------------------------------------------------------+--------+%n");
                    }
                    stationsWithStatus.clear();
                }
            }
        }
    }

    private static void createTableTesting(String railroadMark, String status) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        List<StationLeaf> stations = new ArrayList<>();

        List<StationLeaf> stationsWithStatus = new ArrayList<>();

        String leftAlignFormat = "| %5s | %-52s | %6s |%n";

        System.out.format(
                "+-------+------------------------------------------------------+--------+%n");
        System.out.format(
                "| Pruga | Relacija                                             | Status |%n");
        System.out.format(
                "+-------+------------------------------------------------------+--------+%n");
        for (List<StationLeaf> railroad : company.railroadMap.values()) {
            stations = railroad;
            for (int i = 0; i < stations.size(); i++) {
                StationLeaf currentStation = stations.get(i);
                StationLeaf nextStation = null;

                if (i < stations.size() - 1) {
                    nextStation = stations.get(i + 1);
                }

                if (nextStation != null && nextStation.railroadStatus instanceof RailroadInTesting) {
                    stationsWithStatus.add(currentStation);
                } else {
                    if (!stationsWithStatus.isEmpty()) {
                        stationsWithStatus.add(currentStation);

                        if (railroadMark != null && railroadMark.equals(currentStation.getRailroadMark())) {
                            System.out.format(leftAlignFormat, railroadMark, stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                            System.out.format(
                                    "+-------+------------------------------------------------------+--------+%n");
                        }
                        if (railroadMark == null) {
                            System.out.format(leftAlignFormat, stationsWithStatus.getFirst().getRailroadMark(), stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                            System.out.format(
                                    "+-------+------------------------------------------------------+--------+%n");
                        }

                        stationsWithStatus.clear();
                    }
                }
            }

            boolean hasTwoTracks = false;
            for (StationLeaf station : stations) {
                if (station.getTrackNumber() == 2) {
                    hasTwoTracks = true;
                    break;
                }
            }

            if (hasTwoTracks) {
                reversedDirectionTesting(railroadMark, status, stations.reversed(), stationsWithStatus, leftAlignFormat);
            }
        }
    }

    private static void createTableActive(String railroadMark, String status) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        List<StationLeaf> stations = new ArrayList<>();

        List<StationLeaf> stationsWithStatus = new ArrayList<>();

        String leftAlignFormat = "| %5s | %-52s | %6s |%n";

        System.out.format(
                "+-------+------------------------------------------------------+--------+%n");
        System.out.format(
                "| Pruga | Relacija                                             | Status |%n");
        System.out.format(
                "+-------+------------------------------------------------------+--------+%n");
        for (List<StationLeaf> railroad : company.railroadMap.values()) {
            stations = railroad;
            for (int i = 0; i < stations.size(); i++) {
                StationLeaf currentStation = stations.get(i);
                StationLeaf nextStation = null;

                if (i < stations.size() - 1) {
                    nextStation = stations.get(i + 1);
                }

                if (nextStation != null && nextStation.railroadStatus instanceof RailroadActive) {
                    stationsWithStatus.add(currentStation);
                } else {
                    if (!stationsWithStatus.isEmpty()) {
                        stationsWithStatus.add(currentStation);

                        if (railroadMark != null && railroadMark.equals(currentStation.getRailroadMark())) {
                            System.out.format(leftAlignFormat, railroadMark, stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                            System.out.format(
                                    "+-------+------------------------------------------------------+--------+%n");
                        }
                        if (railroadMark == null) {
                            System.out.format(leftAlignFormat, stationsWithStatus.getFirst().getRailroadMark(), stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                            System.out.format(
                                    "+-------+------------------------------------------------------+--------+%n");
                        }

                        stationsWithStatus.clear();
                    }
                }
            }

            boolean hasTwoTracks = false;
            for (StationLeaf station : stations) {
                if (station.getTrackNumber() == 2) {
                    hasTwoTracks = true;
                    break;
                }
            }

            if (hasTwoTracks) {
                reversedDirectionActive(railroadMark, status, stations.reversed(), stationsWithStatus, leftAlignFormat);
            }
        }
    }

    private static void createTableClosed(String railroadMark, String status) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        List<StationLeaf> stations = new ArrayList<>();

        List<StationLeaf> stationsWithStatus = new ArrayList<>();

        String leftAlignFormat = "| %5s | %-52s | %6s |%n";

        System.out.format(
                "+-------+------------------------------------------------------+--------+%n");
        System.out.format(
                "| Pruga | Relacija                                             | Status |%n");
        System.out.format(
                "+-------+------------------------------------------------------+--------+%n");
        for (List<StationLeaf> railroad : company.railroadMap.values()) {
            stations = railroad;
            for (int i = 0; i < stations.size(); i++) {
                StationLeaf currentStation = stations.get(i);
                StationLeaf nextStation = null;

                if (i < stations.size() - 1) {
                    nextStation = stations.get(i + 1);
                }

                if (nextStation != null && nextStation.railroadStatus instanceof RailroadClosed) {
                    stationsWithStatus.add(currentStation);
                } else {
                    if (!stationsWithStatus.isEmpty()) {
                        stationsWithStatus.add(currentStation);

                        if (railroadMark != null && railroadMark.equals(currentStation.getRailroadMark())) {
                            System.out.format(leftAlignFormat, railroadMark, stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                            System.out.format(
                                    "+-------+------------------------------------------------------+--------+%n");
                        }
                        if (railroadMark == null) {
                            System.out.format(leftAlignFormat, stationsWithStatus.getFirst().getRailroadMark(), stationsWithStatus.getFirst().getStationName() + " - " + stationsWithStatus.getLast().getStationName(), status);

                            System.out.format(
                                    "+-------+------------------------------------------------------+--------+%n");
                        }

                        stationsWithStatus.clear();
                    }
                }
            }
            boolean hasTwoTracks = false;
            for (StationLeaf station : stations) {
                if (station.getTrackNumber() == 2) {
                    hasTwoTracks = true;
                    break;
                }
            }

            if (hasTwoTracks) {
                reversedDirectionClosed(railroadMark, status, stations.reversed(), stationsWithStatus, leftAlignFormat);
            }
        }
    }

    private static void changeRailroadStatus(Matcher inputPSP2SMatcher) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        String railroadName = inputPSP2SMatcher.group(1);
        String startStationName = inputPSP2SMatcher.group(2);
        String destinationStationName = inputPSP2SMatcher.group(3);
        String state = inputPSP2SMatcher.group(4);

        List<StationLeaf> stations = company.railroadMap.get(railroadName);

        int startIndex = 0;
        int endIndex = 0;

        for (StationLeaf station : stations) {
            if (station.getStationName().equals(startStationName)) {
                startIndex = stations.indexOf(station);
            }
            if (station.getStationName().equals(destinationStationName)) {
                endIndex = stations.indexOf(station);
            }
        }

        if (startIndex < endIndex) {
            boolean isChangeValid = true;
            for (int i = startIndex + 1; i <= endIndex; i++) {
                StationLeaf station = stations.get(i);
                switch (state) {
                    case "K":
                        if (!station.railroadStatus.changeStateToFaulty(station, true)) {
                            isChangeValid = false;
                        }
                        break;
                    case "T":
                        if (!station.railroadStatus.changeStateToTest(station, true)) {
                            isChangeValid = false;
                        }
                        break;
                    case "I":
                        if (!station.railroadStatus.changeStateToActive(station, true)) {
                            isChangeValid = false;
                        }
                        break;
                    case "Z":
                        if (!station.railroadStatus.changeStateToClosed(station, true)) {
                            isChangeValid = false;
                        }
                        break;
                }
            }
            if (isChangeValid) {
                switch (state) {
                    case "I":
                        changeStatusToActive(startIndex, endIndex, railroadName, true);
                        System.out.println("Status pruge " + railroadName + " na relaciji " + startStationName + " - " + destinationStationName + " promijenjen je u " + state + ".");
                        break;
                    case "K":
                        changeStatusToFaulty(startIndex, endIndex, railroadName, true);
                        System.out.println("Status pruge " + railroadName + " na relaciji " + startStationName + " - " + destinationStationName + " promijenjen je u " + state + ".");
                        break;
                    case "T":
                        changeStatusToInTesting(startIndex, endIndex, railroadName, true);
                        System.out.println("Status pruge " + railroadName + " na relaciji " + startStationName + " - " + destinationStationName + " promijenjen je u " + state + ".");
                        break;
                    case "Z":
                        changeStatusToClosed(startIndex, endIndex, railroadName, true);
                        System.out.println("Status pruge " + railroadName + " na relaciji " + startStationName + " - " + destinationStationName + " promijenjen je u " + state + ".");
                        break;
                }
            } else {
                System.out.println("GREŠKA - Prijelaz u stanje " + state + " nije dozvoljen za ovu relaciju!");
            }
        } else {
            for (int i = 0; i < stations.size(); i++) {
                if (stations.reversed().get(i).getStationName().equals(startStationName)) {
                    startIndex = i;
                }
                if (stations.reversed().get(i).getStationName().equals(destinationStationName)) {
                    endIndex = i;
                }
            }

            boolean isChangeValid = true;
            for (int i = startIndex + 1; i <= endIndex; i++) {
                StationLeaf station = stations.reversed().get(i);
                switch (state) {
                    case "K":
                        if (!station.railroadStatusO.changeStateToFaulty(station, false)) {
                            isChangeValid = false;
                        }
                        break;
                    case "T":
                        if (!station.railroadStatusO.changeStateToTest(station, false)) {
                            isChangeValid = false;
                        }
                        break;
                    case "I":
                        if (!station.railroadStatusO.changeStateToActive(station, false)) {
                            isChangeValid = false;
                        }
                        break;
                    case "Z":
                        if (!station.railroadStatusO.changeStateToClosed(station, false)) {
                            isChangeValid = false;
                        }
                        break;
                }
            }

            if (isChangeValid) {
                switch (state) {
                    case "I":
                        changeStatusToActive(startIndex, endIndex, railroadName, false);
                        System.out.println("Status pruge " + railroadName + " na relaciji " + startStationName + " - " + destinationStationName + " promijenjen je u " + state + ".");
                        break;
                    case "K":
                        changeStatusToFaulty(startIndex, endIndex, railroadName, false);
                        System.out.println("Status pruge " + railroadName + " na relaciji " + startStationName + " - " + destinationStationName + " promijenjen je u " + state + ".");
                        break;
                    case "T":
                        changeStatusToInTesting(startIndex, endIndex, railroadName, false);
                        System.out.println("Status pruge " + railroadName + " na relaciji " + startStationName + " - " + destinationStationName + " promijenjen je u " + state + ".");
                        break;
                    case "Z":
                        changeStatusToClosed(startIndex, endIndex, railroadName, false);
                        System.out.println("Status pruge " + railroadName + " na relaciji " + startStationName + " - " + destinationStationName + " promijenjen je u " + state + ".");
                        break;
                }
            } else {
                System.out.println("GREŠKA - Prijelaz u stanje " + state + " nije dozvoljen za ovu relaciju!");
            }
        }
    }

    private static void changeStatusToActive(int start, int end, String railroadName, boolean isDirectionNormal) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();

        for (int i = start + 1; i <= end; i++) {
            if (isDirectionNormal) {
                StationLeaf station = company.railroadMap.get(railroadName).get(i);
                company.railroadMap.get(railroadName).get(i).railroadStatus.changeStateToActive(station, isDirectionNormal);
                if (company.railroadMap.get(railroadName).get(i).getTrackNumber() == 1) {
                    company.railroadMap.get(railroadName).get(i - 1).railroadStatusO.changeStateToActive(station, !isDirectionNormal);
                }
            } else {
                StationLeaf station = company.railroadMap.get(railroadName).reversed().get(i);
                company.railroadMap.get(railroadName).reversed().get(i).railroadStatusO.changeStateToActive(station, isDirectionNormal);
                if (company.railroadMap.get(railroadName).reversed().get(i).getTrackNumber() == 1) {
                    company.railroadMap.get(railroadName).reversed().get(i - 1).railroadStatus.changeStateToActive(station, !isDirectionNormal);
                }
            }
        }
    }

    private static void changeStatusToInTesting(int start, int end, String railroadName, boolean isDirectionNormal) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();

        for (int i = start + 1; i <= end; i++) {
            if (isDirectionNormal) {
                StationLeaf station = company.railroadMap.get(railroadName).get(i);
                company.railroadMap.get(railroadName).get(i).railroadStatus.changeStateToTest(station, isDirectionNormal);
                if (company.railroadMap.get(railroadName).get(i).getTrackNumber() == 1) {
                    company.railroadMap.get(railroadName).get(i - 1).railroadStatusO.changeStateToTest(station, !isDirectionNormal);
                }
            } else {
                StationLeaf station = company.railroadMap.get(railroadName).reversed().get(i);
                company.railroadMap.get(railroadName).reversed().get(i).railroadStatusO.changeStateToTest(station, isDirectionNormal);
                if (company.railroadMap.get(railroadName).reversed().get(i).getTrackNumber() == 1) {
                    company.railroadMap.get(railroadName).reversed().get(i - 1).railroadStatus.changeStateToTest(station, !isDirectionNormal);
                }
            }
        }
    }

    private static void changeStatusToFaulty(int start, int end, String railroadName, boolean isDirectionNormal) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();

        for (int i = start + 1; i <= end; i++) {
            if (isDirectionNormal) {
                StationLeaf station = company.railroadMap.get(railroadName).get(i);
                company.railroadMap.get(railroadName).get(i).railroadStatus.changeStateToFaulty(station, isDirectionNormal);
                if (company.railroadMap.get(railroadName).get(i).getTrackNumber() == 1) {
                    company.railroadMap.get(railroadName).get(i - 1).railroadStatusO.changeStateToFaulty(station, !isDirectionNormal);
                }
            } else {
                StationLeaf station = company.railroadMap.get(railroadName).reversed().get(i);
                company.railroadMap.get(railroadName).reversed().get(i).railroadStatusO.changeStateToFaulty(station, isDirectionNormal);
                if (company.railroadMap.get(railroadName).reversed().get(i).getTrackNumber() == 1) {
                    company.railroadMap.get(railroadName).reversed().get(i - 1).railroadStatus.changeStateToFaulty(station, !isDirectionNormal);
                }
            }
        }
    }

    private static void changeStatusToClosed(int start, int end, String railroadName, boolean isDirectionNormal) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();

        for (int i = start + 1; i <= end; i++) {
            if (isDirectionNormal) {
                StationLeaf station = company.railroadMap.get(railroadName).get(i);
                company.railroadMap.get(railroadName).get(i).railroadStatus.changeStateToClosed(station, isDirectionNormal);
                if (company.railroadMap.get(railroadName).get(i).getTrackNumber() == 1) {
                    company.railroadMap.get(railroadName).get(i - 1).railroadStatusO.changeStateToClosed(station, !isDirectionNormal);
                }
            } else {
                StationLeaf station = company.railroadMap.get(railroadName).reversed().get(i);
                company.railroadMap.get(railroadName).reversed().get(i).railroadStatusO.changeStateToClosed(station, isDirectionNormal);
                if (company.railroadMap.get(railroadName).reversed().get(i).getTrackNumber() == 1) {
                    company.railroadMap.get(railroadName).reversed().get(i - 1).railroadStatus.changeStateToClosed(station, !isDirectionNormal);
                }
            }
        }
    }

    private static void ticketsTableView(Matcher inputIKKPVMatcher) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        List<Object> ticketMementos = company.ticketCaretaker.getAllMementos();
        if (inputIKKPVMatcher.group(1) != null) {
            int ticketIndex = Integer.parseInt(inputIKKPVMatcher.group(1).trim());
            if (ticketMementos.size() <= ticketIndex) {
                System.out.println("Greška - Karta pod rednim brojem " + ticketIndex + " ne postoji!");
            } else {
                Ticket ticket = new Ticket();
                Object ticketMemento = company.ticketCaretaker.getMemento(ticketIndex - 1);
                ticket.setMemento(ticketMemento);
                displayTicket(ticket);
            }
        } else {

            if (ticketMementos.isEmpty()) {
                System.out.println("Greška - Ne postoji nijedna spremljena karta!");
            } else {

                String leftAlignFormat = "| %-8s | %-11s | %-52s | %13s | %15s | %15s | %14s | %6s | %14s | %-18s | %-22s |%n";

                System.out.format(
                        "+----------+-------------+------------------------------------------------------+---------------+-----------------+-----------------+----------------+--------+----------------+--------------------+------------------------+%n");
                System.out.format(
                        "| Vlak     | Vrsta vlaka | Relacija                                             | Datum polaska | Vrijeme polaska | Vrijeme dolaska | Izvorna cijena | Popust | Konačna cijena | Način kupnje karte | Datum i vrijeme kupnje |%n");
                System.out.format(
                        "+----------+-------------|------------------------------------------------------+---------------+-----------------+-----------------+----------------+--------+----------------+--------------------+------------------------+%n");

                for (Object memento : ticketMementos) {
                    Ticket ticket = new Ticket();
                    ticket.setMemento(memento);

                    System.out.format(leftAlignFormat, ticket.getTrainMark(), ticket.getTrainType(),
                            ticket.getStartStationName() + " - " + ticket.getDestinationStationName(), ticket.getDateOfTravel(),
                            ticket.getDepartureTime(), ticket.getArrivalTime(), String.format("%.2f", ticket.getBaseTicketPrice()) + " €",
                            String.format("%.0f", ticket.getTicketDiscount()) + "%", String.format("%.2f", ticket.getFinalTicketPrice()) + " €",
                            ticket.getTicketPurchaseType(),
                            ticket.getTicketPurchaseDateAndTime().toLocalDate() + " " + ticket.getTicketPurchaseDateAndTime().getHour() + ":" + ticket.getTicketPurchaseDateAndTime().getMinute() + ":" + ticket.getTicketPurchaseDateAndTime().getSecond());
                    System.out.format(
                            "+----------+-------------|------------------------------------------------------+---------------+-----------------+-----------------+----------------+--------+----------------+--------------------+------------------------+%n");

                }

            }
        }

    }

    private static void createTicket(Matcher inputKKPV2SMatcher) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        TrainComposite train = null;
        List<StationLeaf> stations = new ArrayList<>();
        List<StationLeaf> ticketStations = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

        int startStationIndex = 0;
        int destinationStationIndex = 0;
        int rideLength = 0;
        int departureTime = 0;
        int arrivalTime = 0;
        double basePrice = 0.0;

        String trainMark = inputKKPV2SMatcher.group(1).trim();
        String startStationName = inputKKPV2SMatcher.group(2).trim();
        String destinationStationName = inputKKPV2SMatcher.group(3).trim();
        LocalDate date = LocalDate.parse(inputKKPV2SMatcher.group(4).trim(), formatter);
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        String type = inputKKPV2SMatcher.group(5).trim();

        boolean isTrainValid = false;

        for (int i = 0; i < company.trains.size(); i++) {
            if (company.trains.get(i).getTrainNumber().equals(trainMark)) {
                train = company.trains.get(i);
                stations = train.getStations();
                isTrainValid = true;
                break;
            }
        }

        if (!isTrainValid) {
            System.out.println("Greška - Vlak " + trainMark + " ne postoji!");
        } else {
            boolean isStartStationValid = false;
            boolean isDestinationStationValid = false;
            int time = 0;
            for (int i = 0; i < stations.size(); i++) {
                time += stations.get(i).getNormalTime();
                if (stations.get(i).getStationName().equals(startStationName)) {
                    startStationIndex = i;
                    departureTime = time;
                    isStartStationValid = true;
                }
                if (stations.get(i).getStationName().equals(destinationStationName)) {
                    destinationStationIndex = i;
                    arrivalTime = time;
                    isDestinationStationValid = true;
                }
            }

            if (!isStartStationValid || !isDestinationStationValid) {
                System.out.println("Greška - Vlak " + trainMark + " ne prometuje na relaciji " + startStationName + " - " + destinationStationName + "!");
            } else {
                boolean isRouteValid = true;

                if (train.getTrainDirection().equals("N")) {
                    for (int i = startStationIndex + 1; i <= destinationStationIndex; i++) {
                        if (!(stations.get(i).railroadStatus instanceof RailroadActive)) {
                            isRouteValid = false;
                        } else {
                            rideLength += stations.get(i).getRailroadLength();
                        }
                    }
                } else {
                    for (int i = startStationIndex; i < destinationStationIndex; i++) {
                        if (!(stations.get(i + 1).railroadStatusO instanceof RailroadActive)) {
                            isRouteValid = false;
                        } else {
                            rideLength += stations.get(i).getRailroadLength();
                        }

                    }
                }

                if (isRouteValid) {
                    for (int i = startStationIndex; i <= destinationStationIndex; i++) {
                        ticketStations.add(stations.get(i));
                    }
                    List<StageComposite> stages = train.getStages();
                    stages.sort(Comparator.comparing(StageComposite::getDepartureTime));

                    LocalTime rideTime = null;
                    LocalTime ticketDepartureTime = null;
                    LocalTime ticketArrivalTime = null;
                    boolean end = false;
                    String trainType = "";
                    boolean isDayValid = true;

                    for (StageComposite stage : stages) {
                        if (!isDayActive(stage.getActiveDays(), dayOfWeek)) {
                            isDayValid = false;
                        } else {
                            isDayValid = true;
                            rideTime = stage.getDepartureTime();
                            LocalTime lastTime = null;
                            String stageRailroad = stage.getRailroad();
                            for (int j = 0; j < stage.getStations().size(); j++) {
                                StationLeaf currentStation = stage.getStations().get(j);
                                if (currentStation.getStationName().equals(ticketStations.getFirst().getStationName()) &&
                                        stageRailroad.equals(ticketStations.getFirst().getRailroadMark())) {
                                    if (j != 0) {
                                        if (stage.getDirection().equals("O")) {
                                            currentStation = stage.getStations().get(j - 1);
                                        }
                                    }
                                    if (stage.getStageType().equals("N")) {
                                        rideTime = rideTime.plusMinutes(currentStation.getNormalTime());
                                    } else if (stage.getStageType().equals("U")) {
                                        rideTime = rideTime.plusMinutes(currentStation.getFastTime());
                                    } else {
                                        rideTime = rideTime.plusMinutes(currentStation.getSuperFastTime());
                                    }

                                    if (ticketStations.getFirst().getStationName().equals(stage.getStartStation().getStationName())) {
                                        ticketDepartureTime = stage.getDepartureTime();
                                    } else {
                                        ticketDepartureTime = rideTime;
                                    }

                                } else {
                                    lastTime = rideTime;
                                    if (stage.getStageType().equals("N")) {
                                        rideTime = rideTime.plusMinutes(currentStation.getNormalTime());
                                    } else if (stage.getStageType().equals("U")) {
                                        rideTime = rideTime.plusMinutes(currentStation.getFastTime());
                                    } else {
                                        rideTime = rideTime.plusMinutes(currentStation.getSuperFastTime());
                                    }
                                }
                                if (currentStation.getStationName().equals(ticketStations.getLast().getStationName()) &&
                                        stageRailroad.equals(ticketStations.getLast().getRailroadMark())) {
                                    if (stage.getDirection().equals("O")) {
                                        ticketArrivalTime = lastTime;
                                    } else {
                                        ticketArrivalTime = rideTime;
                                    }
                                    trainType = stage.getStageType();
                                    end = true;
                                }
                                if (end) {
                                    break;
                                }
                            }
                            if (end) {
                                break;
                            }
                        }
                    }

                    if (isDayValid) {
                        basePrice = switch (trainType) {
                            case "U" -> rideLength * company.fastBasePrice;
                            case "B" -> rideLength * company.superFastBasePrice;
                            default -> rideLength * company.normalBasePrice;
                        };

                        boolean isWeekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;

                        PriceCalculationStrategy priceCalculation = switch (type) {
                            case "WM" -> new PriceCalculationWeb();
                            case "V" -> new PriceCalculationInTrain();
                            default -> new PriceCalculationRegister();
                        };

                        saveTicket(trainMark, trainType, startStationName, destinationStationName, date, ticketDepartureTime, ticketArrivalTime, basePrice, priceCalculation, isWeekend, company, type);
                    } else {
                        System.out.println("Greška - vlak " + trainMark + " ne prometuje na relaciji " + startStationName + " - " + destinationStationName + " na " + dayOfWeek + "!");
                    }
                } else {
                    System.out.println("Greška - pruga na relaciji " + startStationName + " - " + destinationStationName + " nije u funkciji!");
                }
            }
        }
    }

    private static void saveTicket(String trainMark, String trainType, String startStationName, String destinationStationName, LocalDate date, LocalTime ticketDepartureTime, LocalTime ticketArrivalTime, double basePrice, PriceCalculationStrategy priceCalculation, boolean isWeekend, RailroadTransportationCompany company, String type) {
        Ticket ticket = new Ticket();

        ticket.setTrainMark(trainMark);
        ticket.setTrainType(trainType);
        ticket.setStartStationName(startStationName);
        ticket.setDestinationStationName(destinationStationName);
        ticket.setDateOfTravel(date);
        ticket.setDepartureTime(ticketDepartureTime);
        ticket.setArrivalTime(ticketArrivalTime);
        ticket.setBaseTicketPrice(basePrice);
        ticket.setFinalTicketPrice(priceCalculation.calculatePrice(basePrice, isWeekend, company.weekendDiscount, company.webDiscount, company.trainPenalty));
        ticket.setTicketDiscount(100 - (ticket.getFinalTicketPrice() / ticket.getBaseTicketPrice() * 100));
        ticket.setTicketPurchaseType(type);
        ticket.setTicketPurchaseDateAndTime(LocalDateTime.now());

        TicketPurchaseCommand ticketPurchaseCommand = new TicketPurchaseCommand(ticket);
        company.invoker.executeCommand(ticketPurchaseCommand);

        displayTicket(ticket);
    }

    private static Ticket addTicket(String trainMark, String trainType, String startStationName, String destinationStationName, LocalDate date, LocalTime ticketDepartureTime, LocalTime ticketArrivalTime, double basePrice, PriceCalculationStrategy priceCalculation, boolean isWeekend, RailroadTransportationCompany company, String type) {
        Ticket ticket = new Ticket();

        ticket.setTrainMark(trainMark);
        ticket.setTrainType(trainType);
        ticket.setStartStationName(startStationName);
        ticket.setDestinationStationName(destinationStationName);
        ticket.setDateOfTravel(date);
        ticket.setDepartureTime(ticketDepartureTime);
        ticket.setArrivalTime(ticketArrivalTime);
        ticket.setBaseTicketPrice(basePrice);
        ticket.setFinalTicketPrice(priceCalculation.calculatePrice(basePrice, isWeekend, company.weekendDiscount, company.webDiscount, company.trainPenalty));
        ticket.setTicketDiscount(100 - (ticket.getFinalTicketPrice() / ticket.getBaseTicketPrice() * 100));
        ticket.setTicketPurchaseType(type);
        ticket.setTicketPurchaseDateAndTime(LocalDateTime.now());

        return ticket;
    }

    private static void displayTicket(Ticket ticket) {
        System.out.println("------------------------------------------------------");
        System.out.println("Kupljena karta");
        System.out.println("------------------------------------------------------");
        System.out.println("Vlak: " + ticket.getTrainMark() + " (" + ticket.getTrainType() + ")");
        System.out.println("Relacija: " + ticket.getStartStationName() + " - " + ticket.getDestinationStationName());
        System.out.println("Datum polaska: " + ticket.getDateOfTravel());
        System.out.println("Vrijeme polaska: " + ticket.getDepartureTime());
        System.out.println("Vrijeme dolaska: " + ticket.getArrivalTime());
        System.out.println("Izvorna cijena: " + String.format("%.2f", ticket.getBaseTicketPrice()) + " €");
        System.out.println("Popust: " + String.format("%.0f", ticket.getTicketDiscount()) + "%");
        System.out.println("Konačna cijena: " + String.format("%.2f", ticket.getFinalTicketPrice()) + " €");
        System.out.println("Način kupnje karte: " + ticket.getTicketPurchaseType());
        System.out.println("Datum i vrijeme kupnje: " + ticket.getTicketPurchaseDateAndTime().toLocalDate() + " " + ticket.getTicketPurchaseDateAndTime().getHour() + ":" + ticket.getTicketPurchaseDateAndTime().getMinute() + ":" + ticket.getTicketPurchaseDateAndTime().getSecond());
        System.out.println("------------------------------------------------------");
    }

    public static List<DayOfWeek> convertToDaysOfWeek(String activeDays) {
        Map<String, DayOfWeek> daysMapping = new HashMap<>();
        daysMapping.put("Po", DayOfWeek.MONDAY);
        daysMapping.put("U", DayOfWeek.TUESDAY);
        daysMapping.put("Sr", DayOfWeek.WEDNESDAY);
        daysMapping.put("Č", DayOfWeek.THURSDAY);
        daysMapping.put("Pe", DayOfWeek.FRIDAY);
        daysMapping.put("Su", DayOfWeek.SATURDAY);
        daysMapping.put("N", DayOfWeek.SUNDAY);

        List<DayOfWeek> result = new ArrayList<>();

        int i = 0;
        while (i < activeDays.length()) {
            String day;
            if (i + 1 < activeDays.length() && daysMapping.containsKey(activeDays.substring(i, i + 2))) {
                day = activeDays.substring(i, i + 2);
                i += 2;
            } else {
                day = activeDays.substring(i, i + 1);
                i++;
            }

            if (daysMapping.containsKey(day)) {
                result.add(daysMapping.get(day));
            }
        }

        return result;
    }

    public static boolean isDayActive(String activeDays, DayOfWeek dayToCheck) {
        List<DayOfWeek> daysOfWeek = convertToDaysOfWeek(activeDays);
        return daysOfWeek.contains(dayToCheck);
    }

    private static void setPrices(Matcher inputCPVMatcher) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();

        company.normalBasePrice = Double.parseDouble(inputCPVMatcher.group(1).trim().replace(",", "."));
        company.fastBasePrice = Double.parseDouble(inputCPVMatcher.group(2).trim().replace(",", "."));
        company.superFastBasePrice = Double.parseDouble(inputCPVMatcher.group(3).trim().replace(",", "."));
        company.weekendDiscount = Double.parseDouble(inputCPVMatcher.group(4).trim().replace(",", "."));
        company.webDiscount = Double.parseDouble(inputCPVMatcher.group(5).trim().replace(",", "."));
        company.trainPenalty = Double.parseDouble(inputCPVMatcher.group(6).trim().replace(",", "."));

        String leftAlignFormat = "| %22s | %21s | %18s | %15s | %16s | %15s |%n";

        System.out.format(
                "+------------------------+-----------------------+--------------------+-----------------+------------------+-----------------+%n");
        System.out.format(
                "| Cijena - Normalni vlak | Cijena - Ubrzani vlak | Cijena - Brzi vlak | Popust - Vikend | Popust - Web/Mob | Uvećanje - Vlak |%n");
        System.out.format(
                "+------------------------+-----------------------+--------------------+-----------------+------------------+-----------------+%n");

        System.out.format(leftAlignFormat, company.normalBasePrice + " €/km", company.fastBasePrice + " €/km", company.superFastBasePrice + " €/km",
                company.weekendDiscount + "%", company.webDiscount + "%", company.trainPenalty + "%");

        System.out.format(
                "+------------------------+-----------------------+--------------------+-----------------+------------------+-----------------+%n");
    }

    private static void addUserToGroup(String userInput) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        User user;

        String input = userInput.substring(4);

        String[] split = input.split("-");

        String userName = split[0].trim();
        String group = split[1].trim();


        if (company.users.containsKey(userName)) {
            user = company.users.get(userName);
            company.mediator.addUserToGroup(group, user);
        } else {
            System.out.println("Korisnik " + userName + " ne postoji.");
        }
    }

    private static void addTrainToGroup(String userInput) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        AtomicReference<TrainComposite> chosenTrain = new AtomicReference<>();
        AtomicReference<Boolean> isTrainValid = new AtomicReference<>(false);

        String input = userInput.substring(4);

        String[] split = input.split("-");

        String trainMark = split[0].trim();
        String group = split[1].trim();

        company.trains.forEach(train -> {
            if (train.getTrainNumber().equals(trainMark)) {
                isTrainValid.set(true);
                chosenTrain.set(train);
            }
        });

        if (isTrainValid.get()) {
            company.mediator.addTrainToGroup(group, chosenTrain.get());
        } else {
            System.out.println("vlak " + trainMark + " ne postoji.");
        }
    }

    private static void runSimulation(String userInput) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        String input = userInput.substring(4);
        String trainName = input.split("-")[0].trim();
        Integer coefficient = Integer.parseInt(input.split("-")[2].trim());

        AtomicReference<TrainComposite> chosenTrain = new AtomicReference<>();

        company.trains.forEach(train -> {
            if (train.getTrainNumber().equals(trainName)) {
                chosenTrain.set(train);
            }
        });

        TrainSimulation simulation = new TrainSimulation(chosenTrain.get(), coefficient);
        simulation.startSimulation();
    }

    private static void addObserverToTrain(String userInput) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        String input = userInput.substring(4);
        String userName = input.split("-")[0].trim();
        String trainName = input.split("-")[1].trim();
        String stationName;
        AtomicReference<Boolean> isTrainValid = new AtomicReference<>(false);
        AtomicReference<Boolean> isStationValid = new AtomicReference<>(false);
        User user;

        if (input.split("-").length == 3) {
            stationName = input.split("-")[2].trim();
        } else {
            stationName = "";
        }

        if (company.users.containsKey(userName)) {
            user = company.users.get(userName);
            company.trains.forEach(train -> {
                if (train.getTrainNumber().equals(trainName)) {
                    isTrainValid.set(true);
                    train.addObserver(user);
                }
            });
            if (!isTrainValid.get()) {
                System.out.println("Vlak " + trainName + " ne postoji!");
            } else {
                if (!stationName.isEmpty()) {
                    company.trains.forEach(train -> {
                        if (train.getTrainNumber().equals(trainName)) {
                            train.getStations().forEach(station -> {
                                if (station.getStationName().equals(stationName)) {
                                    isStationValid.set(true);
                                    station.addObserver(user);
                                }
                            });
                        }
                    });

                    if (!isStationValid.get()) {
                        System.out.println("Stanica " + stationName + " ne postoji!");
                    }
                }
            }
        } else {
            System.out.println("Korisnik " + userName + " ne postoji!");
        }
    }

    private static void trainScheduleTableView(String userInput) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();

        AtomicReference<TrainComposite> chosenTrain = new AtomicReference<>();

        String trainName = userInput.substring(5);

        company.trains.forEach(train -> {
            if (train.getTrainNumber().equals(trainName)) {
                chosenTrain.set(train);
            }
        });

        if (chosenTrain.get() != null) {

            List<StationLeaf> routeStations = new ArrayList<>();
            LocalTime startTime;

            String leftAlignFormat = "| %-12s | %-12s | %-30s | %15s | %15s |%n";

            System.out.format(
                    "+--------------+--------------+--------------------------------+-----------------+-----------------+%n");
            System.out.format(
                    "| Oznaka vlaka | Oznaka pruge | Željeznička stanica            | Vrijeme polaska | Broj kilometara |%n");
            System.out.format(
                    "+--------------+--------------+--------------------------------+-----------------+-----------------+%n");

            List<StageComposite> stages = new ArrayList<>();
            stages = chosenTrain.get().getStages();

            stages.sort(Comparator.comparing(StageComposite::getDepartureTime));

            startTime = stages.getFirst().getDepartureTime();

            Integer distance = 0;
            LocalTime departureTime = startTime;

            for (StageComposite stage : stages) {
                for (int i = 0; i < stage.getStations().size(); i++) {
                    StationLeaf currentStation = stage.getStations().get(i);
                    if (i != 0) {
                        if (stage.getDirection().equals("N")) {
                            distance += currentStation.getRailroadLength();

                            if (stage.getStageType().equals("N")) {
                                departureTime = departureTime.plusMinutes(currentStation.getNormalTime());
                            } else if (stage.getStageType().equals("U")) {
                                departureTime = departureTime.plusMinutes(currentStation.getFastTime());
                            } else {
                                departureTime = departureTime.plusMinutes(currentStation.getSuperFastTime());
                            }
                        } else {
                            StationLeaf currentStationO = stage.getStations().get(i - 1);
                            distance += currentStationO.getRailroadLength();

                            if (stage.getStageType().equals("N")) {
                                departureTime = departureTime.plusMinutes(currentStationO.getNormalTime());
                            } else if (stage.getStageType().equals("U")) {
                                departureTime = departureTime.plusMinutes(currentStationO.getFastTime());
                            } else {
                                departureTime = departureTime.plusMinutes(currentStationO.getSuperFastTime());
                            }
                        }
                    }
                    System.out.format(leftAlignFormat, trainName, currentStation.getRailroadMark(), currentStation.getStationName(), departureTime, distance);
                }
            }

            System.out.format(
                    "+--------------+--------------+--------------------------------+-----------------+-----------------+%n");

        } else {
            System.out.println("Odabrani vlak nema vozni red ili nema valjani vozni red!");
        }
    }

    private static void stagesForDaysTableView(String days) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();

        String leftAlignFormat = "| %-12s | %-12s | %-30s | %-30s | %15s | %15s | %-20s |%n";

        String transportDays = days.substring(5);


        System.out.format(
                "+--------------+--------------+--------------------------------+--------------------------------+-----------------+-----------------+----------------------+%n");
        System.out.format(
                "| Oznaka vlaka | Oznaka pruge | Polazna stanica                | Odredišna stanica              | Vrijeme polaska | Vrijeme dolaska | Dani prometovanja    |%n");
        System.out.format(
                "+--------------+--------------+--------------------------------+--------------------------------+-----------------+-----------------+----------------------+%n");

        company.trains.forEach(train -> {

            List<StageComposite> stages = new ArrayList<>();
            stages = train.getStages();

            stages.sort(Comparator.comparing(StageComposite::getDepartureTime));

            stages.forEach(stage -> {
                if (checkDays(stage.getActiveDays(), transportDays)) {
                    Duration durationDeparture = Duration.between(LocalTime.MIDNIGHT, stage.getDepartureTime());
                    Duration durationRideTime = Duration.between(LocalTime.MIDNIGHT, stage.getRideTime());

                    Duration durationArrival = durationDeparture.plus(durationRideTime);

                    LocalTime arrivalTime = LocalTime.MIDNIGHT.plus(durationArrival);

                    List<StationLeaf> stations = stage.getStations();

                    System.out.format(leftAlignFormat, train.getTrainNumber(), stage.getRailroad(), stage.getStartStation().getStationName(), stage.getEndStation().getStationName(), stage.getDepartureTime().toString().trim(), arrivalTime.toString().trim(), stage.getActiveDays());
                }
            });

        });

        System.out.format(
                "+--------------+--------------+--------------------------------+--------------------------------+-----------------+-----------------+----------------------+%n");

    }

    private static boolean checkDays(String activeDays, String transportDays) {
        String[] days = new String[]{"Po", "U", "Sr", "Č", "Pe", "Su", "N"};

        for (String day : days) {
            if (transportDays.contains(day)) {
                if (!activeDays.contains(day)) {
                    return false;
                }
            }
        }

        return true;
    }

    private static void trainTimeTableTableView() {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        AtomicReference<Integer> tripLength = new AtomicReference<>(0);
        AtomicReference<String> startStation = new AtomicReference<>("");
        AtomicReference<String> endStation = new AtomicReference<>("");
        AtomicReference<LocalTime> departureTime = new AtomicReference<>();
        AtomicReference<LocalTime> arrivalTime = new AtomicReference<>();

        String leftAlignFormat = "| %-12s | %-30s | %-30s | %15s | %15s | %15s |%n";

        System.out.format(
                "+--------------+--------------------------------+--------------------------------+-----------------+-----------------+-----------------+%n");
        System.out.format(
                "| Oznaka vlaka | Polazna stanica                | Odredišna stanica              | Vrijeme polaska | Vrijeme dolaska | Broj kilometara |%n");
        System.out.format(
                "+--------------+--------------------------------+--------------------------------+-----------------+-----------------+-----------------+%n");


        company.trains.forEach(train -> {
            List<StageComposite> stages = new ArrayList<>();
            stages = train.getStages();

            stages.sort(Comparator.comparing(StageComposite::getDepartureTime));

            stages.forEach(stage -> {
                tripLength.updateAndGet(v -> v + getStageLength(stage.getStations()));
            });

            startStation.set(stages.getFirst().getStartStation().getStationName());
            endStation.set(stages.getLast().getEndStation().getStationName());
            departureTime.set(stages.getFirst().getDepartureTime());

            StageComposite lastStage = stages.getLast();

            Duration durationDeparture = Duration.between(LocalTime.MIDNIGHT, lastStage.getDepartureTime());
            Duration durationRideTime = Duration.between(LocalTime.MIDNIGHT, lastStage.getRideTime());

            Duration durationArrival = durationDeparture.plus(durationRideTime);

            arrivalTime.set(LocalTime.MIDNIGHT.plus(durationArrival));

            System.out.format(leftAlignFormat, train.getTrainNumber(), startStation.get(), endStation.get(), departureTime.get(), arrivalTime.get(), tripLength);

            tripLength.set(0);
        });

        System.out.format(
                "+--------------+--------------------------------+--------------------------------+-----------------+-----------------+-----------------+%n");

    }

    private static void stagesForTrainTableView(String trainNameString) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();

        AtomicReference<TrainComposite> chosenTrain = new AtomicReference<>();

        String trainName = trainNameString.substring(4);

        company.trains.forEach(train -> {
            if (train.getTrainNumber().equals(trainName)) {
                chosenTrain.set(train);
            }
        });

        if (chosenTrain.get() != null) {
            String leftAlignFormat = "| %-12s | %-12s | %-30s | %-30s | %15s | %15s | %15s | %-20s |%n";

            System.out.format(
                    "+--------------+--------------+--------------------------------+--------------------------------+-----------------+-----------------+-----------------+----------------------+%n");
            System.out.format(
                    "| Oznaka vlaka | Oznaka pruge | Polazna stanica                | Odredišna stanica              | Vrijeme polaska | Vrijeme dolaska | Broj kilometara | Dani prometovanja    |%n");
            System.out.format(
                    "+--------------+--------------+--------------------------------+--------------------------------+-----------------+-----------------+-----------------+----------------------+%n");


            List<StageComposite> stages = new ArrayList<>();
            stages = chosenTrain.get().getStages();

            stages.sort(Comparator.comparing(StageComposite::getDepartureTime));

            stages.forEach(stage -> {
                Duration durationDeparture = Duration.between(LocalTime.MIDNIGHT, stage.getDepartureTime());
                Duration durationRideTime = Duration.between(LocalTime.MIDNIGHT, stage.getRideTime());

                Duration durationArrival = durationDeparture.plus(durationRideTime);

                LocalTime arrivalTime = LocalTime.MIDNIGHT.plus(durationArrival);

                List<StationLeaf> stations = stage.getStations();

                Integer stageLength = getStageLength(stations);

                System.out.format(leftAlignFormat, chosenTrain.get().getTrainNumber(), stage.getRailroad(), stage.getStartStation().getStationName(), stage.getEndStation().getStationName(), stage.getDepartureTime().toString().trim(), arrivalTime.toString().trim(), stageLength, stage.getActiveDays());
            });

            System.out.format(
                    "+--------------+--------------+--------------------------------+--------------------------------+-----------------+-----------------+-----------------+----------------------+%n");
        } else {
            System.out.println("Odabrani vlak nema vozni red ili nema valjani vozni red!");
        }
    }

    private static void usersTableView() {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();

        String leftAlignFormat = "| %-30s | %-30s |%n";

        System.out.format(
                "+--------------------------------+--------------------------------+%n");
        System.out.format(
                "| Ime                            | Prezime                        |%n");
        System.out.format(
                "+--------------------------------+--------------------------------+%n");

        company.users.forEach((user, userData) -> {
            System.out.format(leftAlignFormat, userData.getName(), userData.getSurname());
        });

        System.out.format(
                "+--------------------------------+--------------------------------+%n");
    }

    private static void addUser(String userInput) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        String[] userParameters = userInput.split(" ");

        String userKey = userParameters[1] + " " + userParameters[2];
        if (userParameters.length == 3) {

            if (!company.users.containsKey(userKey)) {
                User user = new User(userParameters[1], userParameters[2]);
                company.users.put(userKey, user);
            } else {
                System.out.println("Korisnik " + userKey + " već postoji!");
            }
        } else if (userParameters.length == 4) {
            userKey = userParameters[1] + " " + userParameters[2] + " " + userParameters[3];

            if (!company.users.containsKey(userKey)) {
                String surname = userParameters[2] + " " + userParameters[3];
                User user = new User(userParameters[1], surname);
                company.users.put(userKey, user);
            } else {
                System.out.println("Korisnik " + userKey + " već postoji!");
            }
        } else if (userParameters.length == 5) {
            userKey = userParameters[1] + " " + userParameters[2] + " " + userParameters[3] + " " + userParameters[4];

            if (!company.users.containsKey(userKey)) {
                String name = userParameters[1] + " " + userParameters[2];
                String surname = userParameters[3] + " " + userParameters[4];
                User user = new User(name, surname);
                company.users.put(userKey, user);
            } else {
                System.out.println("Korisnik " + userKey + " već postoji!");
            }
        }
    }

    private static void stationsBetweenStationsTableView(Matcher ISI2Smatcher) {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();
        String startStationName = ISI2Smatcher.group(1).trim();
        String destinationStationName = ISI2Smatcher.group(2).trim();

        AtomicBoolean errorStart = new AtomicBoolean(true);
        AtomicBoolean errorDestination = new AtomicBoolean(true);

        company.railroadMap.values().forEach(stations -> {
            stations.forEach(station -> {
                if (station.getStationName().equals(startStationName)) {
                    errorStart.set(false);
                }
                if (station.getStationName().equals(destinationStationName)) {
                    errorDestination.set(false);
                }
            });
        });

        if (errorStart.get() || errorDestination.get()) {
            System.out.println("Greška: Nepostojeće stanice!");
        } else {
            final StationLeaf[] startStation = {new StationLeaf()};
            final StationLeaf[] destinationStation = {new StationLeaf()};

            company.railroadMap.values().forEach(stations -> {
                stations.forEach(station -> {
                    if (station.getStationName().equals(startStationName)) {
                        startStation[0] = station;
                    }
                    if (station.getStationName().equals(destinationStationName)) {
                        destinationStation[0] = station;
                    }
                });
            });

            PathFinder.findPath(company.railroadGraph, startStationName, destinationStationName);
        }
    }

    private static void railroadCompositionTableView(String userInput,
                                                     RailroadTransportationCompany company) {
        var compositionMark = userInput.substring(3, 7);

        if (!company.compositionMap.containsKey(compositionMark)) {
            System.out.println("Greška: Odabrana Kompozicija ne postoji");
        } else {
            String leftAlignFormat = "| %-10s | %-10s | %-60s | %-10s | %-10s | %-15s | %-10s |%n";

            System.out.format(
                    "+------------+------------+--------------------------------------------------------------+------------+------------+-----------------+------------+%n");
            System.out.format(
                    "| Oznaka     | Uloga      | Opis                                                         | Godina     | Namjena    | Vrsta pogona    | Brzina     |%n");
            System.out.format(
                    "+------------+------------+--------------------------------------------------------------+------------+------------+-----------------+------------+%n");

            company.compositionMap.get(compositionMark).forEach(vehicle -> {
                System.out.format(leftAlignFormat, vehicle.getVehicle().getVehicleMark(), vehicle.getRole(),
                        vehicle.getVehicle().getDescription(), vehicle.getVehicle().getYear(),
                        vehicle.getVehicle().getPurpose(), vehicle.getVehicle().getPropulsionType(),
                        vehicle.getVehicle().getMaxSpeed());
            });


            System.out.format(
                    "+------------+------------+--------------------------------------------------------------+------------+------------+-----------------+------------+%n");
        }
    }

    private static void stationsOnRailroadTableViewO(String userInput,
                                                     RailroadTransportationCompany company) {
        var railroadMark = userInput.substring(4, 8);

        if (!company.railroadMap.containsKey(railroadMark)) {
            System.out.println("Greška: Odabrana pruga ne postoji");
        } else {

            List<StationLeaf> stations = company.railroadMap.get(railroadMark);


            String leftAlignFormat = "| %-30s | %-15s | %-30s |%n";

            System.out.format(
                    "+--------------------------------+-----------------+--------------------------------+%n");
            System.out.format(
                    "| Naziv stanice                  | Vrsta stanice   | Broj kilometara od početne     |%n");
            System.out.format(
                    "+--------------------------------+-----------------+--------------------------------+%n");
            AtomicInteger lengthFromStart = new AtomicInteger();
            lengthFromStart.set(0);

            stations.reversed().forEach(station -> {
                System.out.format(leftAlignFormat, station.getStationName(), station.getStationType(),
                        lengthFromStart);
                lengthFromStart.set(lengthFromStart.get() + station.getRailroadLength());
            });
            System.out.format(
                    "+--------------------------------+-----------------+--------------------------------+%n");
        }
    }

    private static void stationsOnRailroadTableViewN(String userInput,
                                                     RailroadTransportationCompany company) {
        var railroadMark = userInput.substring(4, 8);
        if (!company.railroadMap.containsKey(railroadMark)) {
            System.out.println("Greška: Odabrana pruga ne postoji");
        } else {
            String leftAlignFormat = "| %-30s | %-15s | %-30s |%n";

            System.out.format(
                    "+--------------------------------+-----------------+--------------------------------+%n");
            System.out.format(
                    "| Naziv stanice                  | Vrsta stanice   | Broj kilometara od početne     |%n");
            System.out.format(
                    "+--------------------------------+-----------------+--------------------------------+%n");
            AtomicInteger lengthFromStart = new AtomicInteger();
            company.railroadMap.get(railroadMark).forEach(station -> {
                lengthFromStart.set(lengthFromStart.get() + station.getRailroadLength());
                System.out.format(leftAlignFormat, station.getStationName(), station.getStationType(),
                        lengthFromStart);
            });
            System.out.format(
                    "+--------------------------------+-----------------+--------------------------------+%n");
        }
    }

    private static void railroadTaleView(RailroadTransportationCompany company) {
        String leftAlignFormat = "| %-20s | %-30s | %-30s | %-20s |%n";

        System.out.format(
                "+----------------------+--------------------------------+--------------------------------+----------------------+%n");
        System.out.format(
                "| Oznaka pruge         | Početna stanica                | Završna stanica                | Broj kilometara      |%n");
        System.out.format(
                "+----------------------+--------------------------------+--------------------------------+----------------------+%n");

        company.railroadMap.forEach((key, v) -> {
            AtomicInteger km = new AtomicInteger();
            v.forEach(station -> {
                var length = station.getRailroadLength();
                km.addAndGet(length);
            });
            System.out.format(leftAlignFormat, key, v.getFirst().getStationName(),
                    v.getLast().getStationName(), km.get());
        });
        System.out.format(
                "+----------------------+--------------------------------+--------------------------------+----------------------+%n");
    }

    private static int getStageLength(List<StationLeaf> stations) {
        Integer length = 0;

        for (int i = 1; i < stations.size(); i++) {
            length += stations.get(i).getRailroadLength();
        }
        return length;
    }

    public void initializeLists() {
        railroadVehicles = new ArrayList<>();
        railroadMap = new HashMap<>();
        graph = new Graph();
        railroadGraph = new Graph();
        compositionMap = new HashMap<>();
    }


}

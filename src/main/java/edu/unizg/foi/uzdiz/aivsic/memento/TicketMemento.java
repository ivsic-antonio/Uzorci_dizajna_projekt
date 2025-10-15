package edu.unizg.foi.uzdiz.aivsic.memento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class TicketMemento {
    private String trainMark;
    private String trainType;
    private String startStationName;
    private String destinationStationName;
    private LocalDate dateOfTravel;
    private LocalTime departureTime;
    private LocalTime arrivalTime;
    private Double baseTicketPrice;
    private Double ticketDiscount;
    private Double finalTicketPrice;
    private String ticketPurchaseType;
    private LocalDateTime ticketPurchaseDateAndTime;

    public TicketMemento(String trainMark, String trainType, String startStationName, String destinationStationName, LocalDate dateOfTravel, LocalTime departureTime, LocalTime arrivalTime, Double baseTicketPrice, Double ticketDiscount, Double finalTicketPrice, String ticketPurchaseType, LocalDateTime ticketPurchaseDateAndTime) {
        super();
        this.trainMark = trainMark;
        this.trainType = trainType;
        this.startStationName = startStationName;
        this.destinationStationName = destinationStationName;
        this.dateOfTravel = dateOfTravel;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.baseTicketPrice = baseTicketPrice;
        this.ticketDiscount = ticketDiscount;
        this.finalTicketPrice = finalTicketPrice;
        this.ticketPurchaseType = ticketPurchaseType;
        this.ticketPurchaseDateAndTime = ticketPurchaseDateAndTime;
    }

    public String getTrainMark() {
        return trainMark;
    }

    public String getTrainType() {
        return trainType;
    }

    public String getStartStationName() {
        return startStationName;
    }

    public String getDestinationStationName() {
        return destinationStationName;
    }

    public LocalDate getDateOfTravel() {
        return dateOfTravel;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public Double getBaseTicketPrice() {
        return baseTicketPrice;
    }

    public Double getTicketDiscount() {
        return ticketDiscount;
    }

    public Double getFinalTicketPrice() {
        return finalTicketPrice;
    }

    public String getTicketPurchaseType() {
        return ticketPurchaseType;
    }

    public LocalDateTime getTicketPurchaseDateAndTime() {
        return ticketPurchaseDateAndTime;
    }
}

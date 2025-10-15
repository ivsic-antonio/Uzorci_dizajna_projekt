package edu.unizg.foi.uzdiz.aivsic.memento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Ticket {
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

    public Ticket() {
    }

    public String getTrainMark() {
        return trainMark;
    }

    public void setTrainMark(String trainMark) {
        this.trainMark = trainMark;
    }

    public String getTrainType() {
        return trainType;
    }

    public void setTrainType(String trainType) {
        this.trainType = trainType;
    }

    public String getStartStationName() {
        return startStationName;
    }

    public void setStartStationName(String startStationName) {
        this.startStationName = startStationName;
    }

    public String getDestinationStationName() {
        return destinationStationName;
    }

    public void setDestinationStationName(String destinationStationName) {
        this.destinationStationName = destinationStationName;
    }

    public LocalDate getDateOfTravel() {
        return dateOfTravel;
    }

    public void setDateOfTravel(LocalDate dateOfTravel) {
        this.dateOfTravel = dateOfTravel;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public Double getBaseTicketPrice() {
        return baseTicketPrice;
    }

    public void setBaseTicketPrice(Double baseTicketPrice) {
        this.baseTicketPrice = baseTicketPrice;
    }

    public Double getTicketDiscount() {
        return ticketDiscount;
    }

    public void setTicketDiscount(Double ticketDiscount) {
        this.ticketDiscount = ticketDiscount;
    }

    public Double getFinalTicketPrice() {
        return finalTicketPrice;
    }

    public void setFinalTicketPrice(Double finalTicketPrice) {
        this.finalTicketPrice = finalTicketPrice;
    }

    public String getTicketPurchaseType() {
        return ticketPurchaseType;
    }

    public void setTicketPurchaseType(String ticketPurchaseType) {
        this.ticketPurchaseType = ticketPurchaseType;
    }

    public LocalDateTime getTicketPurchaseDateAndTime() {
        return ticketPurchaseDateAndTime;
    }

    public void setTicketPurchaseDateAndTime(LocalDateTime ticketPurchaseDateAndTime) {
        this.ticketPurchaseDateAndTime = ticketPurchaseDateAndTime;
    }

    public Object createMemento() {
        TicketMemento memento;

        memento = new TicketMemento(this.trainMark, this.trainType, this.startStationName, this.destinationStationName,
                this.dateOfTravel, this.departureTime, this.arrivalTime, this.baseTicketPrice,
                this.ticketDiscount, this.finalTicketPrice, this.ticketPurchaseType, this.ticketPurchaseDateAndTime);

        return memento;
    }

    public boolean setMemento(Object object) {
        if (!(object instanceof TicketMemento)) {
            return false;
        }
        TicketMemento memento = (TicketMemento) object;

        this.setTrainMark(memento.getTrainMark());
        this.setTrainType(memento.getTrainType());
        this.setStartStationName(memento.getStartStationName());
        this.setDestinationStationName(memento.getDestinationStationName());
        this.setDateOfTravel(memento.getDateOfTravel());
        this.setDepartureTime(memento.getDepartureTime());
        this.setArrivalTime(memento.getArrivalTime());
        this.setBaseTicketPrice(memento.getBaseTicketPrice());
        this.setTicketDiscount(memento.getTicketDiscount());
        this.setFinalTicketPrice(memento.getFinalTicketPrice());
        this.setTicketPurchaseType(memento.getTicketPurchaseType());
        this.setTicketPurchaseDateAndTime(memento.getTicketPurchaseDateAndTime());

        return true;
    }
}

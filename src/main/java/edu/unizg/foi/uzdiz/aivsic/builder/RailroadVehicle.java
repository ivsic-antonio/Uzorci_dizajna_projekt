package edu.unizg.foi.uzdiz.aivsic.builder;


public class RailroadVehicle {
    private String VehicleMark;
    private String Description;
    private String Manufacturer;
    private Integer Year;
    private String Purpose;
    private String TransportType;
    private String PropulsionType;
    private Integer MaxSpeed;
    private Double MaxPower;
    private Integer SeatCapacity;
    private Integer StandCapacity;
    private Integer BikeCapacity;
    private Integer BedCapacity;
    private Integer CarCapacity;
    private Double MaxLoadCapacity;
    private Double MaxAreaCapacity;
    private Double MaxVolume;
    private String Status;

    public RailroadVehicle() {
    }

    public RailroadVehicle(String vehicleMark, String description, String manufacturer, Integer year, String purpose, String transportType, String propulsionType, Integer maxSpeed, Double maxPower, Integer seatCapacity, Integer standCapacity, Integer bikeCapacity, Integer bedCapacity, Integer carCapacity, Double maxLoadCapacity, Double maxAreaCapacity, Double maxVolume, String status) {
        VehicleMark = vehicleMark;
        Description = description;
        Manufacturer = manufacturer;
        Year = year;
        Purpose = purpose;
        TransportType = transportType;
        PropulsionType = propulsionType;
        MaxSpeed = maxSpeed;
        MaxPower = maxPower;
        SeatCapacity = seatCapacity;
        StandCapacity = standCapacity;
        BikeCapacity = bikeCapacity;
        BedCapacity = bedCapacity;
        CarCapacity = carCapacity;
        MaxLoadCapacity = maxLoadCapacity;
        MaxAreaCapacity = maxAreaCapacity;
        MaxVolume = maxVolume;
        Status = status;
    }

    public String getVehicleMark() {
        return VehicleMark;
    }

    public void setVehicleMark(String vehicleMark) {
        VehicleMark = vehicleMark;
    }

    public String getDescription() {
        return Description;
    }

    public void setDescription(String description) {
        Description = description;
    }

    public String getManufacturer() {
        return Manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        Manufacturer = manufacturer;
    }

    public Integer getYear() {
        return Year;
    }

    public void setYear(Integer year) {
        Year = year;
    }

    public String getPurpose() {
        return Purpose;
    }

    public void setPurpose(String purpose) {
        Purpose = purpose;
    }

    public String getTransportType() {
        return TransportType;
    }

    public void setTransportType(String transportType) {
        TransportType = transportType;
    }

    public String getPropulsionType() {
        return PropulsionType;
    }

    public void setPropulsionType(String propulsionType) {
        PropulsionType = propulsionType;
    }

    public Integer getMaxSpeed() {
        return MaxSpeed;
    }

    public void setMaxSpeed(Integer maxSpeed) {
        MaxSpeed = maxSpeed;
    }

    public Double getMaxPower() {
        return MaxPower;
    }

    public void setMaxPower(Double maxPower) {
        MaxPower = maxPower;
    }

    public Integer getSeatCapacity() {
        return SeatCapacity;
    }

    public void setSeatCapacity(Integer seatCapacity) {
        SeatCapacity = seatCapacity;
    }

    public Integer getStandCapacity() {
        return StandCapacity;
    }

    public void setStandCapacity(Integer standCapacity) {
        StandCapacity = standCapacity;
    }

    public Integer getBikeCapacity() {
        return BikeCapacity;
    }

    public void setBikeCapacity(Integer bikeCapacity) {
        BikeCapacity = bikeCapacity;
    }

    public Integer getBedCapacity() {
        return BedCapacity;
    }

    public void setBedCapacity(Integer bedCapacity) {
        BedCapacity = bedCapacity;
    }

    public Integer getCarCapacity() {
        return CarCapacity;
    }

    public void setCarCapacity(Integer carCapacity) {
        CarCapacity = carCapacity;
    }

    public Double getMaxLoadCapacity() {
        return MaxLoadCapacity;
    }

    public void setMaxLoadCapacity(Double maxLoadCapacity) {
        MaxLoadCapacity = maxLoadCapacity;
    }

    public Double getMaxAreaCapacity() {
        return MaxAreaCapacity;
    }

    public void setMaxAreaCapacity(Double maxAreaCapacity) {
        MaxAreaCapacity = maxAreaCapacity;
    }

    public Double getMaxVolume() {
        return MaxVolume;
    }

    public void setMaxVolume(Double maxVolume) {
        MaxVolume = maxVolume;
    }

    public String getStatus() {
        return Status;
    }

    public void setStatus(String status) {
        Status = status;
    }
}

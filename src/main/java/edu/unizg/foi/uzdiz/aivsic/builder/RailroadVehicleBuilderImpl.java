package edu.unizg.foi.uzdiz.aivsic.builder;

public class RailroadVehicleBuilderImpl implements RailroadVehicleBuilder {
    private String vehicleMark;
    private String description;
    private String manufacturer;
    private Integer year;
    private String purpose;
    private String transportType;
    private String propulsionType;
    private Integer maxSpeed;
    private Double maxPower;
    private Integer seatCapacity;
    private Integer standCapacity;
    private Integer bikeCapacity;
    private Integer bedCapacity;
    private Integer carCapacity;
    private Double maxLoadCapacity;
    private Double maxAreaCapacity;
    private Double maxVolume;
    private String status;

    @Override
    public RailroadVehicleBuilder setVehicleMark(String vehicleMark) {
        this.vehicleMark = vehicleMark;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setDescription(String description) {
        this.description = description;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setYear(Integer year) {
        this.year = year;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setPurpose(String purpose) {
        this.purpose = purpose;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setTransportType(String transportType) {
        this.transportType = transportType;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setPropulsionType(String propulsionType) {
        this.propulsionType = propulsionType;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setMaxSpeed(Integer maxSpeed) {
        this.maxSpeed = maxSpeed;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setMaxPower(Double maxPower) {
        this.maxPower = maxPower;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setSeatCapacity(Integer seatCapacity) {
        this.seatCapacity = seatCapacity;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setStandCapacity(Integer standCapacity) {
        this.standCapacity = standCapacity;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setBikeCapacity(Integer bikeCapacity) {
        this.bikeCapacity = bikeCapacity;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setBedCapacity(Integer bedCapacity) {
        this.bedCapacity = bedCapacity;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setCarCapacity(Integer carCapacity) {
        this.carCapacity = carCapacity;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setMaxLoadCapacity(Double maxLoadCapacity) {
        this.maxLoadCapacity = maxLoadCapacity;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setMaxAreaCapacity(Double maxAreaCapacity) {
        this.maxAreaCapacity = maxAreaCapacity;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setMaxVolume(Double maxVolume) {
        this.maxVolume = maxVolume;
        return this;
    }

    @Override
    public RailroadVehicleBuilder setStatus(String status) {
        this.status = status;
        return this;
    }

    @Override
    public RailroadVehicle build() {
        return new RailroadVehicle(vehicleMark, description, manufacturer, year, purpose, transportType,
                propulsionType, maxSpeed, maxPower, seatCapacity, standCapacity, bikeCapacity,
                bedCapacity, carCapacity, maxLoadCapacity, maxAreaCapacity, maxVolume, status);
    }
}

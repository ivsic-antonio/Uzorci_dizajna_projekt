package edu.unizg.foi.uzdiz.aivsic.builder;

public interface RailroadVehicleBuilder {
    RailroadVehicleBuilder setVehicleMark(String vehicleMark);

    RailroadVehicleBuilder setDescription(String description);

    RailroadVehicleBuilder setManufacturer(String manufacturer);

    RailroadVehicleBuilder setYear(Integer year);

    RailroadVehicleBuilder setPurpose(String purpose);

    RailroadVehicleBuilder setTransportType(String transportType);

    RailroadVehicleBuilder setPropulsionType(String propulsionType);

    RailroadVehicleBuilder setMaxSpeed(Integer maxSpeed);

    RailroadVehicleBuilder setMaxPower(Double maxPower);

    RailroadVehicleBuilder setSeatCapacity(Integer seatCapacity);

    RailroadVehicleBuilder setStandCapacity(Integer standCapacity);

    RailroadVehicleBuilder setBikeCapacity(Integer bikeCapacity);

    RailroadVehicleBuilder setBedCapacity(Integer bedCapacity);

    RailroadVehicleBuilder setCarCapacity(Integer carCapacity);

    RailroadVehicleBuilder setMaxLoadCapacity(Double maxLoadCapacity);

    RailroadVehicleBuilder setMaxAreaCapacity(Double maxAreaCapacity);

    RailroadVehicleBuilder setMaxVolume(Double maxVolume);

    RailroadVehicleBuilder setStatus(String status);

    RailroadVehicle build();
}

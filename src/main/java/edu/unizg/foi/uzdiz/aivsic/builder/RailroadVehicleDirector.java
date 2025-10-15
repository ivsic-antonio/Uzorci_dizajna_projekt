package edu.unizg.foi.uzdiz.aivsic.builder;

public class RailroadVehicleDirector {
    private RailroadVehicleBuilder builder;

    public RailroadVehicleDirector(RailroadVehicleBuilder builder) {
        this.builder = builder;
    }

    public RailroadVehicle constructRailroadVehicle(String[] data) {
        try {


            builder.setPurpose(data[4].trim())
                    .setTransportType(data[5].trim())
                    .setPropulsionType(data[6].trim())
                    .setMaxSpeed(Integer.parseInt(data[7].trim()))
                    .setMaxPower(Double.parseDouble(data[8].trim().replace(",", ".")))
                    .setStatus(data[17].trim())
                    .setVehicleMark(data[0].trim())
                    .setDescription(data[1].trim())
                    .setManufacturer(data[2].trim())
                    .setYear(Integer.parseInt(data[3].trim()))
                    .setSeatCapacity(Integer.parseInt(data[9].trim()))
                    .setStandCapacity(Integer.parseInt(data[10].trim()))
                    .setBikeCapacity(Integer.parseInt(data[11].trim()))
                    .setBedCapacity(Integer.parseInt(data[12].trim()))
                    .setCarCapacity(Integer.parseInt(data[13].trim()))
                    .setMaxLoadCapacity(Double.parseDouble(data[14].trim().replace(",", ".")))
                    .setMaxAreaCapacity(Double.parseDouble(data[15].trim().replace(",", ".")))
                    .setMaxVolume(Double.parseDouble(data[16].trim().replace(",", ".")));

            return builder.build();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
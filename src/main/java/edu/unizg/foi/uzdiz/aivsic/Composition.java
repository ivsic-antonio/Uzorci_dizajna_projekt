package edu.unizg.foi.uzdiz.aivsic;

import edu.unizg.foi.uzdiz.aivsic.builder.RailroadVehicle;

public class Composition {
    private RailroadVehicle Vehicle;
    private String Role;

    public Composition() {
    }

    public Composition(RailroadVehicle vehicle, String role) {
        Vehicle = vehicle;
        Role = role;
    }

    public RailroadVehicle getVehicle() {
        return Vehicle;
    }

    public void setVehicle(RailroadVehicle vehicle) {
        Vehicle = vehicle;
    }

    public String getRole() {
        return Role;
    }

    public void setRole(String role) {
        Role = role;
    }
}

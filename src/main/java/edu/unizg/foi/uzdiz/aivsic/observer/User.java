package edu.unizg.foi.uzdiz.aivsic.observer;

public class User implements TrainObserver {
    private String name;
    private String surname;

    public User(String name, String surname) {
        this.name = name;
        this.surname = surname;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    @Override
    public void update(String message) {
        System.out.println("Obavijest za korisnika " + name + " " + surname + ": " + message);
    }
}

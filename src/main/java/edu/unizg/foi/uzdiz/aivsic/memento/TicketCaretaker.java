package edu.unizg.foi.uzdiz.aivsic.memento;

import java.util.ArrayList;
import java.util.List;

public class TicketCaretaker {
    private List<Object> savedTickets = new ArrayList<>();

    public void addMemento(Object ticket) {
        savedTickets.add(ticket);
    }

    public Object getMemento(int index) {
        if (index < savedTickets.size()) {
            return savedTickets.get(index);
        }
        return null;
    }

    public List<Object> getAllMementos() {
        return savedTickets;
    }
}

package edu.unizg.foi.uzdiz.aivsic.command;

import edu.unizg.foi.uzdiz.aivsic.RailroadTransportationCompany;
import edu.unizg.foi.uzdiz.aivsic.memento.Ticket;

public class TicketPurchaseCommand implements Command {
    private Ticket ticket;

    public TicketPurchaseCommand(Ticket ticket) {
        this.ticket = ticket;
    }

    @Override
    public void execute() {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();

        Ticket ticketForMemento = ticket;

        company.ticketCaretaker.addMemento(ticketForMemento.createMemento());
    }

    @Override
    public void undo() {
        RailroadTransportationCompany company = RailroadTransportationCompany.getInstance();

        if (company.ticketCaretaker.getAllMementos().isEmpty()) {
            System.out.println("Greška - Nema kupljenih karata!");
            return;
        }

        Object previousMemento = company.ticketCaretaker.getAllMementos().remove(company.ticketCaretaker.getAllMementos().size() - 1);

        System.out.println("Karta je stornirana!");
    }
}

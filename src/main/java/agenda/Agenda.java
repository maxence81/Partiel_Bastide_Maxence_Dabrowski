package agenda;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList; // Import nécessaire ajouté
import java.util.List;

public class Agenda {
    
    private final List<Event> events = new ArrayList<>();
    
    /**
     * Adds an event to this agenda
     *
     * @param e the event to add
     */
    public void addEvent(Event e) {
        events.add(e);
    }

    /**
     * Récupère tous les événements qui ont lieu dans la journée donnée.
     * Utilise la méthode isInDay de chaque événement.
     */
    public List<Event> eventsInDay(LocalDate day) {
        List<Event> result = new ArrayList<>();
        for (Event e : events) {
            if (e.isInDay(day)) {
                result.add(e);
            }
        }
        return result;
    }

    /**
     * Computes the events that occur on a given day
     *
     * @param title the title to search for
     * @return a list of events matching the title
     */
    public List<Event> findByTitle(String title) {
        List<Event> result = new ArrayList<>();
        for (Event e : events) {
            if (e.getTitle().equals(title)) {
                result.add(e);
            }
        }
        return result;
    }

    public boolean isFreeFor(Event e) {
        LocalDate current = e.getStart().toLocalDate();
        LocalDateTime endOfEvent = e.getStart().plus(e.getDuration());
        LocalDate endDate = endOfEvent.toLocalDate();

        // Ajustement si l'événement termine pile à 00:00 le lendemain
        if (e.getStart().plus(e.getDuration()).equals(endDate.atStartOfDay())) {
             endDate = endDate.minusDays(1);
        }

        while (!current.isAfter(endDate)) {
            List<Event> eventsToday = eventsInDay(current);
            
            for (Event other : eventsToday) {
                if (other == e) continue;
                LocalDateTime startE = LocalDateTime.of(current, e.getStart().toLocalTime());
                LocalDateTime endE = startE.plus(e.getDuration());
                LocalDateTime startOther = LocalDateTime.of(current, other.getStart().toLocalTime());
                LocalDateTime endOther = startOther.plus(other.getDuration());
                if (startE.isBefore(endOther) && startOther.isBefore(endE)) {
                    return false;
                }
            }
            current = current.plusDays(1);
        }
        return true;
    }
}
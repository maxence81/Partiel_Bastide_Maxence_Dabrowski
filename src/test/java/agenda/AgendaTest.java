package agenda;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AgendaTest {
    Agenda agenda;

    // November 1st, 2020
    LocalDate nov_1_2020 = LocalDate.of(2020, 11, 1);

    // January 5, 2021
    LocalDate jan_5_2021 = LocalDate.of(2021, 1, 5);

    // November 1st, 2020, 22:30
    LocalDateTime nov_1_2020_22_30 = LocalDateTime.of(2020, 11, 1, 22, 30);

    // 120 minutes
    Duration min_120 = Duration.ofMinutes(120);

    // Un événement simple
    // November 1st, 2020, 22:30, 120 minutes
    Event simple;

    // Un événement qui se répète toutes les semaines et se termine à une date
    // donnée
    Event fixedTermination;

    // Un événement qui se répète toutes les semaines et se termine après un nombre
    // donné d'occurrences
    Event fixedRepetitions;

    // A daily repetitive event, never ending
    // Un événement répétitif quotidien, sans fin
    // November 1st, 2020, 22:30, 120 minutes
    Event neverEnding;

    @BeforeEach
    public void setUp() {
        simple = new Event("Simple event", nov_1_2020_22_30, min_120);

        fixedTermination = new Event("Fixed termination weekly", nov_1_2020_22_30, min_120);
        fixedTermination.setRepetition(ChronoUnit.WEEKS);
        fixedTermination.setTermination(jan_5_2021);

        fixedRepetitions = new Event("Fixed termination weekly", nov_1_2020_22_30, min_120);
        fixedRepetitions.setRepetition(ChronoUnit.WEEKS);
        fixedRepetitions.setTermination(10);

        neverEnding = new Event("Never Ending", nov_1_2020_22_30, min_120);
        neverEnding.setRepetition(ChronoUnit.DAYS);

        agenda = new Agenda();
        agenda.addEvent(simple);
        agenda.addEvent(fixedTermination);
        agenda.addEvent(fixedRepetitions);
        agenda.addEvent(neverEnding);
    }

    @Test
    public void testMultipleEventsInDay() {
        assertEquals(4, agenda.eventsInDay(nov_1_2020).size(),
                "Il y a 4 événements ce jour là");
        assertTrue(agenda.eventsInDay(nov_1_2020).contains(neverEnding));
    }

    @Test
    public void testFindByTitle() {
        // Cas 1: Titre unique
        List<Event> simpleFound = agenda.findByTitle("Simple event");
        assertEquals(1, simpleFound.size(), "Doit trouver exactement 1 événement");
        assertEquals(simple, simpleFound.get(0));

        // Cas 2: Titre partagé (dans le setUp, fixedTermination et fixedRepetitions ont le même nom)
        List<Event> multipleFound = agenda.findByTitle("Fixed termination weekly");
        assertEquals(2, multipleFound.size(), "Doit trouver les 2 événements portant ce titre");

        // Cas 3: Titre inexistant
        List<Event> notFound = agenda.findByTitle("Concert inexistant");
        assertTrue(notFound.isEmpty(), "La liste doit être vide pour un titre inconnu");
    }

    @Test
    public void testIsFreeFor() {
        // Cas 1: Créneau libre (Matinée du 1er Nov, aucun événement prévu)
        LocalDateTime nov_1_2020_10_00 = LocalDateTime.of(2020, 11, 1, 10, 0);
        Event freeEvent = new Event("Free Event", nov_1_2020_10_00, min_120);
        assertTrue(agenda.isFreeFor(freeEvent), "L'agenda devrait être libre pour cet événement");
        
        // Cas 2: Conflit direct (Même heure que l'événement 'simple')
        Event conflictEvent = new Event("Conflict", nov_1_2020_22_30, min_120);
        assertFalse(agenda.isFreeFor(conflictEvent), "L'agenda ne devrait pas être libre (conflit direct)");

        // Cas 3: Conflit avec une répétition
        // 'neverEnding' est quotidien à 22h30. Donc le 2 Nov à 22h30, c'est occupé.
        LocalDateTime nextDaySameTime = nov_1_2020_22_30.plusDays(1);
        Event repetitionConflict = new Event("Repetition Conflict", nextDaySameTime, min_120);
        assertFalse(agenda.isFreeFor(repetitionConflict), "L'agenda ne devrait pas être libre (conflit avec répétition)");
    }

}

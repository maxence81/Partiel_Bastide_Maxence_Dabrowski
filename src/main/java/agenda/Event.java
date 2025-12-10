package agenda;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Event {

    @SuppressWarnings("FieldMayBeFinal")
    private String myTitle;
    @SuppressWarnings("FieldMayBeFinal")
    private LocalDateTime myStart;
    @SuppressWarnings("FieldMayBeFinal")
    private Duration myDuration;
    
    private Repetition repetition;
    /**
     * Constructs an event
     *
     * @param title the title of this event
     * @param start the start time of this event
     * @param duration the duration of this event
     */
    public Event(String title, LocalDateTime start, Duration duration) {
        this.myTitle = title;
        this.myStart = start;
        this.myDuration = duration;
    }

    public void setRepetition(ChronoUnit frequency) {
        this.repetition = new Repetition(frequency);
    }

    public void addException(LocalDate date) {
        if (repetition != null) {
            repetition.addException(date);
        }
    }

    public void setTermination(LocalDate terminationInclusive) {
        if (repetition != null) {
            repetition.setTermination(new Termination(myStart.toLocalDate(), repetition.getFrequency(), terminationInclusive));
        }
    }

    public void setTermination(long numberOfOccurrences) {
        if (repetition != null) {
            repetition.setTermination(new Termination(myStart.toLocalDate(), repetition.getFrequency(), numberOfOccurrences));
        }
    }

    public int getNumberOfOccurrences() {
        if (repetition == null) return 1;
        if (repetition.getTermination() == null) return -1;
        return (int) repetition.getTermination().numberOfOccurrences();
    }

    public LocalDate getTerminationDate() {
        if (repetition != null && repetition.getTermination() != null) {
            return repetition.getTermination().terminationDateInclusive();
        }
        return null;
    }
    /**
     * Tests if an event occurs on a given day
     *
     * @param aDay the day to test
     * @return true if the event occurs on that day, false otherwise
     */
    public boolean isInDay(LocalDate aDay) {
        if (checkOccurrence(myStart, aDay)) {
             return !(repetition != null && repetition.isException(myStart.toLocalDate()));
        }
        if (repetition == null) return false;
        if (repetition.isException(aDay)) return false; 
        ChronoUnit freq = repetition.getFrequency();
        LocalDate startDay = myStart.toLocalDate();

        if (aDay.isBefore(startDay)) return false;

        long amount = freq.between(startDay, aDay);
        for (long i = Math.max(1, amount - 1); i <= amount + 1; i++) {
            LocalDateTime occurrenceStart = myStart.plus(i, freq);
            LocalDate occurrenceDate = occurrenceStart.toLocalDate();
            Termination term = repetition.getTermination();
            if (term != null && occurrenceDate.isAfter(term.terminationDateInclusive())) {
                continue;
            }
            if (repetition.isException(occurrenceDate)) {
                continue;
            }

            if (checkOccurrence(occurrenceStart, aDay)) {
                return true;
            }
        }
        
        return false;
    }
    
    private boolean checkOccurrence(LocalDateTime start, LocalDate aDay) {
        LocalDateTime end = start.plus(myDuration);
        LocalDateTime dayStart = aDay.atStartOfDay();
        LocalDateTime dayEnd = aDay.plusDays(1).atStartOfDay(); 
        return start.isBefore(dayEnd) && end.isAfter(dayStart);
    }
   
    public String getTitle() { return myTitle; }
    public LocalDateTime getStart() { return myStart; }
    public Duration getDuration() { return myDuration; }
    public Repetition getRepetition() { return repetition; }

    @Override
    public String toString() {
        return "Event{title='%s', start=%s, duration=%s}".formatted(myTitle, myStart, myDuration);
    }
}
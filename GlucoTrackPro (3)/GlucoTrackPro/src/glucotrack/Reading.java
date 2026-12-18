package glucotrack;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reading {
    private int id;
    private int level;
    private LocalDate date;
    private LocalTime time;
    private String meal;
    private String notes;

    public Reading(int id, int level, LocalDate date, LocalTime time, String meal, String notes) {
        this.id = id;
        this.level = level;
        this.date = date;
        this.time = time;
        this.meal = meal;
        this.notes = notes;
    }

    public int getId() { return id; }
    public int getLevel() { return level; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public String getMeal() { return meal; }
    public String getNotes() { return notes; }

    public boolean isNewerThan(Reading other) {
        return date.atTime(time).isAfter(other.date.atTime(other.time));
    }
}

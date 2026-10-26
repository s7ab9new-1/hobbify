package app.nearbyhobbies.identity.domain;
import java.time.LocalDate;
import java.time.Period;
public enum AgeBand {
    CHILD, TEEN, ADULT, SENIOR;
    public static AgeBand fromBirthDate(LocalDate dob, LocalDate today) {
        int age = Period.between(dob, today).getYears();
        if (age < 13) return CHILD;
        if (age < 18) return TEEN;
        if (age < 65) return ADULT;
        return SENIOR;
    }
    public boolean requiresGuardian() { return this == CHILD || this == TEEN; }
}

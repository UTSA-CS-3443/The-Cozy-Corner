package com.teamprism.cozycorner.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * VIEW helper - turns the model's ISO timestamps into the short labels the prototype shows,
 * for example "Oct 2" on a sticky and "Sep 30 &middot; 4:12 PM" on the Edit screen.
 */
public final class NoteFormat {

    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MMM d", Locale.US);
    private static final DateTimeFormatter SHORT_WITH_YEAR = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private NoteFormat() { }

    /** "Oct 2", or "Oct 2, 2025" when the note is from another year. */
    public static String shortDate(String isoStamp) {
        LocalDateTime when = parse(isoStamp);
        return when.getYear() == LocalDate.now().getYear() ? SHORT.format(when) : SHORT_WITH_YEAR.format(when);
    }

    /** "Sep 30 - 4:12 PM" */
    public static String longDate(String isoStamp) {
        return shortDate(isoStamp) + " \u00b7 " + TIME.format(parse(isoStamp));
    }

    /** The current time in the same format the model stores. */
    public static String now() {
        return LocalDateTime.now().withSecond(0).withNano(0).toString();
    }

    private static LocalDateTime parse(String isoStamp) {
        try {
            return LocalDateTime.parse(isoStamp);
        } catch (DateTimeParseException | NullPointerException badStamp) {
            return LocalDateTime.now(); // a damaged date shouldn't stop the note from showing
        }
    }
}

package com.campusinternational.campus_international.UTILITIES;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DateUtil {

    private static final DateTimeFormatter FORMATTER_FR = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH);

    private static final DateTimeFormatter FORMATTER_SHORT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Formater une date en français
     * Ex: "15 octobre 2025"
     */
    public static String formatDateFrancais(LocalDate date) {
        return date.format(FORMATTER_FR);
    }

    /**
     * Formater une date courte
     * Ex: "15/10/2025"
     */
    public static String formatDateCourte(LocalDate date) {
        return date.format(FORMATTER_SHORT);
    }

    /**
     * Obtenir le premier jour du mois
     */
    public static LocalDate getStartOfMonth(LocalDate date) {
        return date.withDayOfMonth(1);
    }

    /**
     * Obtenir le dernier jour du mois
     */
    public static LocalDate getEndOfMonth(LocalDate date) {
        return date.withDayOfMonth(date.lengthOfMonth());
    }
}
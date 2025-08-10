package fr.rocamora.barrali.gestioncinema.utils;

import fr.rocamora.barrali.gestioncinema.exceptionHandler.BusinessException;
import java.util.Calendar;
import java.util.Date;

public class TimeUtils {
    public static Date addMinutesToDate(Date date, int minutes) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MINUTE, minutes);
        return calendar.getTime();
    }

    public static int parseMovieDuration(String duration) {
        if (duration == null || duration.trim().isEmpty()) {
            throw new BusinessException("Invalid movie duration format", "INVALID_DURATION");
        }

        // Handle formats like "120 min", "120min", "2h", "2h30", "2:30"
        duration = duration.toLowerCase().trim();

        try {
            if (duration.contains("h")) {
                String[] parts = duration.split("h");
                int hours = Integer.parseInt(parts[0].trim());
                int minutes = parts.length > 1 ? Integer.parseInt(parts[1].replace("min", "").trim()) : 0;
                return hours * 60 + minutes;
            } else if (duration.contains(":")) {
                String[] parts = duration.split(":");
                int hours = Integer.parseInt(parts[0].trim());
                int minutes = Integer.parseInt(parts[1].trim());
                return hours * 60 + minutes;
            } else {
                return Integer.parseInt(duration.replace("min", "").trim());
            }
        } catch (NumberFormatException e) {
            throw new BusinessException("Invalid movie duration format: " + duration, "INVALID_DURATION");
        }
    }
}
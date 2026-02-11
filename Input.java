import java.time.*;
import java.time.format.*;
import java.util.*;

// ============================================================
// INPUT HELPERS
// ============================================================
class Input {

    static boolean isBack(String s) {
        return s != null && s.trim().equalsIgnoreCase("b");
    }

    static String readStringOrBack(Scanner sc, String prompt) {
        System.out.print(prompt);
        String s = sc.nextLine();
        if (isBack(s)) return null;
        return s.trim();
    }

    static String readNonEmptyStringOrBack(Scanner sc, String prompt) {
        while (true) {
            String s = readStringOrBack(sc, prompt);
            if (s == null) return null;
            if (!s.trim().isEmpty()) return s.trim();
            System.out.println("Enter a value (or b to back).");
        }
    }

    static Integer readIntOrBack(Scanner sc, String prompt) {
        while (true) {
            String s = readStringOrBack(sc, prompt);
            if (s == null) return null;
            if (s.isEmpty()) return null;
            try { return Integer.parseInt(s.trim()); }
            catch (Exception ex) { System.out.println("Enter a whole number (or b to back)."); }
        }
    }

    static LocalDate readDateOrBack(Scanner sc, String prompt) {
        while (true) {
            String s = readStringOrBack(sc, prompt);
            if (s == null) return null;
            if (s.isEmpty()) return null;
            LocalDate d = parseDateFlexible(s);
            if (d != null) return d;
            System.out.println("Enter a date like 2026-02-01 or 2/1/2026 (or b to back).");
        }
    }

    static LocalTime readTimeOrBack(Scanner sc, String prompt) {
        while (true) {
            String s = readStringOrBack(sc, prompt);
            if (s == null) return null;
            if (s.isEmpty()) return null;
            LocalTime t = parseTimeFlexible(s);
            if (t != null) return t;
            System.out.println("Enter a time like 07:00, 7:00, 0700, or 7 (or b to back).");
        }
    }

    static LocalDateTime readDateTimeOrBack(Scanner sc, String prompt) {
        while (true) {
            String s = readStringOrBack(sc, prompt);
            if (s == null) return null;
            if (s.isEmpty()) return null;

            // Supported examples:
            // 2026-02-01 07:00
            // 2/1/2026 0700
            // 2026-02-01T07:00
            LocalDateTime dt = parseDateTimeFlexible(s);
            if (dt != null) return dt;

            System.out.println("Enter date+time like 2026-02-01 07:00 (or b to back).");
        }
    }

    static DayOfWeek readDayOfWeekOrBack(Scanner sc, String prompt) {
        while (true) {
            String s = readStringOrBack(sc, prompt);
            if (s == null) return null;
            if (s.isEmpty()) return null;

            DayOfWeek dow = parseDayOfWeek(s);
            if (dow != null) return dow;

            System.out.println("Enter a weekday like Monday, Mon, Tue (or b to back).");
        }
    }

    static boolean confirmYesNo(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (s.equalsIgnoreCase("y") || s.equalsIgnoreCase("yes")) return true;
            if (s.equalsIgnoreCase("n") || s.equalsIgnoreCase("no")) return false;
            System.out.println("Enter y/n.");
        }
    }

    // --------------------------
    // Flexible parsing helpers
    // --------------------------

    static LocalDate parseDateFlexible(String s) {
        String t = s.trim();
        List<DateTimeFormatter> fmts = Arrays.asList(
                DateTimeFormatter.ISO_LOCAL_DATE,
                DateTimeFormatter.ofPattern("M/d/uuuu"),
                DateTimeFormatter.ofPattern("M/d/uu"),
                DateTimeFormatter.ofPattern("MM/dd/uuuu"),
                DateTimeFormatter.ofPattern("MM/dd/uu")
        );
        for (DateTimeFormatter f : fmts) {
            try { return LocalDate.parse(t, f); }
            catch (Exception ignored) {}
        }
        return null;
    }

    static LocalTime parseTimeFlexible(String s) {
        String t = s.trim();

        // HH:mm
        List<DateTimeFormatter> fmts = Arrays.asList(
                DateTimeFormatter.ofPattern("H:mm"),
                DateTimeFormatter.ofPattern("HH:mm")
        );
        for (DateTimeFormatter f : fmts) {
            try { return LocalTime.parse(t, f); }
            catch (Exception ignored) {}
        }

        // HHmm or H
        String digits = t.replace(":", "").trim();
        if (digits.matches("\\d{1,4}")) {
            try {
                if (digits.length() <= 2) {
                    int h = Integer.parseInt(digits);
                    return LocalTime.of(h, 0);
                }
                if (digits.length() == 3) {
                    int h = Integer.parseInt(digits.substring(0, 1));
                    int m = Integer.parseInt(digits.substring(1));
                    return LocalTime.of(h, m);
                }
                if (digits.length() == 4) {
                    int h = Integer.parseInt(digits.substring(0, 2));
                    int m = Integer.parseInt(digits.substring(2));
                    return LocalTime.of(h, m);
                }
            } catch (Exception ignored) {}
        }

        return null;
    }

    static LocalDateTime parseDateTimeFlexible(String s) {
        String t = s.trim();

        // Try ISO with T
        try { return LocalDateTime.parse(t, DateTimeFormatter.ISO_LOCAL_DATE_TIME); }
        catch (Exception ignored) {}

        // Split on space
        String[] parts = t.split("\\s+");
        if (parts.length >= 2) {
            LocalDate d = parseDateFlexible(parts[0]);
            LocalTime time = parseTimeFlexible(parts[1]);
            if (d != null && time != null) return LocalDateTime.of(d, time);
        }

        return null;
    }

    static DayOfWeek parseDayOfWeek(String s) {
        String t = s.trim().toUpperCase(Locale.US);
        if (t.length() >= 3) t = t.substring(0, 3);

        if (t.equals("MON")) return DayOfWeek.MONDAY;
        if (t.equals("TUE")) return DayOfWeek.TUESDAY;
        if (t.equals("WED")) return DayOfWeek.WEDNESDAY;
        if (t.equals("THU")) return DayOfWeek.THURSDAY;
        if (t.equals("FRI")) return DayOfWeek.FRIDAY;
        if (t.equals("SAT")) return DayOfWeek.SATURDAY;
        if (t.equals("SUN")) return DayOfWeek.SUNDAY;

        return null;
    }
}

package com.inboxpilot.agent;

import com.inboxpilot.model.Analysis;
import com.inboxpilot.model.Email;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DeadlineAgent implements Agent {

    private static final Pattern DATE_WORDS = Pattern.compile(
            "\\b(today|tomorrow|monday|tuesday|wednesday|thursday|friday|saturday|sunday"
            + "|\\d{4}-\\d{2}-\\d{2})\\b",
            Pattern.CASE_INSENSITIVE);

    @Override
    public void process(Email email, Analysis result) {
        Matcher matcher = DATE_WORDS.matcher(email.getSubject() + " " + email.getBody());
        if (!matcher.find()) return;

        LocalDate date = toDate(matcher.group().toUpperCase(Locale.ROOT),
                                email.getSentAt().toLocalDate());
        if (date == null) return;

        LocalDateTime deadline = date.atTime(23, 59);
        result.setDeadline(deadline);

        LocalDateTime now = LocalDateTime.now();
        if (deadline.isBefore(now)) {
            result.addScore(20, "Deadline has already passed");
        } else if (deadline.isBefore(now.plusDays(2))) {
            result.addScore(30, "Deadline within 48 hours");
        } else {
            result.addScore(10, "Has an upcoming deadline");
        }
    }

    private LocalDate toDate(String word, LocalDate reference) {
        if ("TODAY".equals(word)) {
            return reference;
        }
        if ("TOMORROW".equals(word)) {
            return reference.plusDays(1);
        }
        try {
            return LocalDate.parse(word);
        } catch (DateTimeParseException ignored) {
        }
        try {
            DayOfWeek day = DayOfWeek.valueOf(word);
            return reference.with(TemporalAdjusters.nextOrSame(day));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
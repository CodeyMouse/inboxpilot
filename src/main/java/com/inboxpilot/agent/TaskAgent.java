package com.inboxpilot.agent;

import com.inboxpilot.model.Analysis;
import com.inboxpilot.model.Email;

import java.util.regex.Pattern;

public class TaskAgent implements Agent {

    private static final Pattern ACTION_WORDS = Pattern.compile(
            "\\b(submit|send|reply|respond|confirm|complete|register|attend|upload|pay)\\b",
            Pattern.CASE_INSENSITIVE);

    @Override
    public void process(Email email, Analysis result) {
        String text = email.getSubject() + " " + email.getBody();

        if (ACTION_WORDS.matcher(text).find()) {
            result.setActionRequired(true);
            result.addScore(40, "Asks you to do something");
        }
    }
}
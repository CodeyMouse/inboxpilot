package com.inboxpilot.gmail;

import java.util.stream.Collectors;

public class EmailCleaner {

    public String clean(String body) {
        String text = body
                .replaceAll("(?is)<(script|style)\\b[^>]*>.*?</\\1>", " ")
                .replaceAll("(?i)<br\\s*/?>|</p>|</div>", "\n")
                .replaceAll("</?[a-zA-Z][a-zA-Z0-9]*(\\s[^<>]*)?/?>", " ")
                .replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");

        // Cut everything from "On ... wrote:" (the older message)
        text = text.split("(?m)^\\s*On .*wrote:\\s*$", 2)[0];

        return text.lines()
                .map(String::strip)
                .filter(line -> !line.startsWith(">") && !line.isEmpty())
                .collect(Collectors.joining("\n"));
    }
}

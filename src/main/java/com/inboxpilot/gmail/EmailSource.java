package com.inboxpilot.gmail;

import com.inboxpilot.model.Email;

import java.io.IOException;
import java.util.List;

public interface EmailSource {
    List<Email> fetchEmails() throws IOException;
}

package com.inboxpilot.agent;

import com.inboxpilot.model.Analysis;
import com.inboxpilot.model.Email;

public interface Agent {
    void process(Email email, Analysis result);
}
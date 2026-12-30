package com.inboxpilot.service;

import com.inboxpilot.agent.Agent;
import com.inboxpilot.model.Analysis;
import com.inboxpilot.model.Email;

import java.util.List;

public class Pipeline {

    private final List<Agent> agents;

    public Pipeline(List<Agent> agents) {
        this.agents = List.copyOf(agents);
    }

    public Analysis run(Email email) {
        Analysis result = new Analysis();
        for (Agent agent : agents) {
            agent.process(email, result);
        }
        return result;
    }
}
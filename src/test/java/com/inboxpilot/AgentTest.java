package com.inboxpilot;

import com.inboxpilot.agent.DeadlineAgent;
import com.inboxpilot.agent.TaskAgent;
import com.inboxpilot.model.Analysis;
import com.inboxpilot.model.Email;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AgentTest {

    private Email email(String body) {
        return new Email("1", "t1", "a@example.com", "Hello", body,
                LocalDateTime.of(2027, 1, 4, 10, 0));
    }

    @Test
    void findsAnAction() {
        Analysis result = new Analysis();
        new TaskAgent().process(email("Please submit the form."), result);
        assertTrue(result.isActionRequired());
    }

    @Test
    void ignoresNormalEmail() {
        Analysis result = new Analysis();
        new TaskAgent().process(email("Nice weather here."), result);
        assertFalse(result.isActionRequired());
    }

    @Test
    void countsTomorrowFromSentDate() {
        Analysis result = new Analysis();
        new DeadlineAgent().process(email("Due tomorrow."), result);
        assertEquals(LocalDateTime.of(2027, 1, 5, 23, 59), result.getDeadline());
    }
}

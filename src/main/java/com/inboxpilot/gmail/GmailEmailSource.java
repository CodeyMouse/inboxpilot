package com.inboxpilot.gmail;

import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.GmailScopes;
import com.google.api.services.gmail.model.*;
import com.inboxpilot.model.Email;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

public class GmailEmailSource implements EmailSource {

    private final EmailCleaner cleaner = new EmailCleaner();
    private Gmail gmail;

    @Override
    public List<Email> fetchEmails() throws IOException {
        if (gmail == null) gmail = connect();

        List<Email> emails = new ArrayList<>();
        ListMessagesResponse response = gmail.users().messages().list("me")
                .setLabelIds(List.of("INBOX"))
                .setMaxResults(20L)
                .execute();
        if (response.getMessages() == null) return emails;

        for (Message item : response.getMessages()) {
            Message m = gmail.users().messages().get("me", item.getId())
                    .setFormat("full").execute();

            String body = findText(m.getPayload(), "text/plain");
            if (body.isEmpty()) body = findText(m.getPayload(), "text/html");

            LocalDateTime sentAt = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(m.getInternalDate()), ZoneId.systemDefault());

            emails.add(new Email(m.getId(), m.getThreadId(),
                    header(m, "From"), header(m, "Subject"),
                    cleaner.clean(body), sentAt));
        }
        return emails;
    }

    @Override
    public String myAddress() throws IOException {
        if (gmail == null) gmail = connect();
        return gmail.users().getProfile("me").execute().getEmailAddress();
    }

    @Override
    public Map<String, LocalDateTime> myLastReplies() throws IOException {
        if (gmail == null) gmail = connect();

        Map<String, LocalDateTime> replies = new HashMap<>();
        ListMessagesResponse response = gmail.users().messages().list("me")
                .setLabelIds(List.of("SENT"))
                .setMaxResults(50L)
                .execute();
        if (response.getMessages() == null) return replies;

        for (Message item : response.getMessages()) {
            Message m = gmail.users().messages().get("me", item.getId())
                    .setFormat("minimal").execute();
            LocalDateTime time = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(m.getInternalDate()), ZoneId.systemDefault());
            replies.merge(m.getThreadId(), time, (a, b) -> a.isAfter(b) ? a : b);
        }
        return replies;
    }

    private Gmail connect() throws IOException {
        NetHttpTransport transport = new NetHttpTransport();
        GsonFactory json = GsonFactory.getDefaultInstance();

        GoogleClientSecrets secrets;
        try (Reader reader = new FileReader("credentials.json")) {
            secrets = GoogleClientSecrets.load(json, reader);
        }

        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                transport, json, secrets, List.of(GmailScopes.GMAIL_READONLY))
                .setDataStoreFactory(new FileDataStoreFactory(new File("tokens")))
                .setAccessType("offline")
                .build();

        var receiver = new LocalServerReceiver.Builder().setPort(8888).build();
        var credential = new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");

        return new Gmail.Builder(transport, json, credential)
                .setApplicationName("InboxPilot")
                .build();
    }

    private String header(Message m, String name) {
        return m.getPayload().getHeaders().stream()
                .filter(h -> h.getName().equalsIgnoreCase(name))
                .map(MessagePartHeader::getValue)
                .findFirst().orElse("");
    }

    // An email can have parts inside parts, so this searches all of them
    private String findText(MessagePart part, String type) {
        if (type.equals(part.getMimeType())
                && part.getBody() != null && part.getBody().getData() != null) {
            return new String(part.getBody().decodeData(), StandardCharsets.UTF_8);
        }
        if (part.getParts() != null) {
            for (MessagePart child : part.getParts()) {
                String text = findText(child, type);
                if (!text.isEmpty()) return text;
            }
        }
        return "";
    }
}

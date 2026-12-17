package org.cosmiccuriosity.app;

import java.io.*;
import java.util.*;

public final class Card {
    public final String id, topic, title, source, body, summary;

    private Card(String[] fields) {
        id = fields[0];
        topic = fields[1];
        title = fields[2];
        source = fields[3];
        body = fields[4];
        int end = body.indexOf(". ");
        summary = end < 0 ? body : body.substring(0, end + 1);
    }

    public static List<Card> read(Reader reader) throws IOException {
        BufferedReader input = new BufferedReader(reader);
        List<Card> cards = new ArrayList<>();
        Set<String> ids = new HashSet<>(), texts = new HashSet<>();
        String line;
        while ((line = input.readLine()) != null) {
            String[] fields = line.split("\\t", -1);
            if (fields.length != 5 || line.length() > 2048)
                throw new IOException("Invalid record");
            for (String field : fields)
                if (field.trim().isEmpty()) throw new IOException("Missing field");
            Card card = new Card(fields);
            if (!ids.add(card.id)) throw new IOException("Repeated identifier");
            if (texts.add(card.body.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ")))
                cards.add(card);
        }
        if (cards.isEmpty()) throw new IOException("Empty catalog");
        return cards;
    }
}

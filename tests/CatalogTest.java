import org.cosmiccuriosity.app.Card;
import java.io.*;
import java.util.*;
import java.nio.file.*;

class CatalogTest {
    public static void main(String[] args) throws Exception {
        String data = Files.readString(Path.of("app/src/main/assets/cards.tsv"));
        List<Card> cards = Card.read(new StringReader(data));
        assert cards.size() == 6;
        assert cards.get(0).summary.equals("Separate what you observe from what you infer.");
        for (Card c : cards) {
            assert cards.stream().anyMatch(other -> other != c && other.topic.equals(c.topic));
            assert c.source.equals("Cosmic Curiosity original");
        }
        String row = "a\tt\tTitle\tAuthor\tA story\n";
        assert Card.read(new StringReader(row+"b\tt\tTitle\tAuthor\ta  STORY")).size()==1;
        for (String bad : List.of("", row+row, row.replace("Author",""),row+"bad",row+"x".repeat(2049))) {
            try { Card.read(new StringReader(bad)); throw new AssertionError(); }
            catch (IOException expected) {}
        }
        System.out.println("PASS catalog, attribution, summaries, topics, deduplication, malformed records");
    }
}

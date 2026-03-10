import java.util.*;

public class Prom4 {

    // n-gram size
    static final int N = 5;

    // ngram -> set of document IDs
    private HashMap<String, Set<String>> ngramIndex = new HashMap<>();

    // document -> list of its ngrams
    private HashMap<String, List<String>> documentNgrams = new HashMap<>();


    // Break document text into n-grams
    private List<String> generateNgrams(String text) {

        String[] words = text.toLowerCase().split("\\s+");
        List<String> ngrams = new ArrayList<>();

        for (int i = 0; i <= words.length - N; i++) {

            StringBuilder gram = new StringBuilder();

            for (int j = 0; j < N; j++) {
                gram.append(words[i + j]).append(" ");
            }

            ngrams.add(gram.toString().trim());
        }

        return ngrams;
    }


    // Add document to database
    public void addDocument(String docId, String text) {

        List<String> ngrams = generateNgrams(text);

        documentNgrams.put(docId, ngrams);

        for (String gram : ngrams) {

            ngramIndex.putIfAbsent(gram, new HashSet<>());
            ngramIndex.get(gram).add(docId);
        }

        System.out.println("Document " + docId + " indexed with " + ngrams.size() + " n-grams");
    }


    // Analyze document for plagiarism
    public void analyzeDocument(String docId) {

        List<String> ngrams = documentNgrams.get(docId);

        if (ngrams == null) {
            System.out.println("Document not found.");
            return;
        }

        HashMap<String, Integer> matchCount = new HashMap<>();

        for (String gram : ngrams) {

            Set<String> docs = ngramIndex.get(gram);

            if (docs != null) {

                for (String d : docs) {

                    if (!d.equals(docId)) {

                        matchCount.put(d,
                                matchCount.getOrDefault(d, 0) + 1);
                    }
                }
            }
        }

        for (Map.Entry<String, Integer> entry : matchCount.entrySet()) {

            String otherDoc = entry.getKey();
            int matches = entry.getValue();

            double similarity =
                    (matches * 100.0) / ngrams.size();

            System.out.println("Matched with " + otherDoc +
                    " → " + matches +
                    " n-grams → Similarity: " +
                    String.format("%.2f", similarity) + "%");

            if (similarity > 60) {
                System.out.println("⚠ PLAGIARISM DETECTED!");
            }
        }
    }


    public static void main(String[] args) {

        Prom4 detector = new Prom4();

        String essay1 = "machine learning is a field of artificial intelligence that uses data to learn patterns";
        String essay2 = "machine learning is a field of artificial intelligence that uses data to find patterns";
        String essay3 = "football is a popular sport played by many teams around the world";

        detector.addDocument("essay_001", essay1);
        detector.addDocument("essay_002", essay2);
        detector.addDocument("essay_003", essay3);

        System.out.println("\nAnalyzing essay_002:");
        detector.analyzeDocument("essay_002");
    }
}
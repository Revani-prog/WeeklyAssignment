import java.util.*;

class PlagiarismDetection {


    HashMap<String, Set<String>> index = new HashMap<>();

    HashMap<String, List<String>> documentNgrams = new HashMap<>();

    int N = 5;

    public List<String> generateNgrams(String text) {

        List<String> ngrams = new ArrayList<>();

        String[] words = text.toLowerCase().split("\\s+");

        for (int i = 0; i <= words.length - N; i++) {

            StringBuilder gram = new StringBuilder();

            for (int j = 0; j < N; j++) {
                gram.append(words[i + j]).append(" ");
            }

            ngrams.add(gram.toString().trim());
        }

        return ngrams;
    }

    public void addDocument(String docId, String text) {

        List<String> ngrams = generateNgrams(text);

        documentNgrams.put(docId, ngrams);

        for (String gram : ngrams) {

            index.putIfAbsent(gram, new HashSet<>());
            index.get(gram).add(docId);
        }

        System.out.println(docId + " added with " + ngrams.size() + " n-grams.");
    }

    public void analyzeDocument(String docId, String text) {

        List<String> ngrams = generateNgrams(text);

        System.out.println("Extracted " + ngrams.size() + " n-grams");

        HashMap<String, Integer> matchCount = new HashMap<>();

        for (String gram : ngrams) {

            if (index.containsKey(gram)) {

                for (String doc : index.get(gram)) {

                    matchCount.put(doc, matchCount.getOrDefault(doc, 0) + 1);
                }
            }
        }

        for (String doc : matchCount.keySet()) {

            int matches = matchCount.get(doc);

            double similarity = (matches * 100.0) / ngrams.size();

            System.out.println("Found " + matches + " matching n-grams with " + doc);
            System.out.println("Similarity: " + similarity + "%");

            if (similarity > 50) {
                System.out.println("PLAGIARISM DETECTED with " + doc);
            }
        }
    }

    public static void main(String[] args) {

        PlagiarismDetection pd = new PlagiarismDetection();

        String doc1 = "data structures and algorithms are important for computer science students";
        String doc2 = "algorithms and data structures are essential for computer science learning";

        pd.addDocument("essay_089.txt", doc1);
        pd.addDocument("essay_092.txt", doc2);

        String newEssay = "data structures and algorithms are important for computer science";

        pd.analyzeDocument("essay_123.txt", newEssay);
    }
}

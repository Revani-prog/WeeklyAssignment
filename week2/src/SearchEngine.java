
    import java.util.*;

    class TrieNode {
        HashMap<Character, TrieNode> children = new HashMap<>();
        boolean isEnd = false;
    }

    class SearchEngine {

        HashMap<String, Integer> frequency = new HashMap<>();
        TrieNode root = new TrieNode();

        void insertQuery(String query) {
            TrieNode node = root;
            for (char c : query.toCharArray()) {
                node.children.putIfAbsent(c, new TrieNode());
                node = node.children.get(c);
            }
            node.isEnd = true;
        }

        void addQuery(String query) {
            insertQuery(query);
            frequency.put(query, frequency.getOrDefault(query, 0) + 1);
        }

        TrieNode findNode(String prefix) {
            TrieNode node = root;
            for (char c : prefix.toCharArray()) {
                if (!node.children.containsKey(c))
                    return null;
                node = node.children.get(c);
            }
            return node;
        }

        void collect(TrieNode node, String prefix, List<String> results) {
            if (node.isEnd)
                results.add(prefix);

            for (char c : node.children.keySet()) {
                collect(node.children.get(c), prefix + c, results);
            }
        }

        List<String> search(String prefix) {

            TrieNode node = findNode(prefix);
            List<String> results = new ArrayList<>();

            if (node == null)
                return results;

            collect(node, prefix, results);

            PriorityQueue<String> pq =
                    new PriorityQueue<>((a, b) -> frequency.get(b) - frequency.get(a));

            pq.addAll(results);

            List<String> top = new ArrayList<>();

            int k = 10;
            while (!pq.isEmpty() && k-- > 0) {
                top.add(pq.poll() + " (" + frequency.get(top.size() < results.size() ? top.size() : 0) + ")");
            }

            return top;
        }

        void updateFrequency(String query) {
            frequency.put(query, frequency.getOrDefault(query, 0) + 1);
        }

        public static void main(String[] args) {

            SearchEngine se = new SearchEngine();

            se.addQuery("java tutorial");
            se.addQuery("javascript");
            se.addQuery("java download");
            se.addQuery("java tutorial");
            se.addQuery("java tutorial");
            se.addQuery("java 21 features");

            System.out.println(se.search("jav"));

            se.updateFrequency("java 21 features");
            se.updateFrequency("java 21 features");

            System.out.println(se.search("java"));
        }
    }


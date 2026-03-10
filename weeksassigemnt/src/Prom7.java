import java.util.*;

class TrieNode {
    Map<Character, TrieNode> children = new HashMap<>();
    boolean isEndOfWord = false;
    int frequency = 0; // frequency of the full query
}

public class Prom7 {

    private TrieNode root = new TrieNode();

    // Insert a query and update frequency
    public void insert(String query, int freq) {
        TrieNode node = root;
        for (char ch : query.toCharArray()) {
            node.children.putIfAbsent(ch, new TrieNode());
            node = node.children.get(ch);
        }
        node.isEndOfWord = true;
        node.frequency += freq;
    }

    // Search prefix and return top K suggestions
    public List<String> search(String prefix) {
        TrieNode node = root;
        for (char ch : prefix.toCharArray()) {
            if (!node.children.containsKey(ch)) {
                return Collections.emptyList();
            }
            node = node.children.get(ch);
        }

        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>(
                        (a, b) -> a.getValue().equals(b.getValue()) ?
                                a.getKey().compareTo(b.getKey()) :
                                a.getValue() - b.getValue());

        Map<String, Integer> allMatches = new HashMap<>();
        dfs(node, prefix, allMatches);

        for (Map.Entry<String, Integer> entry : allMatches.entrySet()) {
            pq.offer(entry);
            if (pq.size() > 10) pq.poll();
        }

        List<String> result = new ArrayList<>();
        while (!pq.isEmpty()) result.add(0, pq.poll().getKey());
        return result;
    }

    // Depth-first search to collect all queries under this node
    private void dfs(TrieNode node, String prefix, Map<String, Integer> map) {
        if (node.isEndOfWord) map.put(prefix, node.frequency);
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            dfs(entry.getValue(), prefix + entry.getKey(), map);
        }
    }

    // Update frequency of an existing query (or add if new)
    public void updateFrequency(String query) {
        insert(query, 1);
    }

    // Simple typo handling: find closest prefix by removing last char
    public List<String> searchWithTypo(String prefix) {
        List<String> result = search(prefix);
        if (!result.isEmpty()) return result;

        // fallback: remove last character until something matches
        while (prefix.length() > 0) {
            prefix = prefix.substring(0, prefix.length() - 1);
            result = search(prefix);
            if (!result.isEmpty()) return result;
        }
        return Collections.emptyList();
    }

    public static void main(String[] args) {
        Prom7 ac = new Prom7();

        // Insert sample queries
        ac.insert("java tutorial", 1234567);
        ac.insert("javascript", 987654);
        ac.insert("java download", 456789);
        ac.insert("java 21 features", 10);
        ac.insert("java 21 features update", 5);

        System.out.println("Search 'jav':");
        List<String> suggestions = ac.search("jav");
        for (int i = 0; i < suggestions.size(); i++) {
            System.out.println((i + 1) + ". " + suggestions.get(i));
        }

        // Update frequency
        ac.updateFrequency("java 21 features");
        ac.updateFrequency("java 21 features");

        System.out.println("\nAfter updating 'java 21 features':");
        suggestions = ac.search("java 21");
        for (String s : suggestions) {
            System.out.println(s);
        }

        // Typo handling
        System.out.println("\nSearch with typo 'javascri':");
        suggestions = ac.searchWithTypo("javascri");
        for (String s : suggestions) {
            System.out.println(s);
        }
    }
}
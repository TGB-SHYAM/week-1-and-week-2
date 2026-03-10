import java.util.*;

class Event {
    String url;
    String userId;
    String source;

    public Event(String url, String userId, String source) {
        this.url = url;
        this.userId = userId;
        this.source = source;
    }
}

public class Prom5 {

    // page -> visit count
    private HashMap<String, Integer> pageViews = new HashMap<>();

    // page -> unique users
    private HashMap<String, Set<String>> uniqueVisitors = new HashMap<>();

    // traffic source -> count
    private HashMap<String, Integer> trafficSources = new HashMap<>();


    // Process incoming event
    public void processEvent(Event event) {

        // Count page views
        pageViews.put(event.url,
                pageViews.getOrDefault(event.url, 0) + 1);

        // Track unique visitors
        uniqueVisitors.putIfAbsent(event.url, new HashSet<>());
        uniqueVisitors.get(event.url).add(event.userId);

        // Count traffic source
        trafficSources.put(event.source,
                trafficSources.getOrDefault(event.source, 0) + 1);
    }


    // Get Top 10 pages
    public void getDashboard() {

        System.out.println("\nTop Pages:");

        List<Map.Entry<String, Integer>> list =
                new ArrayList<>(pageViews.entrySet());

        // Sort by visit count descending
        list.sort((a, b) -> b.getValue() - a.getValue());

        int rank = 1;

        for (Map.Entry<String, Integer> entry : list) {

            if (rank > 10) break;

            String page = entry.getKey();
            int views = entry.getValue();
            int unique = uniqueVisitors.get(page).size();

            System.out.println(rank + ". " + page +
                    " - " + views + " views (" +
                    unique + " unique)");

            rank++;
        }

        System.out.println("\nTraffic Sources:");

        for (Map.Entry<String, Integer> entry : trafficSources.entrySet()) {

            System.out.println(entry.getKey() +
                    " → " + entry.getValue() + " visits");
        }
    }


    public static void main(String[] args) {

        Prom5 analytics = new Prom5();

        analytics.processEvent(new Event("/article/breaking-news", "user123", "google"));
        analytics.processEvent(new Event("/article/breaking-news", "user456", "facebook"));
        analytics.processEvent(new Event("/sports/championship", "user789", "google"));
        analytics.processEvent(new Event("/sports/championship", "user111", "direct"));
        analytics.processEvent(new Event("/sports/championship", "user123", "google"));
        analytics.processEvent(new Event("/tech/ai-news", "user222", "twitter"));

        analytics.getDashboard();
    }
}
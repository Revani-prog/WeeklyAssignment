import java.util.*;

class WebsiteTraffic {

    HashMap<String, Integer> pageViews = new HashMap<>();

    HashMap<String, Set<String>> uniqueVisitors = new HashMap<>();

    HashMap<String, Integer> trafficSources = new HashMap<>();

    public void processEvent(String url, String userId, String source) {


        pageViews.put(url, pageViews.getOrDefault(url, 0) + 1);


        uniqueVisitors.putIfAbsent(url, new HashSet<>());
        uniqueVisitors.get(url).add(userId);

        trafficSources.put(source, trafficSources.getOrDefault(source, 0) + 1);
    }

    public void getDashboard() {

        System.out.println("Top Pages:");

        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>((a, b) -> b.getValue() - a.getValue());

        pq.addAll(pageViews.entrySet());

        int count = 0;

        while (!pq.isEmpty() && count < 10) {

            Map.Entry<String, Integer> entry = pq.poll();

            String page = entry.getKey();
            int views = entry.getValue();
            int unique = uniqueVisitors.get(page).size();

            System.out.println((count + 1) + ". " + page +
                    " - " + views + " views (" + unique + " unique)");

            count++;
        }

        System.out.println("\nTraffic Sources:");

        for (String src : trafficSources.keySet()) {
            System.out.println(src + " : " + trafficSources.get(src));
        }
    }


    public static void main(String[] args) {

        WebsiteTraffic wt = new WebsiteTraffic();

        wt.processEvent("/article/breaking-news", "user_123", "google");
        wt.processEvent("/article/breaking-news", "user_456", "facebook");
        wt.processEvent("/sports/championship", "user_111", "google");
        wt.processEvent("/sports/championship", "user_222", "direct");
        wt.processEvent("/sports/championship", "user_333", "google");

        wt.getDashboard();
    }
}

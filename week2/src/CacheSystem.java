import java.util.*;

class Video {
    String id;
    String data;

    Video(String id, String data) {
        this.id = id;
        this.data = data;
    }
}

class CacheSystem {

    int L1_CAPACITY = 10000;
    int L2_CAPACITY = 100000;

    LinkedHashMap<String, Video> L1 = new LinkedHashMap<>(16, 0.75f, true) {
        protected boolean removeEldestEntry(Map.Entry<String, Video> e) {
            return size() > L1_CAPACITY;
        }
    };

    LinkedHashMap<String, Video> L2 = new LinkedHashMap<>(16, 0.75f, true) {
        protected boolean removeEldestEntry(Map.Entry<String, Video> e) {
            return size() > L2_CAPACITY;
        }
    };

    HashMap<String, Video> L3 = new HashMap<>();

    HashMap<String, Integer> accessCount = new HashMap<>();

    int l1Hits = 0, l2Hits = 0, l3Hits = 0;

    Video getVideo(String id) {

        if (L1.containsKey(id)) {
            l1Hits++;
            return L1.get(id);
        }

        if (L2.containsKey(id)) {
            l2Hits++;
            Video v = L2.get(id);
            promoteToL1(id, v);
            return v;
        }

        Video v = L3.get(id);

        if (v != null) {
            l3Hits++;
            L2.put(id, v);
            accessCount.put(id, 1);
        }

        return v;
    }

    void promoteToL1(String id, Video v) {
        int count = accessCount.getOrDefault(id, 0) + 1;
        accessCount.put(id, count);

        if (count > 5) {
            L1.put(id, v);
            L2.remove(id);
        }
    }

    void addToDatabase(String id, String data) {
        L3.put(id, new Video(id, data));
    }

    void invalidate(String id) {
        L1.remove(id);
        L2.remove(id);
        L3.remove(id);
        accessCount.remove(id);
    }

    void getStatistics() {

        int total = l1Hits + l2Hits + l3Hits;

        double l1Rate = total == 0 ? 0 : (l1Hits * 100.0) / total;
        double l2Rate = total == 0 ? 0 : (l2Hits * 100.0) / total;
        double l3Rate = total == 0 ? 0 : (l3Hits * 100.0) / total;

        System.out.println("L1 Hit Rate: " + l1Rate + "%");
        System.out.println("L2 Hit Rate: " + l2Rate + "%");
        System.out.println("L3 Hit Rate: " + l3Rate + "%");
        System.out.println("Overall Requests: " + total);
    }

    public static void main(String[] args) {

        CacheSystem cache = new CacheSystem();

        cache.addToDatabase("video_123", "Video Data 123");
        cache.addToDatabase("video_999", "Video Data 999");

        cache.getVideo("video_123");
        cache.getVideo("video_123");
        cache.getVideo("video_999");
        cache.getVideo("video_123");

        cache.getStatistics();
    }
}

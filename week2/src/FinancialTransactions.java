import java.util.*;

class Transaction {
    int id;
    int amount;
    String merchant;
    String account;
    long time;

    Transaction(int id, int amount, String merchant, String account, long time) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;
        this.time = time;
    }
}

class FinancialTransaction {

    List<Transaction> transactions = new ArrayList<>();

    void addTransaction(Transaction t) {
        transactions.add(t);
    }

    List<String> findTwoSum(int target) {
        HashMap<Integer, Transaction> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : transactions) {
            int complement = target - t.amount;

            if (map.containsKey(complement)) {
                Transaction other = map.get(complement);
                result.add("(" + other.id + "," + t.id + ")");
            }

            map.put(t.amount, t);
        }

        return result;
    }

    List<String> findTwoSumWithinTime(int target, long windowMillis) {
        HashMap<Integer, Transaction> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : transactions) {
            int complement = target - t.amount;

            if (map.containsKey(complement)) {
                Transaction other = map.get(complement);

                if (Math.abs(t.time - other.time) <= windowMillis) {
                    result.add("(" + other.id + "," + t.id + ")");
                }
            }

            map.put(t.amount, t);
        }

        return result;
    }

    List<List<Integer>> findKSum(int k, int target) {
        List<List<Integer>> result = new ArrayList<>();
        kSumHelper(0, k, target, new ArrayList<>(), result);
        return result;
    }

    void kSumHelper(int start, int k, int target, List<Integer> current, List<List<Integer>> result) {

        if (k == 0 && target == 0) {
            result.add(new ArrayList<>(current));
            return;
        }

        if (k == 0 || start >= transactions.size())
            return;

        for (int i = start; i < transactions.size(); i++) {

            current.add(transactions.get(i).id);

            kSumHelper(i + 1,
                    k - 1,
                    target - transactions.get(i).amount,
                    current,
                    result);

            current.remove(current.size() - 1);
        }
    }

    List<String> detectDuplicates() {

        HashMap<String, Set<String>> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : transactions) {

            String key = t.amount + "-" + t.merchant;

            map.putIfAbsent(key, new HashSet<>());
            map.get(key).add(t.account);
        }

        for (String key : map.keySet()) {
            if (map.get(key).size() > 1) {
                result.add(key + " accounts:" + map.get(key));
            }
        }

        return result;
    }

    public static void main(String[] args) {

        FinancialTransaction ft = new FinancialTransaction();

        ft.addTransaction(new Transaction(1, 500, "StoreA", "acc1", System.currentTimeMillis()));
        ft.addTransaction(new Transaction(2, 300, "StoreB", "acc2", System.currentTimeMillis()));
        ft.addTransaction(new Transaction(3, 200, "StoreC", "acc3", System.currentTimeMillis()));

        System.out.println(ft.findTwoSum(500));
        System.out.println(ft.findTwoSumWithinTime(500, 3600000));
        System.out.println(ft.findKSum(3, 1000));
        System.out.println(ft.detectDuplicates());
    }
}

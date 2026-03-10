import java.time.LocalDateTime;
import java.util.*;

class Transaction {
    int id;
    double amount;
    String merchant;
    String account;
    LocalDateTime time;

    public Transaction(int id, double amount, String merchant, String account, LocalDateTime time) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;
        this.time = time;
    }
}

public class Prom9 {

    List<Transaction> transactions = new ArrayList<>();

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    // Classic Two-Sum
    public List<int[]> findTwoSum(double target) {
        Map<Double, Transaction> map = new HashMap<>();
        List<int[]> result = new ArrayList<>();

        for (Transaction t : transactions) {
            double complement = target - t.amount;
            if (map.containsKey(complement)) {
                result.add(new int[]{map.get(complement).id, t.id});
            }
            map.put(t.amount, t);
        }

        return result;
    }

    // Two-Sum within time window (hours)
    public List<int[]> findTwoSumTimeWindow(double target, int hours) {
        List<int[]> result = new ArrayList<>();
        transactions.sort(Comparator.comparing(t -> t.time));

        for (int i = 0; i < transactions.size(); i++) {
            for (int j = i + 1; j < transactions.size(); j++) {
                long diff = java.time.Duration.between(transactions.get(i).time, transactions.get(j).time).toHours();
                if (diff > hours) break;
                if (transactions.get(i).amount + transactions.get(j).amount == target) {
                    result.add(new int[]{transactions.get(i).id, transactions.get(j).id});
                }
            }
        }
        return result;
    }

    // Duplicate detection: same amount, same merchant, different accounts
    public List<String> detectDuplicates() {
        Map<String, List<String>> map = new HashMap<>();
        List<String> duplicates = new ArrayList<>();

        for (Transaction t : transactions) {
            String key = t.merchant + "-" + t.amount;
            map.putIfAbsent(key, new ArrayList<>());
            map.get(key).add(t.account);
        }

        for (Map.Entry<String, List<String>> entry : map.entrySet()) {
            if (new HashSet<>(entry.getValue()).size() > 1) {
                duplicates.add(entry.getKey() + " → accounts: " + entry.getValue());
            }
        }
        return duplicates;
    }

    // K-Sum recursive helper
    public List<List<Integer>> findKSum(int k, double target) {
        List<List<Integer>> result = new ArrayList<>();
        findKSumHelper(0, k, target, new ArrayList<>(), result);
        return result;
    }

    private void findKSumHelper(int index, int k, double target, List<Integer> path, List<List<Integer>> result) {
        if (k == 0 && Math.abs(target) < 1e-6) {
            result.add(new ArrayList<>(path));
            return;
        }
        if (k == 0 || index == transactions.size()) return;

        // include
        path.add(transactions.get(index).id);
        findKSumHelper(index + 1, k - 1, target - transactions.get(index).amount, path, result);
        path.remove(path.size() - 1);
        // exclude
        findKSumHelper(index + 1, k, target, path, result);
    }

    public static void main(String[] args) {
        Prom9 fraud = new Prom9();

        fraud.addTransaction(new Transaction(1, 500, "Store A", "acc1", LocalDateTime.of(2026,3,10,10,0)));
        fraud.addTransaction(new Transaction(2, 300, "Store B", "acc2", LocalDateTime.of(2026,3,10,10,15)));
        fraud.addTransaction(new Transaction(3, 200, "Store C", "acc3", LocalDateTime.of(2026,3,10,10,30)));
        fraud.addTransaction(new Transaction(4, 500, "Store A", "acc2", LocalDateTime.of(2026,3,10,11,0)));

        System.out.println("Two-Sum 500:");
        for (int[] pair : fraud.findTwoSum(500)) {
            System.out.println(Arrays.toString(pair));
        }

        System.out.println("\nDuplicate Detection:");
        for (String dup : fraud.detectDuplicates()) {
            System.out.println(dup);
        }

        System.out.println("\nK-Sum 3 transactions summing 1000:");
        for (List<Integer> group : fraud.findKSum(3, 1000)) {
            System.out.println(group);
        }
    }
}
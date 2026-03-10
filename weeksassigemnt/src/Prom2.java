import java.util.*;

public class Prom2 {

    // productId -> stockCount
    private HashMap<String, Integer> stockMap = new HashMap<>();

    // productId -> waiting list
    private HashMap<String, Queue<Integer>> waitingList = new HashMap<>();


    // Add product with stock
    public void addProduct(String productId, int stock) {
        stockMap.put(productId, stock);
        waitingList.put(productId, new LinkedList<>());
    }


    // Check stock availability
    public int checkStock(String productId) {
        return stockMap.getOrDefault(productId, 0);
    }


    // Purchase item (thread safe)
    public synchronized String purchaseItem(String productId, int userId) {

        int stock = stockMap.getOrDefault(productId, 0);

        if (stock > 0) {

            stockMap.put(productId, stock - 1);

            return "Success! User " + userId +
                    " purchased item. Remaining stock: " + (stock - 1);
        }

        // Add to waiting list
        Queue<Integer> queue = waitingList.get(productId);
        queue.add(userId);

        return "Stock unavailable. User " + userId +
                " added to waiting list. Position #" + queue.size();
    }


    // Show waiting list
    public void showWaitingList(String productId) {

        Queue<Integer> queue = waitingList.get(productId);

        System.out.println("Waiting list for " + productId + ": " + queue);
    }


    public static void main(String[] args) {

     Prom2 manager = new Prom2();

        manager.addProduct("IPHONE15_256GB", 3);

        System.out.println("Stock Available: " +
                manager.checkStock("IPHONE15_256GB"));

        System.out.println(manager.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 67890));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 11111));

        // Stock finished
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 99999));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 88888));

        manager.showWaitingList("IPHONE15_256GB");
    }
}
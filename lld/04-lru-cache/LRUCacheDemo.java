import java.util.*;

// 1. Node of the doubly linked list
class Node {
    int key;
    int value;
    Node prev;
    Node next;

    Node(int key, int value) {
        this.key = key;
        this.value = value;
    }
}

// 2. Cache interface
interface Cache {
    int get(int key);
    void put(int key, int value);
}

// 3. LRUCache: HashMap for O(1) find + doubly linked list for O(1) order
class LRUCache implements Cache {
    private final int capacity;
    private final Map<Integer, Node> map = new HashMap<>();
    private final Node head = new Node(0, 0); // dummy: most recent is head.next
    private final Node tail = new Node(0, 0); // dummy: least recent is tail.prev

    LRUCache(int capacity) {
        this.capacity = capacity;
        head.next = tail;
        tail.prev = head;
    }

    // 4. get
    public synchronized int get(int key) {
        if (!map.containsKey(key)) {
            return -1;
        }
        Node node = map.get(key);
        remove(node);
        addFirst(node);
        return node.value;
    }

    // 5. put
    public synchronized void put(int key, int value) {
        if (map.containsKey(key)) {
            Node node = map.get(key);
            node.value = value;
            remove(node);
            addFirst(node);
            return;
        }
        if (map.size() == capacity) {
            Node lru = tail.prev;
            remove(lru);
            map.remove(lru.key);
            System.out.println("    evicted key " + lru.key);
        }
        Node node = new Node(key, value);
        addFirst(node);
        map.put(key, node);
    }

    // 6. list helpers
    private void addFirst(Node node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    private void remove(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    // for printing: most recent -> least recent
    String order() {
        StringBuilder sb = new StringBuilder("[");
        Node cur = head.next;
        while (cur != tail) {
            sb.append(cur.key).append("=").append(cur.value);
            if (cur.next != tail) {
                sb.append(", ");
            }
            cur = cur.next;
        }
        return sb.append("]").toString();
    }
}

// Demo: input + output (LeetCode 146 example, capacity 2)
public class LRUCacheDemo {
    public static void main(String[] args) {
        LRUCache cache = new LRUCache(2);

        cache.put(1, 1);
        System.out.println("put(1,1)          list " + cache.order());
        cache.put(2, 2);
        System.out.println("put(2,2)          list " + cache.order());
        System.out.println("get(1) = " + cache.get(1) + "        list " + cache.order());
        System.out.println("put(3,3)");
        cache.put(3, 3);
        System.out.println("                  list " + cache.order());
        System.out.println("get(2) = " + cache.get(2) + "       list " + cache.order());
        System.out.println("put(4,4)");
        cache.put(4, 4);
        System.out.println("                  list " + cache.order());
        System.out.println("get(1) = " + cache.get(1) + "       list " + cache.order());
        System.out.println("get(3) = " + cache.get(3) + "        list " + cache.order());
        System.out.println("get(4) = " + cache.get(4) + "        list " + cache.order());
        cache.put(3, 30);
        System.out.println("put(3,30) update  list " + cache.order());
    }
}

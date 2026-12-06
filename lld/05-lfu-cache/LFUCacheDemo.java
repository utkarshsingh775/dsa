import java.util.*;

// 1. Node: key, value and how many times it was used
class Node {
    int key;
    int value;
    int freq = 1;
    Node prev;
    Node next;

    Node(int key, int value) {
        this.key = key;
        this.value = value;
    }
}

// 2. DLL: one list per frequency, front = most recent, back = least recent
class DLL {
    Node head = new Node(0, 0);
    Node tail = new Node(0, 0);
    int size = 0;

    DLL() {
        head.next = tail;
        tail.prev = head;
    }

    void addFirst(Node node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
        size++;
    }

    void remove(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
        size--;
    }

    Node removeLast() {
        Node last = tail.prev;
        remove(last);
        return last;
    }
}

// 3. Cache interface
interface Cache {
    int get(int key);
    void put(int key, int value);
}

// 4. LFUCache
class LFUCache implements Cache {
    private final int capacity;
    private int minFreq = 0;
    private final Map<Integer, Node> keyMap = new HashMap<>();  // key -> node
    private final Map<Integer, DLL> freqMap = new HashMap<>();  // freq -> list of nodes with that freq

    LFUCache(int capacity) {
        this.capacity = capacity;
    }

    // 5. get
    public synchronized int get(int key) {
        if (!keyMap.containsKey(key)) {
            return -1;
        }
        Node node = keyMap.get(key);
        touch(node);
        return node.value;
    }

    // 6. put
    public synchronized void put(int key, int value) {
        if (capacity == 0) {
            return;
        }
        if (keyMap.containsKey(key)) {
            Node node = keyMap.get(key);
            node.value = value;
            touch(node);
            return;
        }
        if (keyMap.size() == capacity) {
            DLL minList = freqMap.get(minFreq);
            Node evicted = minList.removeLast();       // least freq, and LRU among them
            keyMap.remove(evicted.key);
            System.out.println("    evicted key " + evicted.key + " (freq " + evicted.freq + ")");
        }
        Node node = new Node(key, value);
        keyMap.put(key, node);
        freqMap.computeIfAbsent(1, f -> new DLL()).addFirst(node);
        minFreq = 1;                                   // new key always has freq 1
    }

    // 7. touch: move node from freq list f to f+1
    private void touch(Node node) {
        DLL oldList = freqMap.get(node.freq);
        oldList.remove(node);
        if (node.freq == minFreq && oldList.size == 0) {
            minFreq++;
        }
        node.freq++;
        freqMap.computeIfAbsent(node.freq, f -> new DLL()).addFirst(node);
    }

    // for printing: key=value(freq) per frequency
    String state() {
        StringBuilder sb = new StringBuilder();
        List<Integer> freqs = new ArrayList<>(freqMap.keySet());
        Collections.sort(freqs);
        for (int f : freqs) {
            DLL list = freqMap.get(f);
            if (list.size == 0) {
                continue;
            }
            sb.append("f").append(f).append(":[");
            Node cur = list.head.next;
            while (cur != list.tail) {
                sb.append(cur.key);
                if (cur.next != list.tail) {
                    sb.append(",");
                }
                cur = cur.next;
            }
            sb.append("] ");
        }
        return sb.append("minFreq=").append(minFreq).toString();
    }
}

// Demo: input + output (LeetCode 460 example, capacity 2)
public class LFUCacheDemo {
    public static void main(String[] args) {
        LFUCache cache = new LFUCache(2);

        cache.put(1, 1);
        System.out.println("put(1,1)   " + cache.state());
        cache.put(2, 2);
        System.out.println("put(2,2)   " + cache.state());
        System.out.println("get(1) = " + cache.get(1) + "   " + cache.state());
        System.out.println("put(3,3)");
        cache.put(3, 3);
        System.out.println("           " + cache.state());
        System.out.println("get(2) = " + cache.get(2) + "  " + cache.state());
        System.out.println("get(3) = " + cache.get(3) + "   " + cache.state());
        System.out.println("put(4,4)");
        cache.put(4, 4);
        System.out.println("           " + cache.state());
        System.out.println("get(1) = " + cache.get(1) + "  " + cache.state());
        System.out.println("get(3) = " + cache.get(3) + "   " + cache.state());
        System.out.println("get(4) = " + cache.get(4) + "   " + cache.state());
    }
}

public class MyHashMap<K, V> {

    private static final int DEFAULT_CAPACITY = 16;
    private MyLinkedList<Entry<K, V>>[] table;

    public static class Entry<K, V> {
        K key;
        V value;

        public Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Entry<?, ?> entry = (Entry<?, ?>) obj;
            return key.equals(entry.key);
        }
    }

   
    public MyHashMap() {
        table = new MyLinkedList[DEFAULT_CAPACITY];
        for (int i = 0; i < DEFAULT_CAPACITY; i++) {
            table[i] = new MyLinkedList<>();
        }
    }

    private int hash(K key) {
        return Math.abs(key.hashCode()) % DEFAULT_CAPACITY;
    }

    public void put(K key, V value) {
        int index = hash(key);
        MyLinkedList<Entry<K, V>> bucket = table[index];

        MyLinkedList.Node<Entry<K, V>> current = bucket.getHead();
        while (current != null) {
            if (current.data.key.equals(key)) {
                current.data.value = value;
                return;
            }
            current = current.next;
        }

        bucket.addLast(new Entry<>(key, value));
    }

    public V get(K key) {
        int index = hash(key);
        MyLinkedList<Entry<K, V>> bucket = table[index];

        MyLinkedList.Node<Entry<K, V>> current = bucket.getHead();
        while (current != null) {
            if (current.data.key.equals(key)) {
                return current.data.value;
            }
            current = current.next;
        }
        return null;
    }

    public boolean remove(K key) {
        int index = hash(key);
        MyLinkedList<Entry<K, V>> bucket = table[index];

        MyLinkedList.Node<Entry<K, V>> cur = bucket.getHead();
        while (cur != null) {
            if (cur.data.key.equals(key)) {
                return bucket.remove(cur.data);
            }
            cur = cur.next;
        }
        return false;
    }
}

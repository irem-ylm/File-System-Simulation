public class MyLinkedList<T> {

  
    public static class Node<T> {
        public T data;
        public Node<T> next;

        public Node(T data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public MyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    public void addLast(T item) {
        Node<T> newNode = new Node<>(item);

        if (head == null) {          
            head = newNode;
            tail = newNode;
        } else {                     
            tail.next = newNode;
            tail = newNode;
        }

        size++;
    }

    public boolean remove(T item) {
        if (head == null) {
            return false;
        }

        if (equalsNodeData(head.data, item)) {
            head = head.next;
            if (head == null) {
                tail = null;  
            }
            size--;
            return true;
        }

        Node<T> cur = head;
        while (cur.next != null) {
            if (equalsNodeData(cur.next.data, item)) {
        
                cur.next = cur.next.next;

             
                if (cur.next == null) {
                    tail = cur;
                }

                size--;
                return true;
            }
            cur = cur.next;
        }

        return false; 
    }

   
    private boolean equalsNodeData(T a, T b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    
    public int size() {
        return size;
    }

  
    public boolean isEmpty() {
        return size == 0;
    }


    public Node<T> getHead() {
        return head;
    }
}

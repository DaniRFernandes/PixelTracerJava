package pixeltracer;

/**
 * Liste doublement chaînée générique (équivalent de list.c)
 */
public class LinkedList<T> {

    // -------------------------------------------------------
    // Noeud
    // -------------------------------------------------------
    public static class Node<T> {
        public T data;
        public Node<T> prev;
        public Node<T> next;

        public Node(T data) {
            this.data = data;
            this.prev = null;
            this.next = null;
        }
    }

    // -------------------------------------------------------
    // Champs
    // -------------------------------------------------------
    private Node<T> head;
    private Node<T> tail;

    public LinkedList() {
        head = null;
        tail = null;
    }

    // -------------------------------------------------------
    // Insertion
    // -------------------------------------------------------
    public void insertHead(T data) {
        Node<T> node = new Node<>(data);
        if (head == null) {
            head = node;
            tail = node;
            return;
        }
        node.next = head;
        head.prev = node;
        head = node;
    }

    public void insertTail(T data) {
        Node<T> node = new Node<>(data);
        if (head == null) {
            head = node;
            tail = node;
            return;
        }
        node.prev = tail;
        tail.next = node;
        tail = node;
    }

    public void insertAfter(Node<T> ptr, T data) {
        if (ptr == null) return;
        if (ptr == tail) {
            insertTail(data);
            return;
        }
        Node<T> node = new Node<>(data);
        node.next = ptr.next;
        node.prev = ptr;
        if (ptr.next != null) ptr.next.prev = node;
        ptr.next = node;
    }

    // -------------------------------------------------------
    // Suppression
    // -------------------------------------------------------
    public void deleteHead() {
        if (head == null) return;
        if (head == tail) {
            head = null;
            tail = null;
            return;
        }
        head = head.next;
        head.prev = null;
    }

    public void deleteTail() {
        if (tail == null) return;
        if (head == tail) {
            head = null;
            tail = null;
            return;
        }
        tail = tail.prev;
        tail.next = null;
    }

    public void deleteNode(Node<T> node) {
        if (node == null) return;
        if (node == head) { deleteHead(); return; }
        if (node == tail) { deleteTail(); return; }
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    public void erase() {
        head = null;
        tail = null;
    }

    // -------------------------------------------------------
    // Accesseurs
    // -------------------------------------------------------
    public Node<T> getFirst() { return head; }
    public Node<T> getLast()  { return tail; }

    public Node<T> getNext(Node<T> node) {
        return (node == null) ? null : node.next;
    }

    public Node<T> getPrevious(Node<T> node) {
        return (node == null) ? null : node.prev;
    }

    public boolean isEmpty() { return head == null; }
}

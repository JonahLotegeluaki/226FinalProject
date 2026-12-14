package structures;

import java.util.List;
import java.util.ArrayList;

public class LinkedQueue<T> {
    private class Node {
        private T data;
        private Node next;

        private Node(T data) {
            this.data = data;
            next = null;
        }
    }

    private Node front;
    private Node rear;
    private int size;

    public LinkedQueue() {
        size = 0;
        front = null;
        rear = null;
    }

    public void enqueue(T item) {
        if (item == null)
            throw new IllegalArgumentException();
        Node n = new Node(item);
        if (isEmpty()) {
            front = n;
            rear = n;
        } else {
            rear.next = n;
            rear = n;
        }
        size++;
    }

    public T dequeue() {
        if (isEmpty())
            return null;
        T data = front.data;
        front = front.next;
        size--;
        return data;
    }

    public T peekFront() {
        if (isEmpty())
            return null;
        return front.data;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // OPTIONAL ===============
    public boolean checkSize() {
        int reccount = rec(0, front);
        if (reccount != size)
            return false;
        return true;
    }

    private int rec(int i, Node n) {
        if (n == null)
            return i;
        return rec(i + 1, n.next);
    }
    // ==========================

    @Override
    public String toString() {
        if (isEmpty())
            return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        appendNodesRecursively(front, sb);
        sb.append(']');
        return sb.toString();
    }

    public List<T> toList() {
        List<T> result = new ArrayList<>();

        Node current = front;

        while (current != null) {
            result.add(current.data);
            current = current.next;
        }

        return result;
    }

    private void appendNodesRecursively(Node current, StringBuilder result) {
        if (current == null)
            return;
        result.append(String.format(
                current.next == null ? "%s" : "%s, ",
                current.data.toString()));
        appendNodesRecursively(current.next, result);

    }

    // Excise a certain node from the queue
    public boolean remove(T item) {
        if (isEmpty() || item == null)
            return false;

        Node current = front;
        Node previous = null;
        while (current != null) {
            if (current.data.equals(item)) {
                // Removing the front node
                if (previous == null) {
                    front = current.next;
                } else {
                    previous.next = current.next;
                }

                // Removing the rear node
                if (current == rear) {
                    rear = previous;
                }
                size--;

                // Ensure both pointers are null if queue is empty
                if (size == 0) {
                    front = null;
                    rear = null;
                }
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }
}

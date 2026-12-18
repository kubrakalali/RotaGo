package acenta.ds;

import java.io.Serializable;
import java.util.NoSuchElementException;

public class MyQueue<T> implements Serializable {

    private static final long serialVersionUID = 1L;
    private Node<T> head;
    private Node<T> tail;
    private int size;

    private static class Node<T> implements Serializable {
        private static final long serialVersionUID = 1L;
        T data;
        Node<T> next;
        public Node(T data) { this.data = data; }
    }

    public MyQueue() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    public void enqueue(T data) {
        Node<T> newNode = new Node<>(data);
        if (tail == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    public T dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        T data = head.data;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return data;
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        return head.data;
    }

    public boolean isEmpty() { return head == null; }
    public int size() { return size; }
}
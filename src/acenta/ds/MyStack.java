package acenta.ds;

import java.io.Serializable;
import java.util.EmptyStackException;

public class MyStack<T> implements Serializable {

    private static final long serialVersionUID = 1L;
    private Node<T> top;
    private int size;

    private static class Node<T> implements Serializable {
        private static final long serialVersionUID = 1L;
        T data;
        Node<T> next;
        public Node(T data) { this.data = data; }
    }

    public MyStack() {
        this.top = null;
        this.size = 0;
    }

    public void push(T data) {
        Node<T> newNode = new Node<>(data);
        newNode.next = top;
        top = newNode;
        size++;
    }

    public T pop() {
        if (isEmpty()) {
            throw new EmptyStackException();
        }
        T data = top.data;
        top = top.next;
        size--;
        return data;
    }

    public T peek() {
        if (isEmpty()) {
            throw new EmptyStackException();
        }
        return top.data;
    }

    public boolean remove(T value) {
        java.util.ArrayList<T> items = new java.util.ArrayList<>();
        boolean removed = false;
        while (!isEmpty()) {
            T item = pop();
            if (!removed && java.util.Objects.equals(item, value)) {
                removed = true;
            } else {
                items.add(item);
            }
        }
        for (int i = items.size() - 1; i >= 0; i--) push(items.get(i));
        return removed;
    }

    public java.util.List<T> snapshot() {
        java.util.ArrayList<T> items = new java.util.ArrayList<>();
        for (Node<T> current = top; current != null; current = current.next) items.add(current.data);
        return items;
    }

    public boolean contains(T value) {
        for (Node<T> current = top; current != null; current = current.next) {
            if (java.util.Objects.equals(current.data, value)) return true;
        }
        return false;
    }

    public boolean isEmpty() { return top == null; }
    public int size() { return size; }
}
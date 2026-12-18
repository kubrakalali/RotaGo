package acenta.ds;

import acenta.model.Identifiable;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class MyLinkedList<T extends Identifiable> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Node<T> head;
    private Node<T> tail;
    private int size;
    
    private static class Node<T> implements Serializable {
        private static final long serialVersionUID = 1L;
        T data;
        Node<T> next;
        Node<T> prev;
        
        public Node(T data) {
            this.data = data;
        }
    }
    
    public MyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }
    
    public void add(T data) {
        Node<T> newNode = new Node<>(data);
        
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
        size++;
    }
    
    public T findById(Long id) {
        Node<T> current = head;
        while (current != null) {
            if (current.data.getID().equals(id)) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }
    
    public T removeById(Long id) {
        Node<T> current = head;
        
        while (current != null) {
            if (current.data.getID().equals(id)) {
                // DÃ¼ÄŸÃ¼mÃ¼ Ã§Ä±kar
                if (current.prev != null) {
                    current.prev.next = current.next;
                } else {
                    head = current.next;
                }
                
                if (current.next != null) {
                    current.next.prev = current.prev;
                } else {
                    tail = current.prev;
                }
                
                size--;
                return current.data;
            }
            current = current.next;
        }
        return null;
    }
    
    public boolean update(T oldData, T newData) {
        Node<T> current = head;
        
        while (current != null) {
            if (current.data.getID().equals(oldData.getID())) {
                current.data = newData;
                return true;
            }
            current = current.next;
        }
        return false;
    }
    
    public List<T> toList() {
        List<T> list = new ArrayList<>();
        Node<T> current = head;
        
        while (current != null) {
            list.add(current.data);
            current = current.next;
        }
        return list;
    }
    
    public ArrayList<T> toArrayList() {
        ArrayList<T> list = new ArrayList<>();
        Node<T> current = head;
        
        while (current != null) {
            list.add(current.data);
            current = current.next;
        }
        return list;
    }
    
    public int size() {
        return size;
    }
    
    public boolean isEmpty() {
        return size == 0;
    }
    
    public long getMaxID() {
        long max = 0;
        Node<T> current = head;
        
        while (current != null) {
            if (current.data.getID() > max) {
                max = current.data.getID();
            }
            current = current.next;
        }
        return max;
    }
    
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }
}
package acenta.ds;

import acenta.model.Identifiable;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MyBST<T extends Identifiable> implements Serializable {

    private static final long serialVersionUID = 1L;

    private BSTNode<T> root;

    private Comparator<T> comparator;

    public MyBST(Comparator<T> comparator) {
        this.comparator = comparator;
        this.root = null;
    }

    private static class BSTNode<T> implements Serializable {
        private static final long serialVersionUID = 1L;
        T data;
        BSTNode<T> left;
        BSTNode<T> right;

        public BSTNode(T data) {
            this.data = data;
        }
    }

    public void insert(T data) {
        this.root = insertRecursive(this.root, data);
    }

    private BSTNode<T> insertRecursive(BSTNode<T> current, T data) {
        if (current == null) return new BSTNode<>(data);

        int compareResult = comparator.compare(data, current.data);

        if (compareResult < 0) {
            current.left = insertRecursive(current.left, data);
        } else if (compareResult > 0) {
            current.right = insertRecursive(current.right, data);
        }
        return current;
    }
    
    public T findById(Long id) {
        if (id == null) return null;
        return findByIdRecursive(root, id);
    }

    private T findByIdRecursive(BSTNode<T> current, Long id) {
        if (current == null) return null;
        if (current.data.getID().equals(id)) return current.data;
        
        T foundInLeft = findByIdRecursive(current.left, id);
        if (foundInLeft != null) return foundInLeft;
        
        return findByIdRecursive(current.right, id);
    }
    
    public T remove(T data) {
        if (data == null || data.getID() == null) return null;
        Long targetId = data.getID();
        T found = findById(targetId);
        if (found == null) return null;

        // Kayıtların sıralama alanları (ad/soyad gibi) değişmiş olabilir.
        // Bu durumda klasik BST araması eski düğüm yolunu bulamayabilir.
        // Güvenli silme için kalan kayıtları yeniden ağaca yerleştir.
        List<T> remaining = new ArrayList<>();
        collectExceptId(root, targetId, remaining);
        root = null;
        for (T item : remaining) {
            insert(item);
        }
        return found;
    }

    private void collectExceptId(BSTNode<T> node, Long targetId, List<T> result) {
        if (node == null) return;
        collectExceptId(node.left, targetId, result);
        if (node.data.getID() == null || !node.data.getID().equals(targetId)) {
            result.add(node.data);
        }
        collectExceptId(node.right, targetId, result);
    }

    private BSTNode<T> removeRecursive(BSTNode<T> current, T data) {
        if (current == null) return null;

        int compareResult = comparator.compare(data, current.data);

        if (compareResult < 0) {
            current.left = removeRecursive(current.left, data);
        } else if (compareResult > 0) {
            current.right = removeRecursive(current.right, data);
        } else {
            if (current.left == null) return current.right;
            else if (current.right == null) return current.left;

            T smallestValue = findSmallestValue(current.right);
            current.data = smallestValue;
            current.right = removeRecursive(current.right, smallestValue);
        }
        return current;
    }
    
    private T findSmallestValue(BSTNode<T> root) {
        return root.left == null ? root.data : findSmallestValue(root.left);
    }
    
    public List<T> getSortedList() {
        List<T> list = new ArrayList<>();
        inOrderTraversal(root, list);
        return list;
    }

    private void inOrderTraversal(BSTNode<T> node, List<T> list) {
        if (node != null) {
            inOrderTraversal(node.left, list);
            list.add(node.data);
            inOrderTraversal(node.right, list);
        }
    }
    
    // ✅ DÜZELTİLDİ: Update metodu şimdi başarısızlık durumunda false döner
    public boolean update(T oldData, T newData) {
        if (oldData == null || newData == null || newData.getID() == null) return false;
        T existing = findById(oldData.getID());
        if (existing == null) return false;
        // Aynı kimlikli kayıt dışında başka kayıtla çakışan anahtar kabul edilir;
        // comparator eşitliği duplicate kaydı sessizce düşürebileceği için engelle.
        T sameId = findById(newData.getID());
        if (sameId != null && !sameId.getID().equals(existing.getID())) return false;
        remove(existing);
        insert(newData);
        return findById(newData.getID()) != null;
    }
}
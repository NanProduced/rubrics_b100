package concurrent.set;

import concurrent.node.LockFreeNode;

// Thread-safe set implementation using lock free synchronization

public class LockFreeSet {

    private final LockFreeNode head;
    private final LockFreeNode tail;

    public LockFreeSet() {
        // Sentinels
        tail = new LockFreeNode(null, null);
        head = new LockFreeNode(null, tail);
    }

    public boolean add(Object o) {
        while (true) {
            Window window = find(o);
            LockFreeNode pred = window.pred;
            LockFreeNode curr = window.curr;
            
            if (curr != tail && matches(curr, o)) {
                return false;
            } else {
                LockFreeNode newNode = new LockFreeNode(o, curr);
                if (pred.compareAndSetNext(curr, newNode, false, false)) {
                    return true;
                }
            }
        }
    }

    public boolean remove(Object o) {
        while (true) {
            Window window = find(o);
            LockFreeNode pred = window.pred;
            LockFreeNode curr = window.curr;
            
            if (curr == tail || !matches(curr, o)) {
                return false;
            } else {
                LockFreeNode succ = curr.getNext();
                // Logical deletion: try to mark curr.next
                if (!curr.compareAndSetNext(succ, succ, false, true)) {
                    continue;
                }
                // Physical deletion: try to advance pred.next over curr
                pred.compareAndSetNext(curr, succ, false, false);
                return true;
            }
        }
    }

    public boolean contains(Object o) {
        LockFreeNode curr = head.getNext();
        while (curr != tail) {
             if (curr.isMarked()) {
                  // If curr is marked, we should treat it as deleted.
                  // But traversing marked nodes is necessary to find the next valid node?
                  // Actually, getNext() gives us the next node regardless of mark.
                  curr = curr.getNext();
                  continue; 
             }
             
             int cmp = compareNodes(curr, o);
             if (cmp == 0) return true;
             if (cmp > 0) return false;
             
             curr = curr.getNext();
        }
        return false;
    }

    public boolean isEmpty() {
        LockFreeNode curr = head.getNext();
        while (curr != tail) {
            if (!curr.isMarked()) return false;
            curr = curr.getNext();
        }
        return true;
    }

    // Helper methods

    private boolean matches(LockFreeNode node, Object o) {
        return !node.isMarked() && compareNodes(node, o) == 0;
    }
    
    private int compareNodes(LockFreeNode node, Object o) {
        if (node == head) return -1;
        if (node == tail) return 1;
        return compare(node.get(), o);
    }
    
    private int compare(Object o1, Object o2) {
        if (o1 == o2) return 0;
        if (o1 == null) return -1;
        if (o2 == null) return 1;
        
        int h1 = o1.hashCode();
        int h2 = o2.hashCode();
        if (h1 < h2) return -1;
        if (h1 > h2) return 1;
        
        int i1 = System.identityHashCode(o1);
        int i2 = System.identityHashCode(o2);
        if (i1 < i2) return -1;
        if (i1 > i2) return 1;
        
        return 0;
    }
    
    private class Window {
        public LockFreeNode pred, curr;
        public Window(LockFreeNode pred, LockFreeNode curr) {
            this.pred = pred;
            this.curr = curr;
        }
    }
    
    private Window find(Object o) {
        LockFreeNode pred = null, curr = null, succ = null;
        boolean snip;

        retry: while (true) {
            pred = head;
            curr = pred.getNext();
            while (true) {
                succ = curr.getNext();
                // If curr is marked, it is logically deleted. Help physically remove it.
                while (curr.isMarked()) {
                     snip = pred.compareAndSetNext(curr, succ, false, false);
                     if (!snip) continue retry;
                     curr = succ;
                     succ = curr.getNext();
                }
                
                int cmp = compareNodes(curr, o);
                if (cmp >= 0) {
                    return new Window(pred, curr);
                }
                pred = curr;
                curr = succ;
            }
        }
    }
}

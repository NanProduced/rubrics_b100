package concurrent.set;
import java.util.concurrent.atomic.AtomicReference;

import concurrent.node.LockFreeNode;

// Thread-safe set implementation using lock free synchronization

public class LockFreeSet {

    // Internal data
    private final AtomicReference<LockFreeNode> head;

    // Basic constructor
    public LockFreeSet() {
        head = new AtomicReference<LockFreeNode>(null);
    }

    // Thread-safe add
    public boolean add(Object o) {
        while(true) {
            LockFreeNode pred = head.get();
            LockFreeNode curr = pred;

            while(curr != null) {
                LockFreeNode succ = curr.getNext();
                if(curr.isMarked()) {
                    pred.compareAndSetNext(curr, succ, false);
                    curr = succ;
                } else if(o == null ? curr.get() == null : o.equals(curr.get())) {
                    return false;
                } else {
                    pred = curr;
                    curr = succ;
                }
            }

            LockFreeNode newNode = new LockFreeNode(o, null);
            if(pred == null) {
                if(head.compareAndSet(null, newNode))
                    return true;
            } else if(pred.compareAndSetNext(null, newNode, false)) {
                return true;
            }
        }
    }

    // Thread-safe remove
    public boolean remove(Object o) {
        while(true) {
            LockFreeNode pred = head.get();
            LockFreeNode curr = pred;

            while(curr != null) {
                LockFreeNode succ = curr.getNext();
                if(curr.isMarked()) {
                    pred.compareAndSetNext(curr, succ, false);
                    curr = succ;
                } else if(o == null ? curr.get() == null : o.equals(curr.get())) {
                    if(curr.compareAndSetNext(succ, succ, true)) {
                        pred.compareAndSetNext(curr, succ, false);
                        return true;
                    }
                    return false;
                } else {
                    pred = curr;
                    curr = succ;
                }
            }
            return false;
        }
    }

    // Thread-safe search
    public boolean contains(Object o) {
        LockFreeNode curr = head.get();

        while(curr != null) {
            if(!curr.isMarked() && (o == null ? curr.get() == null : o.equals(curr.get())))
                return true;
            curr = curr.getNext();
        }
        return false;
    }

    // Thread-safe empty check
    public boolean isEmpty() {
        LockFreeNode curr = head.get();
        while(curr != null) {
            if(!curr.isMarked())
                return false;
            curr = curr.getNext();
        }
        return true;
    }
}
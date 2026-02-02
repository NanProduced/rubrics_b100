package concurrent.set;
import concurrent.node.LockFreeNode;

// Thread-safe set implementation using lock-free synchronization

public class LockFreeSet {

    // Internal data
    private final LockFreeNode head;

    // Basic constructor
    public LockFreeSet() {
        head = new LockFreeNode(null, null);
    }

    // Thread-safe add
    public boolean add(Object o) {
        while(true) {
            LockFreeNode[] predAndCurr = find(o);
            LockFreeNode pred = predAndCurr[0];
            LockFreeNode curr = predAndCurr[1];

            if(curr != null) {
                if(o == null ? curr.get() == null : o.equals(curr.get()))
                    return false;
            }

            LockFreeNode newNode = new LockFreeNode(o, curr);
            if(pred.compareAndSetNext(curr, newNode, false))
                return true;
        }
    }

    // Thread-safe remove
    public boolean remove(Object o) {
        while(true) {
            LockFreeNode[] predAndCurr = find(o);
            LockFreeNode pred = predAndCurr[0];
            LockFreeNode curr = predAndCurr[1];

            if(curr == null)
                return false;

            LockFreeNode next = curr.getNext();
            if(curr.compareAndSetNext(next, next, true)) {
                pred.compareAndSetNext(curr, next, false);
                return true;
            }
        }
    }

    // Thread-safe search
    public boolean contains(Object o) {
        LockFreeNode curr = head.getNext();
        while(curr != null) {
            if(curr.isMarked())
                curr = curr.getNext();
            else if(o == null ? curr.get() == null : o.equals(curr.get()))
                return true;
            else
                curr = curr.getNext();
        }
        return false;
    }

    // Thread-safe empty check
    public boolean isEmpty() {
        LockFreeNode curr = head.getNext();
        while(curr != null) {
            if(!curr.isMarked())
                return false;
            curr = curr.getNext();
        }
        return true;
    }

    private LockFreeNode[] find(Object o) {
        LockFreeNode pred = head;
        LockFreeNode curr = head.getNext();

        while(curr != null) {
            if(curr.isMarked()) {
                pred.compareAndSetNext(curr, curr.getNext(), false);
                curr = curr.getNext();
                continue;
            }

            boolean matches = o == null ? curr.get() == null : o.equals(curr.get());
            if(matches)
                return new LockFreeNode[]{pred, curr};

            pred = curr;
            curr = curr.getNext();
        }

        return new LockFreeNode[]{pred, null};
    }
}

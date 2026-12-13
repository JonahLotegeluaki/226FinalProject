package structures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class LinkedQueueTest {

    @Test
    public void testRemoveMiddleElement() {
        LinkedQueue<Integer> queue = new LinkedQueue<>();

        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);
        queue.enqueue(4);

        assertTrue(queue.remove(3));

        assertEquals(3, queue.size());
        assertEquals(Integer.valueOf(1), queue.dequeue());
        assertEquals(Integer.valueOf(2), queue.dequeue());
        assertEquals(Integer.valueOf(4), queue.dequeue());
        assertTrue(queue.isEmpty());
    }

    @Test
    public void testRemoveFrontAndRear() {
        LinkedQueue<Integer> queue = new LinkedQueue<>();

        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);

        // Remove front
        assertTrue(queue.remove(1));
        assertEquals(Integer.valueOf(2), queue.peekFront());

        // Remove rear
        assertTrue(queue.remove(3));
        assertEquals(1, queue.size());

        // Verify rear is still correctly maintained
        queue.enqueue(4);
        assertEquals(Integer.valueOf(2), queue.dequeue());
        assertEquals(Integer.valueOf(4), queue.dequeue());

        assertTrue(queue.isEmpty());
        assertTrue(queue.checkSize());
    }
}

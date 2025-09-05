package org.medsynth.backend.processor.plan;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Deque;

import static org.junit.jupiter.api.Assertions.*;

class TransactionContextTest {

    @Test
    void bundleId_returnsConstructorValue() {
        TransactionContext ctx = new TransactionContext("bundle-123");
        assertEquals("bundle-123", ctx.bundleId());
    }

    @Test
    void rememberAndResolveFullUrl_mapsAndResolves() {
        TransactionContext ctx = new TransactionContext("b");
        assertNull(ctx.resolveFullUrl("urn:uuid:a")); // not present yet

        ctx.rememberFullUrl("urn:uuid:a", "id-1");
        ctx.rememberFullUrl("urn:uuid:b", "id-2");

        assertEquals("id-1", ctx.resolveFullUrl("urn:uuid:a"));
        assertEquals("id-2", ctx.resolveFullUrl("urn:uuid:b"));
        assertNull(ctx.resolveFullUrl("urn:uuid:missing"));
    }

    @Test
    void rememberFullUrl_ignoresNullInputs() {
        TransactionContext ctx = new TransactionContext("b");
        // Should not throw and should not store anything
        ctx.rememberFullUrl(null, "id-1");
        ctx.rememberFullUrl("urn:uuid:a", null);

        assertNull(ctx.resolveFullUrl("urn:uuid:a"));
    }

    @Test
    void pushAndAppliedSteps_areLifo() {
        TransactionContext ctx = new TransactionContext("b");

        // Use mocks for TransactionEntry to avoid coupling to its implementation
        TransactionEntry<?> step1 = Mockito.mock(TransactionEntry.class);
        TransactionEntry<?> step2 = Mockito.mock(TransactionEntry.class);
        TransactionEntry<?> step3 = Mockito.mock(TransactionEntry.class);

        ctx.push(step1);
        ctx.push(step2);
        ctx.push(step3);

        Deque<TransactionEntry<?>> stack = ctx.appliedSteps();
        assertNotNull(stack);
        assertEquals(3, stack.size());

        // LIFO order: last pushed is first popped
        assertSame(step3, stack.pop());
        assertSame(step2, stack.pop());
        assertSame(step1, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void push_ignoresNull() {
        TransactionContext ctx = new TransactionContext("b");
        ctx.push(null); // should not throw
        assertTrue(ctx.appliedSteps().isEmpty());
    }

    @Test
    void putAndGet_storeAndRetrieveDifferentTypes() {
        TransactionContext ctx = new TransactionContext("b");

        ctx.put("int", 42);
        ctx.put("str", "hello");
        ctx.put("obj", new Dummy("x"));

        Integer i = ctx.get("int");
        String s = ctx.get("str");
        Dummy d = ctx.get("obj");
        Object missing = ctx.get("nope");

        assertEquals(42, i);
        assertEquals("hello", s);
        assertNotNull(d);
        assertEquals("x", d.v);
        assertNull(missing);
    }

    @Test
    void resolveFullUrl_absentReturnsNull() {
        TransactionContext ctx = new TransactionContext("b");
        assertNull(ctx.resolveFullUrl("urn:uuid:absent"));
    }

    // Simple helper class for type-safety test
    private static class Dummy {
        final String v;

        Dummy(String v) {
            this.v = v;
        }
    }
}

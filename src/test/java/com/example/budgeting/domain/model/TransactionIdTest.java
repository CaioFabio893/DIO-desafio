package com.example.budgeting.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TransactionIdTest {

    @Test
    void shouldGenerateUniqueIds() {
        TransactionId id1 = TransactionId.generate();
        TransactionId id2 = TransactionId.generate();

        assertNotEquals(id1, id2);
        assertNotNull(id1.value());
        assertNotNull(id2.value());
    }

    @Test
    void shouldCreateFromValidUuid() {
        UUID uuid = UUID.randomUUID();
        TransactionId id = TransactionId.of(uuid.toString());

        assertEquals(uuid, id.value());
    }

    @Test
    void shouldThrowOnInvalidUuid() {
        assertThrows(IllegalArgumentException.class, () -> TransactionId.of("invalid-uuid"));
    }

    @Test
    void shouldBeEqualForSameUuid() {
        UUID uuid = UUID.randomUUID();
        TransactionId id1 = new TransactionId(uuid);
        TransactionId id2 = new TransactionId(uuid);

        assertEquals(id1, id2);
    }
}

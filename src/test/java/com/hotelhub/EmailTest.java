package com.hotelhub.model.value;

import com.hotelhub.exception.InvalidEmailException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {

    @Test
    void acceptsAValidAddress() {
        assertEquals("ahmad@mail.com", Email.of("  ahmad@mail.com ").getValue());
    }

    @Test
    void l8_rejectsAnAddressWithoutAt() {
        assertThrows(InvalidEmailException.class, () -> Email.of("ahmad.mail.com"));
    }

    @Test
    void rejectsNullBlankAndBadShapes() {
        assertThrows(InvalidEmailException.class, () -> Email.of(null));
        assertThrows(InvalidEmailException.class, () -> Email.of(" "));
        assertThrows(InvalidEmailException.class, () -> Email.of("a@b"));
        assertThrows(InvalidEmailException.class, () -> Email.of("@mail.com"));
    }

    @Test
    void equalityIgnoresCase() {
        assertEquals(Email.of("Ahmad@Mail.com"), Email.of("ahmad@mail.com"));
    }
}

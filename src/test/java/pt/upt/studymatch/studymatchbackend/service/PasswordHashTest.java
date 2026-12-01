package pt.upt.studymatch.studymatchbackend.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordHashTest {
    @Test void saltAndVerification() {
        String one = PasswordHash.create("segredo");
        String two = PasswordHash.create("segredo");
        assertNotEquals(one, two);
        assertTrue(PasswordHash.matches("segredo", one));
        assertFalse(PasswordHash.matches("errada", one));
        assertFalse(PasswordHash.matches("segredo", "texto simples"));
        assertFalse(PasswordHash.matches("segredo", "pbkdf2$zz$bad$bad"));
    }
}

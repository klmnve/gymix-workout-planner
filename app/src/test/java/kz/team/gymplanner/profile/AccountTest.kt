package kz.team.gymplanner.profile

import org.junit.Assert.*
import org.junit.Test

class AccountTest {
    private fun account(password: String): Account {
        val salt = newSalt()
        return Account(1, "aruzhan", salt, hashPassword(password, salt, 1000), 1000)
    }

    @Test fun rightPassword() = assertTrue(account("Темір123").accepts("Темір123"))

    @Test
    fun wrongPassword() {
        val a = account("secret1")
        assertFalse(a.accepts("secret2"))
        assertFalse(a.accepts(""))
        assertFalse(a.accepts("Secret1"))
    }

    @Test fun passwordIsNotStored() = assertFalse(account("secret1").toString().contains("secret1"))

    @Test
    fun samePasswordDifferentHash() =
        assertNotEquals(account("secret1").hash, account("secret1").hash)

    /** RFC 7914, 11-бөлім: PBKDF2-HMAC-SHA256("passwd", "salt", 1) алғашқы 32 байт */
    @Test
    fun knownHash() =
        assertEquals(
            "VawEblbjCJ/sFpHCJUS2BflBhSFt3gRl5oudV8INrLw=",
            hashPassword("passwd", "c2FsdA==", 1),
        )

    @Test
    fun logins() {
        assertTrue(loginOk("Аружан_7"))
        assertFalse(loginOk("ab"))
        assertFalse(loginOk("a b c"))
        assertFalse(loginOk("   "))
        assertEquals("aruzhan", cleanLogin(" AruZhan "))
    }

    @Test
    fun formErrors() {
        assertEquals(AuthError.WRONG, checkAuth(false, "", "secret1", ""))
        assertNull(checkAuth(false, "aruzhan", "secret1", ""))
        assertEquals(AuthError.LOGIN, checkAuth(true, "ab", "secret1", "secret1"))
        assertEquals(AuthError.SHORT, checkAuth(true, "aruzhan", "123", "123"))
        assertEquals(AuthError.DIFFERENT, checkAuth(true, "aruzhan", "secret1", "secret2"))
        assertNull(checkAuth(true, "aruzhan", "secret1", "secret1"))
    }
}

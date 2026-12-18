package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    public void testUserGettersAndSetters() {
        User u = new User();
        u.setId(10);
        u.setUser("testuser");
        u.setPass("testpass");
        u.setEmail("test@example.com");
        u.setRuolo("admin");

        assertEquals(10, u.getId());
        assertEquals("testuser", u.getUser());
        assertEquals("testuser", u.getUsername());
        assertEquals("testpass", u.getPass());
        assertEquals("testpass", u.getPassword());
        assertEquals("test@example.com", u.getEmail());
        assertEquals("admin", u.getRuolo());
    }

    @Test
    public void testUserConstructors() {
        User u1 = new User("user1", "pass1");
        assertEquals("user1", u1.getUser());
        assertEquals("pass1", u1.getPass());
        assertEquals("user", u1.getRuolo());

        User u2 = new User(1, "admin1", "pass2", "admin@example.com", "admin");
        assertEquals(1, u2.getId());
        assertEquals("admin1", u2.getUser());
        assertEquals("admin@example.com", u2.getEmail());
        assertEquals("admin", u2.getRuolo());
    }
}

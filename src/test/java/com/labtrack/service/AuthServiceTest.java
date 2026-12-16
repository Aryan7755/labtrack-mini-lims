package com.labtrack.service;

import com.labtrack.dao.UserDAO;
import com.labtrack.model.*;
import com.labtrack.util.AppException;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    UserDAO dao = mock(UserDAO.class);
    Connection c = mock(Connection.class);
    AuthService svc = new AuthService(dao);

    User user(int fails) {
        User u = new User();
        u.setId(1L); u.setUsername("a"); u.setRole(Role.ANALYST); u.setActive(true);
        u.setFailedLogins(fails); u.setPasswordHash(BCrypt.hashpw("pw", BCrypt.gensalt(4)));
        return u;
    }

    @Test void successResetsCounter() throws Exception {
        when(dao.findByUsername(c, "a")).thenReturn(Optional.of(user(2)));
        assertEquals("a", svc.authenticate(c, "a", "pw").getUsername());
        verify(dao).setFailedLogins(c, 1L, 0);
    }
    @Test void wrongPasswordIncrementsCounter() throws Exception {
        when(dao.findByUsername(c, "a")).thenReturn(Optional.of(user(2)));
        assertThrows(AppException.Forbidden.class, () -> svc.authenticate(c, "a", "bad"));
        verify(dao).setFailedLogins(c, 1L, 3);
    }
    @Test void lockedAccountRejectedEvenWithCorrectPassword() throws Exception {
        when(dao.findByUsername(c, "a")).thenReturn(Optional.of(user(5)));
        assertThrows(AppException.Forbidden.class, () -> svc.authenticate(c, "a", "pw"));
        verify(dao, never()).setFailedLogins(any(), anyLong(), anyInt());
    }
    @Test void unknownUserRejected() throws Exception {
        when(dao.findByUsername(c, "x")).thenReturn(Optional.empty());
        assertThrows(AppException.Forbidden.class, () -> svc.authenticate(c, "x", "pw"));
    }
}

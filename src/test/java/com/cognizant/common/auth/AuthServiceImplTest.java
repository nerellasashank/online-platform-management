package com.cognizant.common.auth;

import com.cognizant.common.exception.ValidationException;
import com.cognizant.common.util.PasswordUtil;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AuthServiceImplTest — Unit tests for AuthServiceImpl
 *
 * Pattern: Mockito mocks UserRepository so no DB is needed.
 * Tests  : register, login, duplicate email, wrong password, logout
 */
@DisplayName("AuthServiceImpl Tests")
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    private AuthService authService;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        authService = new AuthServiceImpl(userRepository);
        // Clear session before each test
        Session.getInstance().clear();
    }

    @AfterEach
    void tearDown() throws Exception {
        Session.getInstance().clear();
        mocks.close();
    }

    // ── Register Tests ────────────────────────────────────────────────

    @Test
    @DisplayName("register() — success with valid inputs")
    void testRegisterSuccess() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            return new User.Builder()
                    .id(1L).name(u.getName()).email(u.getEmail())
                    .passwordHash(u.getPasswordHash()).role(Role.USER).build();
        });

        User user = authService.register("John Doe", "john@test.com", "password123");

        assertNotNull(user);
        assertEquals("John Doe", user.getName());
        assertEquals("john@test.com", user.getEmail());
        assertEquals(Role.USER, user.getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("register() — throws ValidationException for duplicate email")
    void testRegisterDuplicateEmail() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(ValidationException.class,
            () -> authService.register("Jane", "existing@test.com", "password123"),
            "Should throw ValidationException for duplicate email"
        );
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("register() — throws ValidationException for blank name")
    void testRegisterBlankName() {
        assertThrows(ValidationException.class,
            () -> authService.register("", "test@test.com", "password123"));
    }

    @Test
    @DisplayName("register() — throws ValidationException for invalid email")
    void testRegisterInvalidEmail() {
        assertThrows(ValidationException.class,
            () -> authService.register("John", "notanemail", "password123"));
    }

    @Test
    @DisplayName("register() — throws ValidationException for short password")
    void testRegisterShortPassword() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        assertThrows(ValidationException.class,
            () -> authService.register("John", "john@test.com", "abc"));
    }

    // ── Login Tests ───────────────────────────────────────────────────

    @Test
    @DisplayName("login() — success with correct credentials")
    void testLoginSuccess() {
        String hash = PasswordUtil.hash("correctPass");
        User mockUser = new User.Builder()
                .id(1L).name("John").email("john@test.com")
                .passwordHash(hash).role(Role.USER).build();

        when(userRepository.findByEmail("john@test.com"))
            .thenReturn(Optional.of(mockUser));

        User loggedIn = authService.login("john@test.com", "correctPass");

        assertNotNull(loggedIn);
        assertEquals("John", loggedIn.getName());
        assertTrue(Session.getInstance().isLoggedIn());
        assertEquals(loggedIn, Session.getInstance().getCurrentUser());
    }

    @Test
    @DisplayName("login() — throws ValidationException for wrong password")
    void testLoginWrongPassword() {
        String hash = PasswordUtil.hash("correctPass");
        User mockUser = new User.Builder()
                .id(1L).name("John").email("john@test.com")
                .passwordHash(hash).role(Role.USER).build();

        when(userRepository.findByEmail("john@test.com"))
            .thenReturn(Optional.of(mockUser));

        assertThrows(ValidationException.class,
            () -> authService.login("john@test.com", "wrongPass"));
        assertFalse(Session.getInstance().isLoggedIn());
    }

    @Test
    @DisplayName("login() — throws ValidationException for unknown email")
    void testLoginUnknownEmail() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(ValidationException.class,
            () -> authService.login("unknown@test.com", "password123"));
    }

    // ── Logout Tests ──────────────────────────────────────────────────

    @Test
    @DisplayName("logout() — clears the session")
    void testLogout() {
        String hash = PasswordUtil.hash("pass");
        User mockUser = new User.Builder()
                .id(1L).name("John").email("john@test.com")
                .passwordHash(hash).role(Role.USER).build();
        Session.getInstance().setCurrentUser(mockUser);
        assertTrue(Session.getInstance().isLoggedIn());

        authService.logout();

        assertFalse(Session.getInstance().isLoggedIn());
        assertNull(Session.getInstance().getCurrentUser());
    }
}

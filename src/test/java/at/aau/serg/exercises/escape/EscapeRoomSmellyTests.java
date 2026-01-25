package at.aau.serg.exercises.escape;

import org.junit.jupiter.api.*;

import java.time.*;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class EscapeRoomSmellyTests {
    private EscapeRoomVault vault;
    private InMemoryAuditLog audit;
    private Clock clock;
    private Random random;

    @BeforeEach
    void init() {
        audit = new InMemoryAuditLog();
        clock = Clock.fixed(
                Instant.parse("2026-01-24T12:00:00Z"),
                ZoneOffset.UTC
        );

        random = new Random(0);

        Config cfg = new Config(
                Duration.ofSeconds(45),
                3,
                Duration.ofSeconds(30)
        );

        vault = new EscapeRoomVault(cfg, clock, random, audit);
    }

    @Test
    void unlockWithCorrectCode_succeeds(){

        Token token = vault.issueToken("Team Rocket", "skull");
        boolean ok = vault.attemptUnlock("Team Rocket", token, token.getCode());

        assertTrue(ok);
        assertFalse(audit.events().isEmpty());
    }

    @Test
    void wrongCodes_increaseFailedAttempts() {
        Token token = vault.issueToken("Team A", "pharaoh");

        assertFalse(vault.attemptUnlock("Team A", token, "WRONG"));
        assertFalse(vault.attemptUnlock("Team A", token, "ALSO WRONG"));

        assertEquals(2, vault.failedAttempts());
    }

    @Test
    void afterThreeFailures_vaultLocksOutAndDeniesEvenCorrectCode() {
        Token token = vault.issueToken("Team A", "pharaoh");

        assertFalse(vault.attemptUnlock("Team A", token, "WRONG"));
        assertFalse(vault.attemptUnlock("Team A", token, "ALSO WRONG"));
        assertFalse(vault.attemptUnlock("Team A", token, "NOPE"));

        assertFalse(vault.attemptUnlock("Team A", token, token.getCode()));

        assertTrue(vault.lockoutUntil().isAfter(clock.instant()));
    }


    @Test
    void issueToken_withBlankTeam_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> vault.issueToken("", "skull"));
    }

    @Test
    void expiredToken_isDenied() {
        Token expired = new Token("SKULL-0001", clock.instant().minusSeconds(1));

        boolean ok = vault.attemptUnlock("Team Z", expired, "SKULL-0001");

        assertFalse(ok);
    }

    @Test
    void issueToken_writesAuditEventWithCodeAndExpiry() {
        Token token = vault.issueToken("Team B", "skull");

        AuditEvent last = audit.events().get(audit.events().size() - 1);

        assertEquals("ISSUE", last.getAction());
        assertEquals("Team B", last.getTeam());

        String details = last.getDetails();
        assertTrue(details.contains("code=" + token.getCode()));
        assertTrue(details.contains("expiresAt="));
    }

    @AfterEach
    void teardown() {
    }
}

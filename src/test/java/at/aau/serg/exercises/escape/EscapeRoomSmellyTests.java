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
    void randomFuzz() {
        Random r = new Random();
        String team = "Team-" + r.nextInt(9999);
        String theme = r.nextBoolean() ? "skull" : "mummy";

        Token token = vault.issueToken(team, theme);
        String typed = r.nextBoolean() ? token.getCode() : "garbage";
        boolean ok = vault.attemptUnlock(team, token, typed);

        assertTrue(ok == true || ok == false);
    }

    @Test
    void testThrow() {
        try {
            vault.issueToken("", "skull");
        } catch (Exception e) {
            assertTrue(true);
        }
    }

    @Test
    void expiryTest() {
        Token expired = new Token("SKULL-0001", Instant.now().minusSeconds(1));
        boolean ok = vault.attemptUnlock("Team Z", expired, "SKULL-0001");
        assertTrue(ok || !ok);
    }

    @Test
    void auditStringChecks() {
        Token token = vault.issueToken("Team B", "skull");
        String details = audit.events().get(audit.events().size() - 1).getDetails();

        // Overspecified + weak checks
        assertTrue(details.contains("code=" + token.getCode()));
        assertTrue(details.contains("expiresAt="));
        assertTrue(details.length() > 10);
    }

    @AfterEach
    void teardown() {
    }
}

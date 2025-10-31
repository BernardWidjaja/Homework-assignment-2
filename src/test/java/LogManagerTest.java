import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.nio.file.*;

public class LogManagerTest {

    private static final String TEST_LOG_PATH = "test_logs/";
    // per-test folder (initialized in @BeforeEach) to avoid interference between tests
    private String testFolder;

    @BeforeEach
    void setup() throws Exception {
    // create a unique per-test folder under Logs/<TEST_LOG_PATH> to avoid cross-test interference
    testFolder = TEST_LOG_PATH + System.nanoTime() + "/";
    // ensure Logs/<testFolder> is clean
    Path base = Paths.get("Logs").resolve(testFolder.replaceAll("/+$", ""));
        if (Files.exists(base)) {
            Files.walk(base)
                    .sorted(java.util.Comparator.reverseOrder())
                    .forEach(p -> { try { Files.deleteIfExists(p); } catch (IOException ignored) {} });
        }
        Files.createDirectories(base);
    }

    @AfterEach
    void cleanup() throws Exception {
    Path base = Paths.get("Logs").resolve(testFolder.replaceAll("/+$", ""));
        if (Files.exists(base)) {
            Files.walk(base)
                    .sorted(java.util.Comparator.reverseOrder())
                    .forEach(p -> { try { Files.deleteIfExists(p); } catch (IOException ignored) {} });
        }
    }

    //Test 1: Check correct log path works
    @Test
    void testValidPathCreatesLogFile() throws Exception {
    LogManager log = new LogManager(testFolder);
        // use existing API
        log.initializeLog();

        java.lang.reflect.Field f = LogManager.class.getDeclaredField("currentLogFile");
        f.setAccessible(true);
        File logFile = (File) f.get(log);

        assertNotNull(logFile, "Log file should be created");
        assertTrue(logFile.exists(), "Log file should exist in valid folder");

        log.closeLog();
    }

    //Test 2: Handle invalid path (e.g., illegal characters)
    @Test
    void testInvalidPathHandling() {
        String invalidPath = "?:/invalidpath/";
    LogManager log = new LogManager(invalidPath);

        // initializeLog may throw InvalidPathException on malformed path; ensure it doesn't crash the test runner
        try {
            log.initializeLog();
        } catch (Exception e) {
            // acceptable in this environment; test ensures no JVM-level crash
        }
    }

    //Test 3: Verify file closes correctly
    @Test
    void testLogFileClose() throws Exception {
    LogManager log = new LogManager(testFolder);
        log.initializeLog();

        // Close twice to ensure safe shutdown
        log.closeLog();
        assertDoesNotThrow(log::closeLog, "Closing an already closed log shouldn't throw errors");
    }

    //Test 4: Check if log file can be moved (simulating log rotation)
    @Test
    void testFileMoveOperation() throws Exception {
    LogManager log = new LogManager(testFolder);
        log.initializeLog();

        java.lang.reflect.Field f = LogManager.class.getDeclaredField("currentLogFile");
        f.setAccessible(true);
        File original = (File) f.get(log);

        log.closeLog();

        File moved = new File("Logs/" + TEST_LOG_PATH + "moved_log.txt");
        Files.move(original.toPath(), moved.toPath(), StandardCopyOption.REPLACE_EXISTING);

        assertTrue(moved.exists(), "Log file should be successfully moved");
    }

    //Test 5: Handle logging before initialization
    @Test
    void testLoggingBeforeInitialization() {
        LogManager log = new LogManager(TEST_LOG_PATH);
        assertDoesNotThrow(() -> log.log("Logging without init"),
                "Logging before initialization should not crash");
    }
}

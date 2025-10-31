import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Simple dummy LogManager to prevent null pointer errors during tests
class DummyLogManager extends LogManager {
    public DummyLogManager() {
        super("battery_test_logs");
    }
}

public class BatteryTest {

    private Battery battery;

    @BeforeEach
    void setup() {
        // prevent null log errors
        CapstoneProject.batteryLog = new DummyLogManager();
        CapstoneProject.overallLog = new DummyLogManager();

        battery = new Battery();
    }

    // Test if initial battery level is between 80 and 100
    @Test
    void testInitialBatteryLevelRange() {
        double level = Double.parseDouble(battery.getLevelString());
        assertTrue(level >= 80 && level <= 100,
                "Battery level should start between 80% and 100%");
    }

    // Test discharging decreases the battery level
    @Test
    void testDischargeReducesLevel() {
        double before = Double.parseDouble(battery.getLevelString());
        battery.discharge(10);
        double after = Double.parseDouble(battery.getLevelString());
        assertTrue(after <= before, "Battery should reduce after discharge");
    }

    // Test discharging with negative value prints an error but does not reduce battery
    @Test
    void testDischargeWithNegativeValue() {
        double before = Double.parseDouble(battery.getLevelString());
        battery.discharge(-5); // should catch exception and print error
        double after = Double.parseDouble(battery.getLevelString());
        assertEquals(before, after, "Battery should not change for negative discharge");
    }

    // Test isLow() correctly identifies low battery
    @Test
    void testIsLowBatteryDetection() {
        // forcibly discharge a lot
        battery.discharge(90);
        assertTrue(battery.isLow(), "Battery should be low after heavy discharge");
    }

    // Test getLevelString returns numeric string
    @Test
    void testGetLevelStringIsValid() {
        String levelStr = battery.getLevelString();
        assertTrue(levelStr.matches("\\d{2}\\.\\d"), "Battery string should be a number format like 85.0");
    }

    // Test recharge() runs without throwing exception
    @Test
    void testRechargeRunsSafely() {
        assertDoesNotThrow(() -> {
            battery.discharge(50);
            battery.recharge(); // should simulate charging safely
        }, "Recharge should run without throwing exceptions");
    }
}

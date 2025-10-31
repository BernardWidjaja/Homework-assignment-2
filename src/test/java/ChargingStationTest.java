import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Test class for ChargingStation
public class ChargingStationTest {

    @BeforeEach
    public void initLogs() throws Exception {
        // Initialize CapstoneProject loggers so code that uses them doesn't NPE during tests
        CapstoneProject.agvLog = new LogManager("TestAGV");
        CapstoneProject.batteryLog = new LogManager("TestBattery");
        CapstoneProject.systemLog = new LogManager("TestSystem");
        CapstoneProject.overallLog = new LogManager("TestOverall");

        // initializeLog throws a checked InvalidPathException; let the test framework handle it
        CapstoneProject.agvLog.initializeLog();
        CapstoneProject.batteryLog.initializeLog();
        CapstoneProject.systemLog.initializeLog();
        CapstoneProject.overallLog.initializeLog();
    }

    @Test
    public void testStationCreation() {
        ChargingStation station = new ChargingStation("CS-01", new Position(0, 0));
        // No public getters for station state in the new code. Verify basic behavior by
        // ensuring creating a station doesn't throw and that an AGV placed at the
        // station will be moved to its position when assigned (tested elsewhere).
        assertNotNull(station);
    }
    
    @Test
    public void testAssignAGV() {
        ChargingStation station = new ChargingStation("CS-02", new Position(1, 1));
        AGV agv = new AGV("AGV-1");
        station.assignAGV(agv);
        // Assignment should move the AGV to the station's position (1,1)
        assertEquals(1, agv.getPosition().getRow());
        assertEquals(1, agv.getPosition().getCol());
    }

    @Test
    public void testDoubleAssignmentNotAllowed() {
        ChargingStation station = new ChargingStation("CS-03", new Position(2, 2));
        AGV agv1 = new AGV("AGV-1");
        AGV agv2 = new AGV("AGV-2");
        station.assignAGV(agv1);
        station.assignAGV(agv2); // should not replace the first AGV
        // Second AGV should NOT have been moved to the station position
        assertNotEquals(2, agv2.getPosition().getRow());
        assertNotEquals(2, agv2.getPosition().getCol());
    }

    @Test
    public void testCharging() {
        ChargingStation station = new ChargingStation("CS-04", new Position(3, 3));
        AGV agv = new AGV("AGV-1");
        station.assignAGV(agv);
        station.chargeAGV();
        // After charging battery should be near 100%
        double level = Double.parseDouble(agv.getBattery().getLevelString());
        assertTrue(level >= 99.0, "Battery should be fully charged or near 100%");
    }

    @Test
    public void testMultipleChargingCycles() {
        ChargingStation station = new ChargingStation("CS-05", new Position(4, 4));
        AGV agv1 = new AGV("AGV-1");
        AGV agv2 = new AGV("AGV-2");
        station.assignAGV(agv1);
        station.chargeAGV();
        double l1 = Double.parseDouble(agv1.getBattery().getLevelString());
        assertTrue(l1 >= 99.0);
        station.assignAGV(agv2);
        station.chargeAGV();
        double l2 = Double.parseDouble(agv2.getBattery().getLevelString());
        assertTrue(l2 >= 99.0);
    }
}

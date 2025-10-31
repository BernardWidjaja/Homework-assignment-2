import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class AGVTest {

    private AGV agv;
    private Box testBox;
    private StorageArea storageArea;

    @BeforeAll
    static void initLogs() {
        // Initialize logs to avoid NullPointerException during log writes
        CapstoneProject.agvLog = new LogManager("test_logs");
        CapstoneProject.systemLog = new LogManager("test_logs");
        CapstoneProject.overallLog = new LogManager("test_logs");
        CapstoneProject.batteryLog = new LogManager("test_logs");
    }

    @BeforeEach
    void setup() {
        agv = new AGV("A1");
        // Use production constructors: Box(id, weight, content) and StorageArea(rows, cols)
        testBox = new Box("B1", "5", "test-item");
        storageArea = new StorageArea(5, 5);
    }

    //Test 1: Verify AGV initialization works properly
    @Test
    void testAGVInitialization() {
        assertEquals("A1", agv.getId(), "AGV ID should be set correctly");
        assertNotNull(agv.getBattery(), "AGV battery should be initialized");
        // Position exposes row/col in production code
        assertEquals(10, agv.getPosition().getRow(), "Initial row should be 10");
        assertEquals(10, agv.getPosition().getCol(), "Initial column should be 10");
        System.out.println("AGV initialization works correctly");
    }

    //Test 2: Moving AGV updates its position (no exception)
    @Test
    void testMoveToValidPosition() {
        Position target = new Position(20, 30);
        agv.moveTo(target);
        // Position does not override equals in production; compare row/col values
        assertEquals(target.getRow(), agv.getPosition().getRow(), "AGV should move to target row");
        assertEquals(target.getCol(), agv.getPosition().getCol(), "AGV should move to target column");
        System.out.println("AGV moved successfully to valid position");
    }

    //Test 3: Moving to null position triggers AGVException (handled gracefully)
    @Test
    void testMoveToNullPositionHandledGracefully() {
        assertDoesNotThrow(() -> agv.moveTo(null), "AGV should handle null target gracefully using exception");
        System.out.println("AGV handled null target without crashing");
    }

    //Test 4: Picking up a valid box should work
    @Test
    void testPickUpValidBox() {
        assertDoesNotThrow(() -> agv.pickUpBox(testBox), "AGV should pick up a valid box without exception");
        System.out.println("AGV picked up valid box successfully");
    }

    //Test 5: Dropping a box into a valid StorageArea works safely
    @Test
    void testDropBoxIntoStorageArea() {
        // Place the box at an empty slot so StorageArea.storeBox accepts it
        Position slot = storageArea.findEmptySlot();
        assertNotNull(slot, "Should find an empty slot in storage area");
        testBox.setPosition(slot.getRow(), slot.getCol());

        agv.pickUpBox(testBox);
        assertDoesNotThrow(() -> agv.dropBox(storageArea), "AGV should drop the carried box safely");

        // Verify the box was stored at the expected slot
        Box stored = storageArea.getBoxAt(slot.getRow(), slot.getCol());
        assertNotNull(stored, "Stored box should be present at the slot after drop");
        assertEquals(testBox.getId(), stored.getId(), "Stored box ID should match the dropped box");
        System.out.println("AGV dropped box into storage area successfully");
    }
}

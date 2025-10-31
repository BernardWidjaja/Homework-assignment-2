import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class StorageAreaTest {

    private StorageArea storageArea;
    private Box box1;

    @BeforeAll
    static void initLogger() {
        // Avoid NullPointerException from logs by creating system logger
        CapstoneProject.systemLog = new LogManager("test_logs");
    }

    @BeforeEach
    void setup() {
        storageArea = new StorageArea(5, 5);  // Use 5x5 storage area like in production main()
        box1 = new Box("B1", "10", "test item 1"); // id, weight, content
    }

    //Test 1: Storing a box at a position works
    @Test
    void testStoreBoxAtPosition() {
        // First find an empty slot to store box1
        Position emptySlot = storageArea.findEmptySlot();
        assertNotNull(emptySlot, "Should find an empty slot in storage area");
        
        // Store box1 at the empty position
        box1.setPosition(emptySlot.getRow(), emptySlot.getCol());
        storageArea.storeBox(box1);
        
        // Verify box1 can be found at that position
        Box foundBox = storageArea.getBoxAt(emptySlot.getRow(), emptySlot.getCol());
        assertNotNull(foundBox, "Box should be stored at the position");
        assertEquals(box1.getId(), foundBox.getId(), "Should find the stored box");
        System.out.println("Test 1 Passed: Box successfully stored");
    }

    // Test 2: Finding a box by ID works
    @Test
    void testFindBoxById() {
        // Store box1 at a known position
        Position emptySlot = storageArea.findEmptySlot();
        box1.setPosition(emptySlot.getRow(), emptySlot.getCol());
        storageArea.storeBox(box1);
        
        // Try to find box1 by ID
        Position foundPos = storageArea.findBoxById(box1.getId());
        assertNotNull(foundPos, "Should find position of stored box");
        assertEquals(emptySlot.getRow(), foundPos.getRow(), "Should find correct row");
        assertEquals(emptySlot.getCol(), foundPos.getCol(), "Should find correct column");
        System.out.println("Test 2 Passed: Box found by ID");
    }

    //Test 3: Finding empty slots works
    @Test
    void testFindEmptySlot() {
        // First slot should be empty
        Position slot1 = storageArea.findEmptySlot();
        assertNotNull(slot1, "Should find first empty slot");
        
        // Store box1 there
        box1.setPosition(slot1.getRow(), slot1.getCol());
        storageArea.storeBox(box1);
        
        // Should find another empty slot
        Position slot2 = storageArea.findEmptySlot();
        assertNotNull(slot2, "Should find second empty slot");
        assertNotEquals(slot1.getRow() * 5 + slot1.getCol(), 
                       slot2.getRow() * 5 + slot2.getCol(), 
                       "Should find a different empty slot");
        System.out.println("Test 3 Passed: Empty slot finding works");
    }

    //Test 4: Getting box at position works
    @Test
    void testGetBoxAtPosition() {
        // Set box position directly
        box1.setPosition(2, 2);
        storageArea.storeBox(box1);
        
        // Should find box1 at (2,2)
        Box foundBox = storageArea.getBoxAt(2, 2);
        assertNotNull(foundBox, "Should get box at stored position");
        assertEquals(box1.getId(), foundBox.getId(), "Should get correct box");
        
        // Should not find box at empty position
        Box emptyPos = storageArea.getBoxAt(0, 0);
        assertNull(emptyPos, "Should get null at empty position");
        System.out.println("Test 4 Passed: getBoxAt works correctly");
    }

    //Test 5: Storage area size is correct
    @Test
    void testStorageAreaSize() {
        // Test boundaries of storage area
        assertNull(storageArea.getBoxAt(-1, 0), "Should not allow negative row");
        assertNull(storageArea.getBoxAt(0, -1), "Should not allow negative column");
        assertNull(storageArea.getBoxAt(5, 0), "Should not allow row >= 5");
        assertNull(storageArea.getBoxAt(0, 5), "Should not allow column >= 5");
        
        // Test valid positions work
        // Set box position directly
        box1.setPosition(4, 4);
        storageArea.storeBox(box1);
        assertNotNull(storageArea.getBoxAt(4, 4), "Should allow position within bounds");
        System.out.println("Test 5 Passed: Storage area bounds work");
    }
}

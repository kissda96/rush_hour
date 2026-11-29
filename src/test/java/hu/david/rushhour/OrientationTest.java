package hu.david.rushhour;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrientationTest {

    @Test
    void shouldContainHorizontal() {
        assertEquals(
                Orientation.HORIZONTAL,
                Orientation.valueOf("HORIZONTAL")
        );
    }

    @Test
    void shouldContainVertical() {
        assertEquals(
                Orientation.VERTICAL,
                Orientation.valueOf("VERTICAL")
        );
    }
}
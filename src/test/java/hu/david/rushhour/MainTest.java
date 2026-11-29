package hu.david.rushhour;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void mainShouldRun() {

        assertDoesNotThrow(() ->
                Main.main(new String[]{}));
    }
}
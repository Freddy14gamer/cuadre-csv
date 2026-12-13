package dev.freddy.cuadre;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.nio.file.*;

class CuadreTest {
    @Test void treatsEquivalentAmountsAsEqual() {
        assertTrue(Cuadre.compare(List.of("A;1,1"), List.of("A;1.10")).isEmpty());
    }

    @Test void retainsDuplicateInsteadOfOverwriting() {
        var d = Cuadre.compare(List.of("A;1","A;2"),List.of("A;2")).getFirst();
        assertEquals("DUPLICADO", d.status());
        assertEquals("[1.00, 2.00]", d.sales());
    }

    @Test void detectsBothMissingSidesAndWrongAmount() {
        var result = Cuadre.compare(List.of("X;2","Y;4"),List.of("Y;3","Z;2"));
        assertEquals(List.of("SIN_COBRO","DIFERENCIA","SIN_VENTA"),
                result.stream().map(Cuadre.Difference::status).toList());
    }

    @Test void noSilentRounding() {
        assertThrows(IllegalArgumentException.class, () -> Cuadre.read(List.of("A;1.005")));
    }
}

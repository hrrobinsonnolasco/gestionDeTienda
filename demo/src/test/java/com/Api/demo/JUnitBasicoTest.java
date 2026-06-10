package com.Api.demo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PASO 1 — JUnit sin Spring.
 *
 * Aquí solo probamos lógica Java pura: no hay base de datos, no hay API, no hay mocks.
 * Maven ejecuta esta clase con: ./mvnw test
 */
class JUnitBasicoTest {

    @Test
    @DisplayName("suma dos números correctamente")
    void suma() {
        int resultado = 2 + 3;
        assertEquals(5, resultado);
    }

    @Test
    @DisplayName("lanza excepción cuando el carrito está vacío (simulación)")
    void carritoVacio_lanzaExcepcion() {
        boolean carritoVacio = true;

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> {
                    if (carritoVacio) {
                        throw new IllegalArgumentException("El carrito está vacío");
                    }
                }
        );

        assertEquals("El carrito está vacío", ex.getMessage());
    }
}

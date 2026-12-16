package edu.unam.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FormatoTextoTest {

    @Test
    void formateaNombresYApellidosConMayusculasIniciales() {
        assertEquals("Maribel", FormatoTexto.formatear("mariBeL"));
        assertEquals("Juan Carlos", FormatoTexto.formatear("  juan   CARLOS "));
        assertEquals("De la Cruz", FormatoTexto.formatear("de la cruz"));
        assertEquals("Pérez", FormatoTexto.formatear("pérez"));
    }

    @Test
    void formateaTitulosRespetandoConectoresYPuntuacion() {
        assertEquals("Cien Años de Soledad", FormatoTexto.formatear("cien AÑOS de soledad"));
        assertEquals("El Principito", FormatoTexto.formatear("EL PRINCIPITO"));
        assertEquals("Saint-Exupéry", FormatoTexto.formatear("saint-exupéry"));
    }

    @Test
    void devuelveVacioParaNulosOEnBlanco() {
        assertEquals("", FormatoTexto.formatear(null));
        assertEquals("", FormatoTexto.formatear("   "));
    }
}

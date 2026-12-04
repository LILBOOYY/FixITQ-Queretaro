package com.tecnm.fixitq;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.tecnm.fixitq.util.ValidadorCampus;
import org.junit.Test;

public class ValidadorCampusTest {

    @Test
    public void correoInstitucionalValido_retornaTrue() {
        assertTrue(ValidadorCampus.esCorreoInstitucionalValido("l21140001@itq.edu.mx"));
        assertTrue(ValidadorCampus.esCorreoInstitucionalValido("  DOCENTE@ITQ.EDU.MX  "));
    }

    @Test
    public void correoExternoOVacio_retornaFalse() {
        assertFalse(ValidadorCampus.esCorreoInstitucionalValido("usuario@gmail.com"));
        assertFalse(ValidadorCampus.esCorreoInstitucionalValido("alumno@itq.edu.com"));
        assertFalse(ValidadorCampus.esCorreoInstitucionalValido(""));
        assertFalse(ValidadorCampus.esCorreoInstitucionalValido(null));
    }

    @Test
    public void coordenadasDentroDelCampus_retornaTrue() {
        assertTrue(ValidadorCampus.estaDentroDelCampus(20.6065, -100.4090));
    }

    @Test
    public void coordenadasFueraDelCampus_retornaFalse() {
        assertFalse(ValidadorCampus.estaDentroDelCampus(20.7000, -100.3000));
    }
}
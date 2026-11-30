package com.constancias.alumnos;

import com.constancias.alumnos.infrastructure.persistence.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InscripcionTest {
    private Inscripcion inscripcion(boolean alumnoActivo, String estatus, boolean vigente) {
        var alumno = new Alumno("2026001", "Ana Ejemplo", "ana@example.test", "Sistemas", alumnoActivo);
        var periodo = new Periodo("2026-2", LocalDate.of(2026,8,1), LocalDate.of(2026,12,31), vigente);
        return new Inscripcion(alumno, periodo, (short)3, estatus);
    }
    @Test void activaVigentePermiteEmitir() { assertTrue(inscripcion(true,"ACTIVA",true).permiteConstancia()); }
    @Test void bajaVigenteRechazaEmision() { assertFalse(inscripcion(true,"BAJA",true).permiteConstancia()); }
    @Test void activaHistoricaRechazaEmision() { assertFalse(inscripcion(true,"ACTIVA",false).permiteConstancia()); }
    @Test void bajaHistoricaRechazaEmision() { assertFalse(inscripcion(true,"BAJA",false).permiteConstancia()); }
    @Test void alumnoInactivoRechazaEmision() { assertFalse(inscripcion(false,"ACTIVA",true).permiteConstancia()); }
    @Test void estatusDesconocidoRechazaEmision() { assertFalse(inscripcion(true,"PENDIENTE",true).permiteConstancia()); }
}

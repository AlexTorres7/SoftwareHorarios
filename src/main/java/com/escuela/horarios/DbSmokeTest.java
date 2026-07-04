package com.escuela.horarios;

import com.escuela.horarios.model.*;
import com.escuela.horarios.persistence.JpaUtil;
import jakarta.persistence.EntityManager;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * Prueba de humo (Fase 1): arranca JPA, crea el esquema en SQLite, inserta un
 * conjunto de datos de ejemplo y los lee de vuelta. Sirve para confirmar que
 * la capa de persistencia (Hibernate + SQLite + entidades) funciona antes de
 * construir la interfaz.
 *
 * Ejecutar con:
 *   mvn -q compile exec:java -Dexec.mainClass="com.escuela.horarios.DbSmokeTest"
 */
public class DbSmokeTest {

    public static void main(String[] args) {
        System.out.println(">> Iniciando prueba de humo de la BD...");

        // 1) Insertar datos de ejemplo
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Licenciatura lic = new Licenciatura("Ingeniería en Sistemas");
            Materia calculo = new Materia("Cálculo I", lic);
            Materia progra = new Materia("Programación I", lic);
            lic.addMateria(calculo);
            lic.addMateria(progra);
            em.persist(lic); // cascada persiste también las materias

            Maestro maestro = new Maestro("Juan Pérez", 20, 16);
            maestro.addDisponibilidad(
                    new DisponibilidadSlot(DayOfWeek.SATURDAY, LocalTime.of(8, 0), LocalTime.of(12, 0)));
            maestro.addDisponibilidad(
                    new DisponibilidadSlot(DayOfWeek.SATURDAY, LocalTime.of(13, 0), LocalTime.of(17, 0)));
            em.persist(maestro); // cascada persiste la disponibilidad

            // Relación maestro <-> materia (Sección 2)
            em.persist(new MaestroMateria(maestro, calculo));
            em.persist(new MaestroMateria(maestro, progra));

            em.getTransaction().commit();
            System.out.println(">> Datos de ejemplo insertados.");
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }

        // 2) Leer de vuelta y mostrar
        em = JpaUtil.getEntityManager();
        try {
            List<MaestroMateria> relaciones = em.createQuery(
                    "SELECT mm FROM MaestroMateria mm", MaestroMateria.class).getResultList();

            System.out.println(">> Relaciones maestro-materia encontradas: " + relaciones.size());
            for (MaestroMateria mm : relaciones) {
                Maestro m = mm.getMaestro();
                Materia mat = mm.getMateria();
                String disp = m.getDisponibilidad().stream()
                        .map(DisponibilidadSlot::toString)
                        .reduce((a, b) -> a + "; " + b)
                        .orElse("(sin disponibilidad)");

                System.out.printf(
                        "   %s | %s | %s | contrato=%d | asignadas=%d | %s%n",
                        m.getNombre(),
                        mat.getLicenciatura().getNombre(),
                        mat.getNombre(),
                        m.getHorasContrato(),
                        m.getHorasAsignadas(),
                        disp);
            }
        } finally {
            em.close();
        }

        JpaUtil.shutdown();
        System.out.println(">> Prueba de humo COMPLETADA con éxito. La BD funciona.");
    }
}

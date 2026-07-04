package com.escuela.horarios.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Punto único de acceso a JPA/Hibernate.
 *
 * Mantiene un {@link EntityManagerFactory} (caro de crear) como singleton
 * durante toda la vida de la aplicación. Cada operación de BD debe pedir un
 * {@link EntityManager} nuevo con {@link #getEntityManager()} y cerrarlo al
 * terminar.
 *
 * La base de datos SQLite se guarda en la carpeta del usuario:
 *   <user.home>/.horarios-escuela/horarios.db
 * así el archivo persiste aunque la app se reinstale o se mueva el .exe.
 */
public final class JpaUtil {

    private static final String PERSISTENCE_UNIT = "horariosPU";
    private static EntityManagerFactory emf;

    private JpaUtil() {
    }

    private static synchronized EntityManagerFactory getFactory() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory(
                    PERSISTENCE_UNIT, buildOverrides());
        }
        return emf;
    }

    /** Sobrescribe la URL de la BD para que apunte a la carpeta del usuario. */
    private static Map<String, Object> buildOverrides() {
        Path dir = Path.of(System.getProperty("user.home"), ".horarios-escuela");
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            throw new RuntimeException(
                    "No se pudo crear la carpeta de datos: " + dir, e);
        }
        Path dbFile = dir.resolve("horarios.db");

        Map<String, Object> props = new HashMap<>();
        props.put("jakarta.persistence.jdbc.url", "jdbc:sqlite:" + dbFile.toAbsolutePath());
        return props;
    }

    /** Devuelve un EntityManager nuevo. El llamador es responsable de cerrarlo. */
    public static EntityManager getEntityManager() {
        return getFactory().createEntityManager();
    }

    /** Cierra el factory al salir de la aplicación. */
    public static synchronized void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            emf = null;
        }
    }
}

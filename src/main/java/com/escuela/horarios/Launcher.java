package com.escuela.horarios;

import javafx.application.Application;

/**
 * Lanzador de la aplicación.
 *
 * Existe como clase separada (que NO extiende Application) para evitar el
 * clásico error "JavaFX runtime components are missing" cuando la app se
 * ejecuta desde un JAR con JavaFX en el classpath. Es el main que debe usar
 * el empaquetado final (jpackage) y el plugin javafx:run.
 */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}

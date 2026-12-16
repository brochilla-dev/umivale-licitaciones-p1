package com.umivale.licitaciones.ui;

/**
 * Clase auxiliar de arranque para poder lanzar la aplicación JavaFX directamente
 * desde IDEs (VS Code / IntelliJ) o desde un .exe empaquetado con jpackage,
 * sin requerir configuración manual de module-path para JavaFX.
 */
public class Launcher {

    public static void main(String[] args) {
        // Delega el arranque directamente en el método main de la ventana principal JavaFX
        MainApp.main(args);
    }
}

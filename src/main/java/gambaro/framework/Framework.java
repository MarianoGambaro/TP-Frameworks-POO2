package gambaro.framework;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Scanner;

public class Framework {
    private List<Accion> accionesCargadas = new ArrayList<>();

    //para inicializar el framework leyendo el archivo de configuración
    public void iniciar(String configPath) {
        Properties prop = new Properties();

        //use getResourcesAsStream para usar los recursos del ide
        try (java.io.InputStream input = Framework.class.getClassLoader().getResourceAsStream(configPath)) {
            if (input == null) {
                System.err.println("No se pudo encontrar el archivo de configuración en resources: " + configPath);
                return;
            }

            prop.load(input);
            String accionesProp = prop.getProperty("acciones"); //lee las acciones

            if (accionesProp != null && !accionesProp.isEmpty()) {
                String[] clasesArray = accionesProp.split(";"); //split de Nclases con ;

                for (String nombreClase : clasesArray) {
                    nombreClase = nombreClase.trim();
                    //carga la clase dinamicamente por su nombre en formato String(con reflection)
                    Class<?> nombre = Class.forName(nombreClase);

                    //instancia el objeto y lo castea a la interface Accion
                    Accion accion = (Accion) nombre.getDeclaredConstructor().newInstance();

                    accionesCargadas.add(accion);
                }
            }

        } catch (IOException e) {
            System.err.println("Error al leer el archivo de configuración: " + e.getMessage());
            return;
        } catch (Exception e) {
            System.err.println("Error al cargar las clases por Reflections: " + e.getMessage());
            return;
        }

        //muestra el menu luego de cargar las acciones
        bucleMenu();
    }

    private void bucleMenu() {
        Scanner scanner = new Scanner(System.in);

        //colores
        String RESET = "\u001B[0m";
        String AZUL_NEON = "\u001B[36m";
        String VERDE = "\u001B[32m";
        String AMARILLO = "\u001B[33m";
        String ROJO = "\u001B[31m";
        String ENFASIS = "\u001B[1m";

        while (true) {
            // limpia la pantalla visualmente en la consola
            System.out.print("\033[H\033[2J");
            System.out.flush();

            System.out.println(AZUL_NEON + "==================================================" + RESET);
            System.out.println(AZUL_NEON + "||" + ENFASIS + "         FRAMEWORK V1.1 - MENÚ MODERNO          " + RESET + AZUL_NEON + "||" + RESET);
            System.out.println(AZUL_NEON + "==================================================" + RESET);
            System.out.println(" Seleccione una opción utilizando el número:\n");

            // Listamos las opciones del cliente con colores
            for (int i = 0; i < accionesCargadas.size(); i++) {
                Accion accion = accionesCargadas.get(i);
                System.out.println("  " + VERDE + "[" + (i + 1) + "]" + RESET + ENFASIS + " " + accion.nombreItemMenu() + RESET);
                System.out.println("      " + AMARILLO + "→ " + accion.descripcionItemMenu() + RESET);
                System.out.println();
            }

            // Opción de salir
            System.out.println("  " + ROJO + "[0] Salir del programa" + RESET);
            System.out.println(AZUL_NEON + "==================================================" + RESET);
            System.out.print(ENFASIS + "Opción ingresar > " + RESET);

            String entrada = scanner.nextLine();

            try {
                int opcion = Integer.parseInt(entrada);

                if (opcion == 0) {
                    System.out.println("\n" + ROJO + "Programa terminado de forma segura." + RESET);
                    break;
                }

                int indexAccion = opcion - 1;
                if (indexAccion >= 0 && indexAccion < accionesCargadas.size()) {
                    Accion accionSeleccionada = accionesCargadas.get(indexAccion);

                    System.out.println("\n" + AZUL_NEON + "--------------------------------------------------" + RESET);
                    System.out.println(VERDE + "Ejecutando: " + accionSeleccionada.nombreItemMenu() + RESET);
                    System.out.println(AZUL_NEON + "--------------------------------------------------" + RESET);

                    // Ejecuta la lógica del cliente
                    accionSeleccionada.ejecutar();

                    System.out.println(AZUL_NEON + "--------------------------------------------------" + RESET);
                    System.out.print(AMARILLO + "Presione ENTER para volver al menú..." + RESET);
                    scanner.nextLine();
                } else {
                    System.out.println("\n" + ROJO + "[!] Opción inválida. Intente de nuevo." + RESET);
                    Thread.sleep(1500);
                }

            } catch (NumberFormatException e) {
                System.out.println("\n" + ROJO + "[!] Por favor, ingrese un número válido." + RESET);
                try {
                    Thread.sleep(1500);
                } catch (Exception ignored) {
                }
            } catch (Exception e) {
                System.out.println("\n" + ROJO + "[!] Error al ejecutar la acción: " + e.getMessage() + RESET);
                try {
                    Thread.sleep(2000);
                } catch (Exception ignored) {
                }
            }
        }
    }
}

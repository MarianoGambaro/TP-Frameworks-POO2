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
        boolean salir = false;

        while (!salir) {
            System.out.println("Bienvenido, estas son sus opciones:");
            int i = 1;
            for (Accion accion : accionesCargadas) {
                System.out.println(i + ". " + accion.nombreItemMenu() + " (" + accion.descripcionItemMenu() + ")");
                i++;
            }
            System.out.println(i + ". Salir");
            System.out.print("Ingrese su opción: ");

            try {
                int opcion = Integer.parseInt(scanner.nextLine());

                if (opcion == i) {
                    //si elige salir
                    salir = true;
                    System.out.println("Programa terminado.");
                } else if (opcion > 0 && opcion <= accionesCargadas.size()) {
                    Accion accionSeleccionada = accionesCargadas.get(opcion - 1);
                    try {
                        accionSeleccionada.ejecutar();
                        System.out.println("Ejecución finalizada correctamente.");
                    } catch (Exception e) {
                        System.out.println("Hubo un error al ejecutar la acción.");
                    }
                } else {
                    System.out.println("Opción inválida. Intente de nuevo.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor, ingrese un número válido.");
            }
        }
    }
}

package gambaro.main;

import gambaro.framework.Framework;

public class Main {
    static void main(String[] args) {
        // El TP pide que el path del archivo de configuración se indique vía parámetro.
        // Podemos pasarlo por los argumentos del Main (args), o definirlo en una variable para probar.

        String pathConfig = "acciones"; // Si lo ponés en la raíz del proyecto

        // Si el usuario pasa el path por argumento al ejecutar, usamos ese:
        if (args.length > 0) {
            pathConfig = args[0];
        }

        System.out.println("Iniciando el Framework desde: " + pathConfig);

        // Instanciamos el framework y lo arrancamos
        Framework framework = new Framework();
        framework.iniciar(pathConfig);
    }
}

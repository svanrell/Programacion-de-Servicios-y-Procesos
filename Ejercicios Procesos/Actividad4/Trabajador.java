package Actividad4;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Trabajador {

    public static void main(String[] args) {
        ProcessHandle actual = ProcessHandle.current();
        long pid = actual.pid();
        String usuario = actual.info().user().orElse("desconocido");

        System.out.println("PID: " + pid + " | Usuario: " + usuario);

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String linea = scanner.nextLine();
                if (linea.trim().equals("FIN")) {
                    break;
                }
                System.out.println("PROCESADO: " + linea.toUpperCase());
            }
        }
        System.out.println("FIN: " + pid);
    }
}

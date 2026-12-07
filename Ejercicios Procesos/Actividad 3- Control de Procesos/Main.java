package Actividad3;

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);

        int totalTareas = 0;
        int terminadasATiempo = 0;
        int forzadasACerrar = 0;

        System.out.println("Monitor de procesos (escribe SALIR para terminar)\n");

        while (true) {
            System.out.print("Comando a ejecutar (ej. ping -c 3 127.0.0.1): ");
            if (!teclado.hasNextLine()) {
                break;
            }
            String comando = teclado.nextLine().trim();

            if (comando.isEmpty()) {
                System.out.println("No has introducido ningún comando.\n");
                continue;
            }

            if (comando.equalsIgnoreCase("SALIR")) {
                break;
            }

            int timeout = 5;
            System.out.print("Tiempo límite en segundos (pulsa Enter para 5s): ");
            String textoTimeout = teclado.nextLine().trim();
            if (!textoTimeout.isEmpty()) {
                try {
                    timeout = Integer.parseInt(textoTimeout);
                    if (timeout <= 0) {
                        System.out.println("Tiempo no válido, se usan 5 segundos.");
                        timeout = 5;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Número no válido, se usan 5 segundos.");
                    timeout = 5;
                }
            }

            try {
                ProcessBuilder pb = new ProcessBuilder(comando.split("\\s+"));
                pb.redirectErrorStream(true);
                Process proceso = pb.start();
                long pid = proceso.pid();

                System.out.println("Proceso iniciado con PID: " + pid);
                System.out.println("Esperando un máximo de " + timeout + " segundos...");

                boolean terminado = proceso.waitFor(timeout, TimeUnit.SECONDS);
                totalTareas++;
                String resultado;

                if (terminado) {
                    int codigoSalida = proceso.exitValue();
                    terminadasATiempo++;
                    resultado = "COMPLETADO (Exit: " + codigoSalida + ")";
                    System.out.println("El proceso terminó a tiempo. Código de salida: " + codigoSalida);
                } else {
                    System.out.println("Tiempo excedido (" + timeout + "s). El proceso sigue activo.");
                    if (proceso.isAlive()) {
                        System.out.println("Forzando el cierre...");
                        proceso.destroyForcibly();
                        proceso.waitFor(1, TimeUnit.SECONDS);

                        if (!proceso.isAlive()) {
                            System.out.println("El proceso con PID " + pid + " se ha cerrado correctamente.");
                        } else {
                            System.out.println("No se ha podido cerrar el proceso.");
                        }
                    }
                    forzadasACerrar++;
                    resultado = "ABORTADO POR TIMEOUT";
                }

                // Leer las primeras líneas de la salida del proceso
                List<String> primerasLineas = new ArrayList<>();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(proceso.getInputStream()))) {
                    String linea;
                    while ((linea = br.readLine()) != null && primerasLineas.size() < 5) {
                        primerasLineas.add(linea);
                    }
                } catch (IOException e) {
                    // Si se forzó el cierre puede que el stream ya esté cerrado
                }

                System.out.println("Salida del proceso:");
                if (primerasLineas.isEmpty()) {
                    System.out.println("  (Sin salida)");
                } else {
                    for (String linea : primerasLineas) {
                        System.out.println("  " + linea);
                    }
                }

                LocalDateTime ahora = LocalDateTime.now();
                String fecha = ahora.getDayOfMonth() + "/" + ahora.getMonthValue() + "/" + ahora.getYear()
                        + " " + ahora.getHour() + ":" + ahora.getMinute() + ":" + ahora.getSecond();

                guardarEnLog(fecha, comando, pid, resultado, primerasLineas);
                System.out.println("Registro guardado en auditoria_procesos.log\n");

            } catch (IOException e) {
                System.out.println("Error al ejecutar el comando: " + e.getMessage() + "\n");
            } catch (InterruptedException e) {
                System.out.println("Ejecución interrumpida.");
                Thread.currentThread().interrupt();
                break;
            }
        }

        System.out.println("\nEstadísticas finales:");
        System.out.println("Total de tareas ejecutadas: " + totalTareas);
        System.out.println("Terminadas a tiempo: " + terminadasATiempo);
        System.out.println("Forzadas a cerrar: " + forzadasACerrar);

        teclado.close();
    }

    private static void guardarEnLog(String fecha, String comando, long pid, String resultado, List<String> lineas) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("auditoria_procesos.log", true))) {
            pw.println("Fecha: " + fecha);
            pw.println("Comando: " + comando + " | PID: " + pid);
            pw.println("Resultado: " + resultado);
            pw.println("Salida:");
            if (lineas.isEmpty()) {
                pw.println("  (Sin salida)");
            } else {
                for (String linea : lineas) {
                    pw.println("  " + linea);
                }
            }
            pw.println();
        } catch (IOException e) {
            System.out.println("Error al guardar el log: " + e.getMessage());
        }
    }
}

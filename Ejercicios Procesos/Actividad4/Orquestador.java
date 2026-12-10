package Actividad4;

import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class Orquestador {

    public static void main(String[] args) {
        String classpath = System.getProperty("java.class.path");

        ProcessBuilder pb = new ProcessBuilder("java", "-cp", classpath, "Actividad4.Trabajador");
        pb.directory(new File(System.getProperty("user.dir")));

        File archivoLog = new File("resultado_trabajador.log");
        pb.redirectOutput(archivoLog);
        pb.redirectError(ProcessBuilder.Redirect.INHERIT);

        try {
            Process proceso = pb.start();
            ProcessHandle handle = proceso.toHandle();

            System.out.println("Proceso hijo iniciado.");
            System.out.println("PID del hijo: " + handle.pid());
            System.out.println("Instante de inicio (startInstant): "
                    + handle.info().startInstant().map(Object::toString).orElse("no disponible"));

            try (PrintWriter pw = new PrintWriter(
                    new OutputStreamWriter(proceso.getOutputStream(), StandardCharsets.UTF_8), true)) {
                pw.println("programación");
                pw.println("procesos");
                pw.println("java");
                pw.println("FIN");
            }

            int codigoSalida = proceso.waitFor();
            System.out.println("Proceso hijo finalizado con código de salida: " + codigoSalida);
            if (codigoSalida == 0) {
                System.out.println("El proceso Trabajador terminó correctamente. Salida registrada en "
                        + archivoLog.getPath());
            } else {
                System.out.println("El proceso Trabajador terminó con errores. Código: " + codigoSalida);
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Fallo al ejecutar o comunicarse con el proceso hijo: " + e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("[ERROR] Ejecución interrumpida.");
            Thread.currentThread().interrupt();
        }
    }
}

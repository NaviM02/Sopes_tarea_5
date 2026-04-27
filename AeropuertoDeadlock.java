import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class AeropuertoDeadlock {

    // Entrada de datos por teclado
    static Scanner sc = new Scanner(System.in);

    // Generador de valores aleatorios
    static Random random = new Random();

    // Recursos compartidos del sistema
    static Object pista1 = new Object();
    static Object pista2 = new Object();

    // Lista de estados de cada avión
    static List<String> estados = new ArrayList<>();

    // true = escenario con deadlock
    // false = escenario solucionado
    static boolean modoDeadlock = true;

    public static void main(String[] args) {

        int total = 0;
        int tierra = 0;
        int aire = 0;

        try {

            // Solicita cantidad total
            System.out.print("Ingrese numero total de aviones: ");
            total = Integer.parseInt(sc.nextLine());

            // Solicita aviones en tierra
            System.out.print("Ingrese aviones en tierra: ");
            tierra = Integer.parseInt(sc.nextLine());

            // Solicita aviones en aire
            System.out.print("Ingrese aviones en aire: ");
            aire = Integer.parseInt(sc.nextLine());

            // Valida negativos
            if (total <= 0 || tierra < 0 || aire < 0) {
                System.out.println("Error: valores invalidos.");
                return;
            }

            // Valida suma correcta
            if ((tierra + aire) != total) {
                System.out.println("Error: tierra + aire debe ser igual al total.");
                return;
            }

        } catch (Exception e) {

            // Entrada no numérica
            System.out.println("Entrada invalida: " + e);
            return;
        }

        // Menú principal
        System.out.println("\n1. Escenario con Deadlock");
        System.out.println("2. Escenario Solucionado");
        System.out.print("Seleccione opcion: ");

        int op = 0;

        try {

            op = Integer.parseInt(sc.nextLine());

            // Solo permite 1 o 2
            if (op != 1 && op != 2) {
                System.out.println("Opcion invalida.");
                return;
            }

        } catch (Exception e) {
            System.out.println("Entrada invalida: " + e);
            return;
        }

        // Define modo de ejecución
        modoDeadlock = (op == 1);

        List<Thread> hilos = new ArrayList<>();

        // Crea aviones en tierra
        for (int i = 1; i <= tierra; i++) {
            hilos.add(new Avion(i, "TIERRA"));
        }

        // Crea aviones en aire
        for (int i = tierra + 1; i <= total; i++) {
            hilos.add(new Avion(i, "AIRE"));
        }

        // Inicia hilos
        for (Thread t : hilos) {
            t.start();
        }

        // Espera finalización
        for (Thread t : hilos) {
            try {
                t.join();
            } catch (Exception e) {
                // Informa error ocurrido
                System.out.println("Error en proceso de despegue: " + e);
            }
        }

        System.out.println("\nSimulacion finalizada.");
    }

    // Muestra estados actuales
    static synchronized void mostrarEstados(String mensaje) {

        System.out.println("\n" + mensaje);

        for (String e : estados) {
            System.out.println(e);
        }
    }

    static class Avion extends Thread {

        int id;
        String tipo;

        public Avion(int id, String tipo) {

            this.id = id;
            this.tipo = tipo;

            // Estado inicial
            estados.add("Avion " + id + " - Esperando");
        }

        public void run() {

            // Ejecuta acción según tipo
            if (tipo.equals("TIERRA")) {
                despegar();
            } else {
                aterrizar();
            }
        }

        // Actualiza estado del avión
        void actualizar(String texto) {

            estados.set(id - 1, "Avion " + id + " - " + texto);
            mostrarEstados("Movimiento detectado");
        }

        // Proceso de despegue
    void despegar() {
        try {
            // Escenario con interbloqueo
            if (modoDeadlock) {

                // Reserva la pista 1
                synchronized (pista1) {

                    actualizar("Reservo Pista 1");

                    Thread.sleep(1000);

                    // Informa que espera la pista 2
                    actualizar("Esperando Pista 2");

                    // Intenta reservar la pista 2
                    synchronized (pista2) {

                        actualizar("Reservo Pista 2");
                        actualizar("Despegando");

                        Thread.sleep(1000);
                    }
                }
            } else {
                // Informa espera de recursos
                actualizar("Esperando pistas");

                // Orden fijo para evitar deadlock
                synchronized (pista1) {
                    synchronized (pista2) {

                        actualizar("Reservo ambas pistas");
                        actualizar("Despegando");

                        Thread.sleep(1000);
                    }
                }
            }

            // Libera recursos al salir del bloque synchronized
            actualizar("Libero pistas");

            // Estado final del avión
            actualizar("En vuelo");

        } catch (Exception e) {
            // Informa error ocurrido
            System.out.println("Error en proceso de despegue: " + e);
        }
    }

        // Proceso de aterrizaje
        void aterrizar() {

            try {

                if (modoDeadlock) {

                    // Toma pista2 primero
                    synchronized (pista2) {

                        actualizar("Reservo Pista 2");

                        Thread.sleep(1000);

                        // Luego intenta pista1
                        synchronized (pista1) {

                            actualizar("Reservo Pista 1");
                            actualizar("Aterrizando");

                            Thread.sleep(1000);
                        }
                    }

                } else {

                    // Orden fijo evita deadlock
                    synchronized (pista1) {
                        synchronized (pista2) {

                            actualizar("Reservo ambas pistas");
                            actualizar("Aterrizando");

                            Thread.sleep(1000);
                        }
                    }
                }

                actualizar("En tierra");

            } catch (Exception e) {
                // Informa error ocurrido
                System.out.println("Error en proceso de despegue: " + e);
            }
        }
    }
}
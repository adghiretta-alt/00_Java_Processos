package com.project;

import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Clase principal que simula el procesamiento concurrente de una operación bancaria
 * utilizando un pool de hilos y una estructura de datos segura para la concurrencia.
 */
public class Main {

    public static void main(String[] args) {

        // Estructura de datos segura para entornos multihilo (Thread-Safe)
        // Permite que varias tareas lean y modifiquen datos sin corrupción de memoria
        ConcurrentHashMap<String, Double> datos = new ConcurrentHashMap<>();

        // Creamos un gestor de hilos con un pool fijo de 3 hilos para ejecutar las tareas
        ExecutorService executor = Executors.newFixedThreadPool(3);

        // TAREA 1 (Runnable): Introduce los datos iniciales de la operación en el mapa
        Runnable recibirOperacion = () -> {
            datos.put("saldo", 1000.0);
            datos.put("importe", 500.0);

            System.out.println("Operación bancaria recibida.");
            System.out.println("Saldo inicial: " + datos.get("saldo") + " €");
            System.out.println("Importe de la operación: " + datos.get("importe") + " €");
        };

        // TAREA 2 (Runnable): Lee los datos compartidos, calcula la comisión y actualiza el saldo
        Runnable calcularComision = () -> {
            double saldo = datos.get("saldo");
            double importe = datos.get("importe");

            // Aplicamos una comisión del 2% sobre el importe de la operación
            double comision = importe * 0.02;
            double saldoActualizado = saldo + importe - comision;

            // Guardamos los nuevos valores calculados en el mapa compartido
            datos.put("comision", comision);
            datos.put("saldo", saldoActualizado);

            System.out.println("Comisión calculada: " + comision + " €");
            System.out.println("Saldo actualizado: " + saldoActualizado + " €");
        };

        // TAREA 3 (Callable): Lee el saldo final procesado y devuelve el resultado como un Double
        Callable<Double> consultarSaldo = () -> {
            double saldoFinal = datos.get("saldo");

            System.out.println("Consultando saldo final...");

            return saldoFinal;
        };

        try {
            // Enviamos la primera tarea al pool de hilos y esperamos brevemente a que termine
            executor.submit(recibirOperacion);
            Thread.sleep(100);

            // Enviamos la segunda tarea para que procese los datos ya introducidos
            executor.submit(calcularComision);
            Thread.sleep(100);

            // Enviamos la tarea Callable y recogemos su referencia futura (Future)
            Future<Double> resultado = executor.submit(consultarSaldo);

            // .get() bloquea la ejecución hasta que la tarea Callable termine y devuelva el valor
            double saldoFinal = resultado.get();

            // Presentamos el resultado final por consola
            System.out.println();
            System.out.println("===== RESULTADO FINAL =====");
            System.out.println("Saldo final de la operación: " + saldoFinal + " €");
            System.out.println("===========================");

        } catch (Exception e) {
            // Capturamos posibles excepciones de interrupción o ejecución en los hilos
            e.printStackTrace();
        } finally {
            // Cerramos el ExecutorService para liberar los hilos y permitir que el programa finalice
            executor.shutdown();
        }
    }
}
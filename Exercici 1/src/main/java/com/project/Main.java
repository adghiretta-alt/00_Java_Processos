package com.project;

import java.util.concurrent.CompletableFuture;

/**
 * Clase principal que demuestra el encadenamiento de tareas asíncronas
 * utilizando CompletableFuture (programación reactiva/asíncrona en Java).
 */
public class Main {

    public static void main(String[] args) {

        // ETAPA 1 (supplyAsync): Ejecuta una tarea asíncrona en un hilo secundario (ForkJoinPool)
        // que genera y devuelve un valor inicial (Integer) tras validar los datos.
        CompletableFuture<Integer> solicitud = CompletableFuture.supplyAsync(() -> {
            System.out.println("Validando los datos de la solicitud...");

            int valorInicial = 100;

            System.out.println("Solicitud validada.");
            System.out.println("Valor inicial: " + valorInicial);

            return valorInicial;
        });

        // ETAPA 2 (thenApply): Se ejecuta automáticamente cuando 'solicitud' termina.
        // Recibe el valor devuelto en la etapa anterior, lo transforma (multiplica por 2)
        // y devuelve un nuevo CompletableFuture con el resultado procesado.
        CompletableFuture<Integer> resultado = solicitud.thenApply(valor -> {
            System.out.println("Procesando los datos...");

            // Simulamos un cálculo sobre el dato recibido
            int resultadoCalculado = valor * 2;

            System.out.println("Resultado calculado: " + resultadoCalculado);

            return resultadoCalculado;
        });

        // ETAPA 3 (thenAccept): Se ejecuta cuando 'resultado' finaliza.
        // Consume el valor final para mostrarlo al usuario sin devolver ningún dato nuevo (Void).
        CompletableFuture<Void> respuesta = resultado.thenAccept(valor -> {
            System.out.println("Enviando respuesta al usuario...");
            System.out.println("Resultado final: " + valor);
        });

        // Bloquea el hilo principal (main) hasta que toda la cadena de tareas asíncronas haya terminado.
        // Evita que el programa se cierre antes de que se completen los procesos en segundo plano.
        respuesta.join();

        System.out.println("Todas las operaciones han finalizado.");
    }
}
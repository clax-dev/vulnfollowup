package com.intermodular.vulnfollowup.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.intermodular.vulnfollowup.dto.vulnerability.VulnerabilityCreateRequest;
import com.intermodular.vulnfollowup.dto.vulnerability.VulnerabilityResponse;
import com.intermodular.vulnfollowup.dto.vulnerability.VulnerabilityUpdateRequest;
import com.intermodular.vulnfollowup.exception.ConflictException;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.JdbcTemplate;

// Problema de la "actualización perdida" (lost update) y cómo lo evita el bloqueo optimista (@Version).
//
// Dos usuarios abren la misma vulnerabilidad, cada uno la cambia y los dos guardan a la vez.
// - Sin protección: los dos guardados "funcionan", pero el segundo pisa al primero sin que nadie se entere.
// - Con @Version: el segundo guardado se rechaza (409 en la API) y su usuario sabe que tiene que recargar.
//
// Los dos "usuarios" son dos hilos de un ExecutorService. Una CyclicBarrier hace que esperen el uno al otro
// después de leer, para que los dos lean el mismo dato antes de que ninguno escriba: así el choque ocurre
// siempre, no solo cuando el planificador de hilos tiene "mala suerte".
@SpringBootTest
class LostUpdateTest {

    @Autowired
    private VulnerabilityService vulnerabilityService;

    @Autowired
    private JdbcTemplate jdbc;

    private Long id;

    @BeforeEach
    void createVulnerability() {
        VulnerabilityResponse created = vulnerabilityService.create(new VulnerabilityCreateRequest(
                "TEST-LU-" + System.nanoTime(), "Título original", "Descripción original",
                null, null, null, Set.of(), null));
        id = created.id();
    }

    @AfterEach
    void deleteVulnerability() {
        jdbc.update("DELETE FROM vulnerabilities WHERE id = ?", id);
    }

    @Test
    void sinProteccionElSegundoGuardadoPisaAlPrimero() throws Exception {
        CyclicBarrier bothHaveRead = new CyclicBarrier(2);

        // Cada usuario lee la descripción, espera a que el otro también la haya leído
        // y guarda la descripción leída + su cambio, con un UPDATE que no comprueba nada.
        Callable<Integer> user = () -> {
            String name = Thread.currentThread().getName();
            String read = jdbc.queryForObject("SELECT descripcion FROM vulnerabilities WHERE id = ?", String.class, id);
            bothHaveRead.await(5, TimeUnit.SECONDS);
            return jdbc.update("UPDATE vulnerabilities SET descripcion = ? WHERE id = ?",
                    read + " [cambio de " + name + "]", id);
        };

        List<Integer> updatedRows = runTwoUsersAtOnce(user);

        // Los dos UPDATE dicen haber modificado 1 fila: ninguno da error...
        assertThat(updatedRows).containsExactly(1, 1);

        // ...pero en la BD solo queda uno de los dos cambios: el otro se ha perdido en silencio.
        String finalDescription = jdbc.queryForObject("SELECT descripcion FROM vulnerabilities WHERE id = ?", String.class, id);
        assertThat(countOccurrences(finalDescription, "[cambio de")).isEqualTo(1);
    }

    @Test
    void conVersionElSegundoGuardadoSeRechaza() throws Exception {
        CyclicBarrier bothHaveRead = new CyclicBarrier(2);

        // Cada usuario lee la vulnerabilidad (y con ella su version), espera al otro y guarda su cambio
        // mandando la version que leyó, igual que hace el cliente web al editar.
        Callable<String> user = () -> {
            String name = Thread.currentThread().getName();
            VulnerabilityResponse read = vulnerabilityService.findById(id);
            bothHaveRead.await(5, TimeUnit.SECONDS);
            try {
                vulnerabilityService.update(id, new VulnerabilityUpdateRequest(
                        "Título de " + name, read.description(), null, null, null, null, null, read.version()));
                return "GUARDADO";
            } catch (ConflictException | OptimisticLockingFailureException e) {
                // ConflictException: el otro ya había guardado cuando este comprobó la version.
                // OptimisticLockingFailureException: los dos pasaron la comprobación a la vez y la BD
                // (UPDATE ... WHERE version = ?) solo dejó guardar a uno.
                return "RECHAZADO";
            }
        };

        List<String> results = runTwoUsersAtOnce(user);

        // Uno guarda y el otro recibe el conflicto (en la API, un 409): nadie pierde un cambio sin saberlo.
        assertThat(results).containsExactlyInAnyOrder("GUARDADO", "RECHAZADO");

        // La version ha subido una sola vez: solo hay un guardado.
        VulnerabilityResponse after = vulnerabilityService.findById(id);
        assertThat(after.version()).isEqualTo(1L);
        assertThat(after.title()).startsWith("Título de ");
    }

    // Lanza la misma tarea en dos hilos a la vez y devuelve sus dos resultados.
    private <T> List<T> runTwoUsersAtOnce(Callable<T> task) throws InterruptedException, ExecutionException {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<T> first = pool.submit(task);
            Future<T> second = pool.submit(task);
            return List.of(first.get(), second.get()); // get() espera a que cada hilo termine
        } finally {
            pool.shutdown();
        }
    }

    private static int countOccurrences(String text, String fragment) {
        int count = 0;
        for (int i = text.indexOf(fragment); i >= 0; i = text.indexOf(fragment, i + 1)) {
            count++;
        }
        return count;
    }
}

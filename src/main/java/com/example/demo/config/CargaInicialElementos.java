package com.example.demo.config;

import com.example.demo.model.Elemento;
import com.example.demo.repository.ElementoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CargaInicialElementos {

    // Carga el inventario inicial solo si la tabla está vacía
    @Bean
    CommandLineRunner cargarElementos(ElementoRepository repo) {
        return args -> {
            if (repo.count() > 0) return;

            repo.saveAll(List.of(
                new Elemento("Notebook", 20),
                new Elemento("Netbook", 15),
                new Elemento("Tablet", 10),
                new Elemento("Proyector", 4),
                new Elemento("Parlante", 5),
                new Elemento("Micrófono", 4),
                new Elemento("Cable HDMI", 8),
                new Elemento("Cable VGA", 6),
                new Elemento("Alargue", 10),
                new Elemento("Zapatilla eléctrica", 8),
                new Elemento("Mouse", 12),
                new Elemento("Teclado", 8),
                new Elemento("Auriculares", 10),
                new Elemento("Pendrive", 10),
                new Elemento("Control remoto de proyector", 4),
                new Elemento("Puntero láser", 3),
                new Elemento("Adaptador HDMI", 5),
                new Elemento("Cámara web", 3),
                new Elemento("Placa Arduino", 10),
                new Elemento("Kit de herramientas", 3)
            ));
        };
    }
}
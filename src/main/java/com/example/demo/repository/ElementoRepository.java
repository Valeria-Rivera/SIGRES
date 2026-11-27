package com.example.demo.repository;

import com.example.demo.model.Elemento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ElementoRepository extends JpaRepository<Elemento, Long> {

    List<Elemento> findAllByOrderByNombreAsc();
}
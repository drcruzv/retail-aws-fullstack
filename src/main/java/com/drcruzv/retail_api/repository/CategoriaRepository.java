package com.drcruzv.retail_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.drcruzv.retail_api.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}

package com.drcruzv.retail_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.drcruzv.retail_api.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}

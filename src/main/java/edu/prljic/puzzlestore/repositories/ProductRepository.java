package edu.prljic.puzzlestore.repositories;

import edu.prljic.puzzlestore.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    @Query("SELECT p FROM Product p JOIN FETCH p.manufacturer WHERE p.id = :id")
    Optional<Product> findByIdWithManufacturer(@Param("id") Long id);
    Optional<Product> findByProductCode(String productCode);
    List<Product> findByActiveTrue();

}

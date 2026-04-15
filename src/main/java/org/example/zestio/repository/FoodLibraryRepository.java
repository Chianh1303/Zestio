package org.example.zestio.repository;
import org.example.zestio.model.FoodLibrary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FoodLibraryRepository extends JpaRepository<FoodLibrary, Long> {

    List<FoodLibrary> findByNameContainingIgnoreCase(String name);
    List<FoodLibrary> findTop4ByCaloriesLessThanOrderByCaloriesDesc(Double calories);
}

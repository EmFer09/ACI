package com.aci.aci.repository;
import com.aci.aci.model.SalasFavoritas;
import com.aci.aci.model.SalasFavoritasId;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository 
public interface SalasFavoritasRepository extends JpaRepository<SalasFavoritas, SalasFavoritasId> {
    List<SalasFavoritas> findByUsuario_UserId(Integer usuarioId);
    List<SalasFavoritas> findBySala_SalaId(Integer salaId);
    
}

package com.aci.aci.repository;

import com.aci.aci.model.Favoritos;
import com.aci.aci.model.FavoritosId;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface FavoritosRepository extends JpaRepository<Favoritos, FavoritosId> {
    List<Favoritos> findByUsuario_UserId(Integer usuarioId);
    List<Favoritos> findByEvento_EventoId(Integer eventoId);


}
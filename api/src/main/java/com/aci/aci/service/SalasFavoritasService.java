package com.aci.aci.service;

import com.aci.aci.model.Salas;
import com.aci.aci.model.SalasFavoritas;
import com.aci.aci.model.SalasFavoritasId;
import com.aci.aci.model.Usuario;
import com.aci.aci.repository.SalasFavoritasRepository;
import com.aci.aci.repository.SalasRepository;
import com.aci.aci.repository.UsuarioRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service 
public class SalasFavoritasService {

    private final SalasFavoritasRepository salasFavoritasRepository;
    private final UsuarioRepository usuarioRepository;
    private final SalasRepository salasRepository;

    public SalasFavoritasService(SalasFavoritasRepository salasFavoritasRepository, UsuarioRepository usuarioRepository, SalasRepository salasRepository) {
        this.salasFavoritasRepository = salasFavoritasRepository;
        this.usuarioRepository = usuarioRepository;
        this.salasRepository = salasRepository;
    }

    public SalasFavoritas saveSalaFavorita(Integer usuarioId, Integer salaId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Salas sala = salasRepository.findById(salaId)
                .orElseThrow(() -> new RuntimeException("Sala no encontrada"));

        SalasFavoritasId salasFavoritasId = new SalasFavoritasId(usuario.getUserId(), sala.getSalaId());

        // para que no deje agregar una sala a favoritos si ya está agregada (si ya se ha guardado en salasFavoritasID)
        if (salasFavoritasRepository.existsById(salasFavoritasId)) {
            throw new RuntimeException("La sala ya está en favoritos");
        }

        return salasFavoritasRepository.save(new SalasFavoritas(usuario, sala));
    }

    // ahora para consultar las salas favoritas de un usuario concreto (el que ha iniciado sesión)
    public List<SalasFavoritas> getSalasFavoritasByUsuarioId(Integer usuarioId) {
        return salasFavoritasRepository.findByUsuario_UserId(usuarioId);
    }

    // eliminar una sala de favoritos
    public void deleteSalaFavorita(Integer usuarioId, Integer salaId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Salas sala = salasRepository.findById(salaId)
            .orElseThrow(() -> new RuntimeException("Sala no encontrada"));

        SalasFavoritasId salasFavoritasId = new SalasFavoritasId(usuario.getUserId(), sala.getSalaId());

        if (!salasFavoritasRepository.existsById(salasFavoritasId)) {
            throw new RuntimeException("La sala no está en favoritos");
        }

        salasFavoritasRepository.deleteById(salasFavoritasId);
    }
    
}

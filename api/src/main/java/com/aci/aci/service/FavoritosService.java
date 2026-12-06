package com.aci.aci.service;

import com.aci.aci.model.Eventos;
import com.aci.aci.model.Favoritos;
import com.aci.aci.model.FavoritosId;
import com.aci.aci.model.Usuario;
import com.aci.aci.repository.FavoritosRepository;
import com.aci.aci.repository.EventosRepository;
import com.aci.aci.repository.UsuarioRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service 
public class FavoritosService {

    private final FavoritosRepository favoritosRepository;
    private final UsuarioRepository usuarioRepository;
    private final EventosRepository eventosRepository;

    public FavoritosService(FavoritosRepository favoritosRepository, UsuarioRepository usuarioRepository, EventosRepository eventosRepository) {
        this.favoritosRepository = favoritosRepository;
        this.usuarioRepository = usuarioRepository;
        this.eventosRepository = eventosRepository;
    }

    public Favoritos saveFavorito(Integer usuarioId, String nombre) {

        /* para añadir un envento a favoritos tenemos que recuperar el userId del usuario que ha iniciado sesión guardado en android en shared preferences 
        y el eventoId como las películas tienen muchas sesiones y el dialog evento de estas solo agrupa por nombre no por sesión (es decir, no por id) 
        seleccionaré el eventoId con la fecha más lejana para que no desaparezca de la lista de favoritos cuando pase la fecha de la primera sesión */
        
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Eventos evento = eventosRepository.findTopByNombreOrderByFechaInicioDesc(nombre)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));
                

        FavoritosId favoritosId = new FavoritosId(usuario.getUserId(), evento.getEventoId());
        
        // para que no deje agregar un evento a favoritos si ya está agregado (si ya se ha guardado en favoritosID)
        if (favoritosRepository.existsById(favoritosId)) {
            throw new RuntimeException("El evento ya está en favoritos");
        }

        return favoritosRepository.save(new Favoritos(usuario, evento));
 
    }

    // ahora para consultar los favoritos de un usuario concreto (el que ha iniciado sesión)
    public List<Favoritos> getFavoritosByUsuarioId(Integer usuarioId) {
        return favoritosRepository.findByUsuario_UserId(usuarioId);
    }

    // eliminar un evento de favoritos
    public void deleteFavorito(Integer usuarioId, String nombre) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    
        Eventos evento = eventosRepository.findTopByNombreOrderByFechaInicioDesc(nombre)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));

        FavoritosId favoritosId = new FavoritosId(usuario.getUserId(), evento.getEventoId());

        if (!favoritosRepository.existsById(favoritosId)) {
            throw new RuntimeException("El evento no está en favoritos");
        }
        favoritosRepository.deleteById(favoritosId);
    }
    
}

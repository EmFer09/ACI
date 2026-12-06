package com.aci.aci.controller;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aci.aci.model.Favoritos;
import com.aci.aci.service.FavoritosService;


@RestController 
@RequestMapping ("/api/favoritos")
public class FavoritosController {

    @Autowired 
    private FavoritosService favoritosService;

    @GetMapping("/usuario/{usuarioId}")
    public List<Favoritos> findByUsuario(@PathVariable Integer usuarioId) {
        return favoritosService.getFavoritosByUsuarioId(usuarioId);
    }

    @PostMapping ("/usuario/{usuarioId}/evento")
    public Favoritos addFavorito(@PathVariable Integer usuarioId, @RequestParam String nombre) { // RequstParam para que el nombre del evento se pase como parámetro en la URL por si tiene caracteres especiales y no se pueda pasar como PathVariable
        return favoritosService.saveFavorito(usuarioId, nombre);
    }

    @DeleteMapping ("/usuario/{usuarioId}/evento")
    public void deleteFavorito(@PathVariable Integer usuarioId, @RequestParam String nombre) {
        favoritosService.deleteFavorito(usuarioId, nombre);
    }
}

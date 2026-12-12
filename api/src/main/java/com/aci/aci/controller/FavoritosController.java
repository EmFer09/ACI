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

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController 
@RequestMapping ("/api/favoritos")
public class FavoritosController {

    private boolean esPropietario(Integer usuarioId) {
    Object usuarioAutenticado = SecurityContextHolder
            .getContext()
            .getAuthentication()
            .getPrincipal();

    return usuarioAutenticado instanceof Integer && usuarioAutenticado.equals(usuarioId);
    }

    @Autowired 
    private FavoritosService favoritosService;

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> findByUsuario(@PathVariable Integer usuarioId) {

        if (!esPropietario(usuarioId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok (favoritosService.getFavoritosByUsuarioId(usuarioId));
    }

    @PostMapping ("/usuario/{usuarioId}/evento")
    public ResponseEntity<?>  addFavorito(@PathVariable Integer usuarioId, @RequestParam String nombre) { // RequstParam para que el nombre del evento se pase como parámetro en la URL por si tiene caracteres especiales y no se pueda pasar como PathVariable
        if (!esPropietario(usuarioId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(favoritosService.saveFavorito(usuarioId, nombre));
    }

    @DeleteMapping ("/usuario/{usuarioId}/evento")
    public ResponseEntity<?> deleteFavorito(@PathVariable Integer usuarioId, @RequestParam String nombre) {
        if (!esPropietario(usuarioId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        favoritosService.deleteFavorito(usuarioId, nombre);
        return ResponseEntity.noContent().build();
    }
}

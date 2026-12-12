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

import com.aci.aci.model.SalasFavoritas;
import com.aci.aci.service.SalasFavoritasService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController 
@RequestMapping ("/api/salas-favoritas")
public class SalasFavoritasController {

    private boolean esPropietario(Integer usuarioId) {
        Object usuarioAutenticado = SecurityContextHolder
            .getContext()
            .getAuthentication()
            .getPrincipal();

    return usuarioAutenticado instanceof Integer && usuarioAutenticado.equals(usuarioId);
    }

    @Autowired 
    private SalasFavoritasService salasFavoritasService;

    @GetMapping ("/usuario/{usuarioId}")
    public ResponseEntity<?> findByUsuario(@PathVariable Integer usuarioId) {
        if (!esPropietario(usuarioId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

         return ResponseEntity.ok(
            salasFavoritasService.getSalasFavoritasByUsuarioId(usuarioId)
         );
    }

    @PostMapping ("/usuario/{usuarioId}/sala")
    public ResponseEntity<?> addSalaFavorita(@PathVariable Integer usuarioId, @RequestParam Integer salaId) {
        if (!esPropietario(usuarioId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
            salasFavoritasService.saveSalaFavorita(usuarioId, salaId)
        );
    }

    @DeleteMapping ("/usuario/{usuarioId}/sala")
    public ResponseEntity<?> deleteSalaFavorita(@PathVariable Integer usuarioId, @RequestParam Integer salaId) {
        if (!esPropietario(usuarioId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        salasFavoritasService.deleteSalaFavorita(usuarioId, salaId);
        return ResponseEntity.noContent().build();
    }
    
}

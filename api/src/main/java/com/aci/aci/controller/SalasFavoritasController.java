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

@RestController 
@RequestMapping ("/api/salas-favoritas")
public class SalasFavoritasController {

    @Autowired 
    private SalasFavoritasService salasFavoritasService;

    @GetMapping ("/usuario/{usuarioId}")
    public List<SalasFavoritas> findByUsuario(@PathVariable Integer usuarioId) {
        return salasFavoritasService.getSalasFavoritasByUsuarioId(usuarioId);
    }

    @PostMapping ("/usuario/{usuarioId}/sala")
    public SalasFavoritas addSalaFavorita(@PathVariable Integer usuarioId, @RequestParam Integer salaId) {
        return salasFavoritasService.saveSalaFavorita(usuarioId, salaId);
    }

    @DeleteMapping ("/usuario/{usuarioId}/sala")
    public void deleteSalaFavorita(@PathVariable Integer usuarioId, @RequestParam Integer salaId) {
        salasFavoritasService.deleteSalaFavorita(usuarioId, salaId);
    }
    
}

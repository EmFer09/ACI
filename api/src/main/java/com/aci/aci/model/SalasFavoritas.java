package com.aci.aci.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;


@Entity 
@Table (name = "salas_favoritas")
public class SalasFavoritas {

    @EmbeddedId 
    private SalasFavoritasId id;

    @ManyToOne 
    @MapsId ("usuarioId")
    @JoinColumn (name = "user_Id")
    private Usuario usuario;

    @ManyToOne 
    @MapsId ("salaId")
    @JoinColumn (name = "sala_Id")
    private Salas sala;

    public SalasFavoritas() {
    }

    public SalasFavoritas(Usuario usuario, Salas sala) {
        this.usuario = usuario;
        this.sala = sala;
        this.id = new SalasFavoritasId(usuario.getUserId(), sala.getSalaId());
    }

    public SalasFavoritasId getId() {
        return id;
    }

    public void setId(SalasFavoritasId id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Salas getSala() {
        return sala;
    }

    public void setSala(Salas sala) {
        this.sala = sala;
    }
}

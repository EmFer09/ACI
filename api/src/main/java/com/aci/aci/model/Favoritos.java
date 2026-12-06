package com.aci.aci.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity 
@Table (name = "favoritos")
public class Favoritos {

    @EmbeddedId 
    private FavoritosId id;

    @ManyToOne 
    @MapsId ("usuarioId")
    @JoinColumn (name = "user_Id")
    private Usuario usuario;

    @ManyToOne 
    @MapsId ("eventoId")
    @JoinColumn (name = "evento_Id")
    private Eventos evento;

    public Favoritos() {
    }

    public Favoritos(Usuario usuario, Eventos evento) {
        this.usuario = usuario;
        this.evento = evento;
        this.id = new FavoritosId(usuario.getUserId(), evento.getEventoId());
    }

    public FavoritosId getId() {
        return id;
    }

    public void setId(FavoritosId id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Eventos getEvento() {
        return evento;
    }

    public void setEvento(Eventos evento) {
        this.evento = evento;
    }
    
}

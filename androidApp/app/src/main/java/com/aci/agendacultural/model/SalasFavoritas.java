package com.aci.agendacultural.model;

public class SalasFavoritas {

    private SalasFavoritasId id;
    private Usuario usuario;
    private Salas sala;

    public SalasFavoritasId getId() {
        return id;
    }

    public void setId(SalasFavoritasId id) {
        this.id = id;
    }

    public Integer getUsuarioId() {

        return usuario.getUserId();
    }
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Integer getSalaId() {
        return sala.getSalaId();
    }

    public void setSala(Salas sala) {
        this.sala = sala;
    }

    public Salas getSala() {
        return sala;
    }


}

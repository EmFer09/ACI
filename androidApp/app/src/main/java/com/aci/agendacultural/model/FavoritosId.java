package com.aci.agendacultural.model;

public class FavoritosId {
    private Integer usuarioId;
    private Integer eventoId;

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public Integer getEventoId() {
        return eventoId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public void setEventoId(Integer eventoId) {
        this.eventoId = eventoId;
    }
}

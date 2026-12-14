package com.aci.aci.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable 
public class FavoritosId implements java.io.Serializable {

    @Column(name = "user_Id")
    private Integer usuarioId;

    @Column(name = "evento_Id")
    private Integer eventoId;

    public FavoritosId() {
    }

    public FavoritosId(Integer usuarioId, Integer eventoId) {
        this.usuarioId = usuarioId;
        this.eventoId = eventoId;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Integer getEventoId() {
        return eventoId;
    }

    public void setEventoId(Integer eventoId) {
        this.eventoId = eventoId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        FavoritosId that = (FavoritosId) o;

        if (!usuarioId.equals(that.usuarioId)) return false;
        return eventoId.equals(that.eventoId);
    }

    @Override
    public int hashCode() {
        int result = usuarioId.hashCode();
        result = 31 * result + eventoId.hashCode();
        return result;
    }
    
}

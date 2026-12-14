package com.aci.aci.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable 
public class SalasFavoritasId implements java.io.Serializable {

    @Column (name = "user_Id")
    private Integer usuarioId;

    @Column (name = "sala_Id")
    private Integer salaId;

    public SalasFavoritasId() {
    }

    public SalasFavoritasId(Integer usuarioId, Integer salaId) {
        this.usuarioId = usuarioId;
        this.salaId = salaId;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Integer getSalaId() {
        return salaId;
    }

    public void setSalaId(Integer salaId) {
        this.salaId = salaId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        SalasFavoritasId that = (SalasFavoritasId) o;

        if (!usuarioId.equals(that.usuarioId)) return false;
        return salaId.equals(that.salaId);
    }

    @Override
    public int hashCode() {
        int result = usuarioId.hashCode();
        result = 31 * result + salaId.hashCode();
        return result;
    }

}

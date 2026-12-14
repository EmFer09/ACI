package com.aci.aci.repository;
import com.aci.aci.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    
    Optional<Usuario> findByEmail(String email);

    //create y findById ya viene cargado por el JpaRepository no hace falta declararlo aquí tb y lo de las contraseñas lo lleva BCrypt

}
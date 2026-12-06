package com.aci.aci.controller;
import com.aci.aci.model.Usuario;
import com.aci.aci.service.UsuarioService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

@RestController 
@RequestMapping ("/api/usuario")
public class UsuarioController {

    @Autowired 
    private UsuarioService usuarioService;

    @GetMapping ("/{userId}") //encontrar usuarios por id para cargar su info en la pantalla perfil
    public ResponseEntity<Map<String, Object>> findByid(@PathVariable Integer userId) {
        Optional<Usuario> usuario = usuarioService.getById(userId);
        
        if (usuario.isPresent()) {
            Map<String, Object> datos = new HashMap<>();

            datos.put("userId", usuario.get().getUserId());
            datos.put("userName", usuario.get().getUserName());
            datos.put("email", usuario.get().getEmail());

            return ResponseEntity.ok(datos);
        }
        return ResponseEntity.notFound().build();
        } 

    //para el Login
    @PostMapping ("/login")
    public ResponseEntity<Map<String, Object>> checkUser(@RequestBody Map<String, String> datos) {
        String email = datos.get("email"); //obtenemos lo que ha introducido el usuario
        String contrasenyaEscrita = datos.get("contrasenyaEscrita");

        Optional<Usuario> usuario = usuarioService.checkUser(email, contrasenyaEscrita); //se comprueba si los datos introducidos son correctos

        if (usuario.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Inicio de sesión correcto.");
            response.put("userId", usuario.get().getUserId());
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(401).body(Map.of("message", "Datos incorrectos."));
    }

    //crear usuario
    @PostMapping 
    public ResponseEntity<?> createUsuario(@RequestBody Usuario usuario) {
        try {
            Usuario nuevoUsuario = usuarioService.createUsuario(usuario); // crea un nuevo usuario pero si el email ya está registrado lanza una excepción
            return ResponseEntity.ok(nuevoUsuario);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("El email ya está registrado.");
        }
    }

    //cambiar contraseña comprobando la actual 
    @PutMapping ("/{userId}/contrasena")
    public ResponseEntity<String> changePassword(@PathVariable Integer userId, @RequestBody Map<String, String> datos) {
        String contrasenyaActual = datos.get("contrasenyaActual");
        String nuevaContrasenya = datos.get("nuevaContrasenya");

        usuarioService.changePassword(userId, contrasenyaActual, nuevaContrasenya);
        return ResponseEntity.ok("Contraseña cambiada correctamente.");
    }
    
    //eliminar usuario
    @DeleteMapping ("/{userId}")
    public ResponseEntity<Void> deleteUsuario(@PathVariable  Integer userId) {
        usuarioService.deleteUsuario(userId);
        return ResponseEntity.noContent().build();
    }
    
}

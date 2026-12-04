package com.tecnm.fixitq.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import com.tecnm.fixitq.model.Usuario;

import java.util.HashMap;
import java.util.Map;

public class AuthRepository {

    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    public AuthRepository() {
        this.auth = FirebaseAuth.getInstance();
        this.db = FirebaseFirestore.getInstance();
    }

    public LiveData<AuthResultState> iniciarSesion(String correo, String password, String rolEsperado) {
        MutableLiveData<AuthResultState> resultado = new MutableLiveData<>();

        auth.signInWithEmailAndPassword(correo, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        resultado.setValue(AuthResultState.error("No se pudo obtener el usuario."));
                        return;
                    }
                    verificarRolYGuardarToken(user.getUid(), rolEsperado, resultado);
                })
                .addOnFailureListener(e ->
                        resultado.setValue(AuthResultState.error("Error al iniciar sesión: " + e.getMessage()))
                );

        return resultado;
    }

    public LiveData<AuthResultState> registrarUsuario(String nombre, String correo, String password, String rol) {
        MutableLiveData<AuthResultState> resultado = new MutableLiveData<>();

        auth.createUserWithEmailAndPassword(correo, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        resultado.setValue(AuthResultState.error("No se pudo crear el usuario."));
                        return;
                    }
                    String uid = user.getUid();
                    Usuario nuevoUsuario = new Usuario(uid, nombre, correo, rol, Timestamp.now());

                    db.collection("usuarios").document(uid)
                            .set(nuevoUsuario)
                            .addOnSuccessListener(unused -> {
                                actualizarTokenFcm(uid);
                                resultado.setValue(AuthResultState.exito(nuevoUsuario));
                            })
                            .addOnFailureListener(e ->
                                    resultado.setValue(AuthResultState.error("Error al guardar perfil: " + e.getMessage()))
                            );
                })
                .addOnFailureListener(e ->
                        resultado.setValue(AuthResultState.error("Error al registrar cuenta: " + e.getMessage()))
                );

        return resultado;
    }

    private void verificarRolYGuardarToken(String uid, String rolEsperado, MutableLiveData<AuthResultState> resultado) {
        db.collection("usuarios").document(uid).get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.exists()) {
                        auth.signOut();
                        resultado.setValue(AuthResultState.error("Perfil no encontrado en la base de datos."));
                        return;
                    }
                    Usuario usuario = snapshot.toObject(Usuario.class);
                    if (usuario == null || usuario.getRol() == null) {
                        auth.signOut();
                        resultado.setValue(AuthResultState.error("Rol de usuario inválido."));
                        return;
                    }
                    if (!usuario.getRol().equals(rolEsperado)) {
                        auth.signOut();
                        String textoRol = rolEsperado.equals(Usuario.ROL_ADMIN)
                                ? "Personal de Mantenimiento / Admin"
                                : "Estudiante / Docente";
                        resultado.setValue(AuthResultState.error("Esta cuenta no tiene acceso como " + textoRol + "."));
                        return;
                    }
                    actualizarTokenFcm(uid);
                    resultado.setValue(AuthResultState.exito(usuario));
                })
                .addOnFailureListener(e ->
                        resultado.setValue(AuthResultState.error("Error al verificar rol: " + e.getMessage()))
                );
    }

    private void actualizarTokenFcm(String uid) {
        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(token -> {
            Map<String, Object> data = new HashMap<>();
            data.put("fcm_token", token);
            db.collection("usuarios").document(uid).update(data);
        });
    }

    public static class AuthResultState {
        public final boolean exitoso;
        public final Usuario usuario;
        public final String mensajeError;

        private AuthResultState(boolean exitoso, Usuario usuario, String mensajeError) {
            this.exitoso = exitoso;
            this.usuario = usuario;
            this.mensajeError = mensajeError;
        }

        public static AuthResultState exito(Usuario usuario) {
            return new AuthResultState(true, usuario, null);
        }

        public static AuthResultState error(String mensaje) {
            return new AuthResultState(false, null, mensaje);
        }
    }
}
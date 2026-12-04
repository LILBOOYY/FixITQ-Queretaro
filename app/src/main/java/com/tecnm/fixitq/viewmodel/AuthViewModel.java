package com.tecnm.fixitq.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.tecnm.fixitq.repository.AuthRepository;
import com.tecnm.fixitq.util.ValidadorCampus;

public class AuthViewModel extends ViewModel {

    private final AuthRepository repository;
    private final MutableLiveData<String> errorValidacion = new MutableLiveData<>();

    public AuthViewModel() {
        this.repository = new AuthRepository();
    }

    public LiveData<String> getErrorValidacion() {
        return errorValidacion;
    }

    public LiveData<AuthRepository.AuthResultState> login(String correo, String password, String rolSeleccionado) {
        if (!ValidadorCampus.esCorreoInstitucionalValido(correo)) {
            errorValidacion.setValue("Usa tu correo institucional válido (@itq.edu.mx).");
            return null;
        }
        if (password == null || password.trim().length() < 6) {
            errorValidacion.setValue("La contraseña debe tener al menos 6 caracteres.");
            return null;
        }
        return repository.iniciarSesion(correo.trim(), password.trim(), rolSeleccionado);
    }

    public LiveData<AuthRepository.AuthResultState> registrar(String nombre, String correo, String password, String rolSeleccionado) {
        if (nombre == null || nombre.trim().length() < 3) {
            errorValidacion.setValue("Ingresa tu nombre completo.");
            return null;
        }
        if (!ValidadorCampus.esCorreoInstitucionalValido(correo)) {
            errorValidacion.setValue("Solo se permiten correos institucionales @itq.edu.mx.");
            return null;
        }
        if (password == null || password.trim().length() < 6) {
            errorValidacion.setValue("La contraseña debe tener al menos 6 caracteres.");
            return null;
        }
        return repository.registrarUsuario(nombre.trim(), correo.trim(), password.trim(), rolSeleccionado);
    }
}
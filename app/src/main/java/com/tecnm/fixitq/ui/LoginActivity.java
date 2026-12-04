package com.tecnm.fixitq.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.tecnm.fixitq.R;
import com.tecnm.fixitq.databinding.ActivityLoginBinding;
import com.tecnm.fixitq.model.Usuario;
import com.tecnm.fixitq.repository.AuthRepository;
import com.tecnm.fixitq.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;
    private String rolSeleccionado = Usuario.ROL_ALUMNO;
    private boolean modoRegistro = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        verificarSesionActiva();
        configurarEventos();
        observarErroresValidacion();
    }

    private void verificarSesionActiva() {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            binding.progressLogin.setVisibility(View.VISIBLE);
            FirebaseFirestore.getInstance().collection("usuarios").document(uid).get()
                    .addOnSuccessListener(doc -> {
                        binding.progressLogin.setVisibility(View.GONE);
                        Usuario u = doc.toObject(Usuario.class);
                        if (u != null && u.getRol() != null) {
                            irAPantallaPrincipal(u.getRol(), u.getNombre());
                        }
                    })
                    .addOnFailureListener(e -> binding.progressLogin.setVisibility(View.GONE));
        }
    }

    private void configurarEventos() {
        binding.toggleRol.setEnabled(true);
        binding.btnRolAlumno.setEnabled(true);
        binding.btnRolAdmin.setEnabled(true);
        binding.toggleRol.check(R.id.btnRolAlumno);
        actualizarTextoRol(Usuario.ROL_ALUMNO);

        binding.toggleRol.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnRolAdmin) {
                rolSeleccionado = Usuario.ROL_ADMIN;
                actualizarTextoRol(Usuario.ROL_ADMIN);
            } else if (checkedId == R.id.btnRolAlumno) {
                rolSeleccionado = Usuario.ROL_ALUMNO;
                actualizarTextoRol(Usuario.ROL_ALUMNO);
            }
        });

        binding.tvCambiarModo.setOnClickListener(v -> {
            modoRegistro = !modoRegistro;
            if (modoRegistro) {
                binding.tilNombre.setVisibility(View.VISIBLE);
                binding.btnAccionPrincipal.setText("Crear cuenta institucional");
                binding.tvCambiarModo.setText("¿Ya tienes cuenta? Inicia sesión");
            } else {
                binding.tilNombre.setVisibility(View.GONE);
                binding.btnAccionPrincipal.setText("Iniciar sesión");
                binding.tvCambiarModo.setText("¿No tienes cuenta? Regístrate aquí");
            }
        });

        binding.btnAccionPrincipal.setOnClickListener(v -> ejecutarAutenticacion());
    }

    private void actualizarTextoRol(String rol) {
        if (Usuario.ROL_ADMIN.equals(rol)) {
            binding.tvSubtituloAcceso.setText(
                    "Acceso para Mantenimiento / Admin (@itq.edu.mx / @queretaro.tecnm.mx)");
        } else {
            binding.tvSubtituloAcceso.setText(
                    "Acceso para Estudiantes y Docentes (@itq.edu.mx / @queretaro.tecnm.mx)");
        }
    }

    private void observarErroresValidacion() {
        viewModel.getErrorValidacion().observe(this, mensaje -> {
            if (mensaje != null) {
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void ejecutarAutenticacion() {
        String correo = binding.etCorreo.getText() != null ? binding.etCorreo.getText().toString() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";

        LiveData<AuthRepository.AuthResultState> liveData;

        if (modoRegistro) {
            String nombre = binding.etNombre.getText() != null ? binding.etNombre.getText().toString() : "";
            liveData = viewModel.registrar(nombre, correo, password, rolSeleccionado);
        } else {
            liveData = viewModel.login(correo, password, rolSeleccionado);
        }

        if (liveData == null) return;

        binding.progressLogin.setVisibility(View.VISIBLE);
        binding.btnAccionPrincipal.setEnabled(false);

        liveData.observe(this, state -> {
            binding.progressLogin.setVisibility(View.GONE);
            binding.btnAccionPrincipal.setEnabled(true);

            if (state.exitoso && state.usuario != null) {
                Toast.makeText(this, "Bienvenido, " + state.usuario.getNombre(), Toast.LENGTH_SHORT).show();
                irAPantallaPrincipal(state.usuario.getRol(), state.usuario.getNombre());
            } else {
                Toast.makeText(this, state.mensajeError, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void irAPantallaPrincipal(String rol, String nombre) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("EXTRA_ROL", rol);
        intent.putExtra("EXTRA_NOMBRE", nombre);
        startActivity(intent);
        finish();
    }
}
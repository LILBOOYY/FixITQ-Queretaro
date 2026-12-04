package com.tecnm.fixitq.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.auth.FirebaseAuth;
import com.tecnm.fixitq.R;
import com.tecnm.fixitq.adapter.IncidenciaAdapter;
import com.tecnm.fixitq.databinding.ActivityMainBinding;
import com.tecnm.fixitq.model.Incidencia;
import com.tecnm.fixitq.model.Usuario;
import com.tecnm.fixitq.viewmodel.IncidenciasViewModel;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private IncidenciasViewModel viewModel;
    private IncidenciaAdapter adapter;
    private String rolActual = Usuario.ROL_ALUMNO;
    private String nombreActual = "Usuario ITQ";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        rolActual = getIntent().getStringExtra("EXTRA_ROL") != null
                ? getIntent().getStringExtra("EXTRA_ROL") : Usuario.ROL_ALUMNO;
        nombreActual = getIntent().getStringExtra("EXTRA_NOMBRE") != null
                ? getIntent().getStringExtra("EXTRA_NOMBRE") : "Usuario ITQ";

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";

        binding.tvBienvenida.setText("Hola, " + nombreActual);
        binding.tvRolBadge.setText(Usuario.ROL_ADMIN.equals(rolActual)
                ? "Rol: Mantenimiento / Admin" : "Rol: Alumno / Docente");

        if (Usuario.ROL_ALUMNO.equals(rolActual)) {
            binding.cbSoloMios.setVisibility(View.VISIBLE);
        }

        viewModel = new ViewModelProvider(this).get(IncidenciasViewModel.class);
        viewModel.configurarUsuario(rolActual, uid);

        configurarRecycler();
        configurarControles();
        observarIncidencias();
    }

    private void configurarRecycler() {
        adapter = new IncidenciaAdapter(incidencia -> {
            Intent intent = new Intent(this, DetalleIncidenciaActivity.class);
            intent.putExtra("EXTRA_INCIDENCIA_ID", incidencia.getId());
            intent.putExtra("EXTRA_ROL", rolActual);
            intent.putExtra("EXTRA_NOMBRE", nombreActual);
            startActivity(intent);
        });
        binding.rvIncidencias.setLayoutManager(new LinearLayoutManager(this));
        binding.rvIncidencias.setAdapter(adapter);
    }

    private void configurarControles() {
        binding.fabNuevoReporte.setOnClickListener(v -> {
            Intent intent = new Intent(this, NuevaIncidenciaActivity.class);
            intent.putExtra("EXTRA_ROL", rolActual);
            intent.putExtra("EXTRA_NOMBRE", nombreActual);
            startActivity(intent);
        });

        binding.btnMapa.setOnClickListener(v -> {
            Intent intent = new Intent(this, MapaIncidenciasActivity.class);
            intent.putExtra("EXTRA_ROL", rolActual);
            startActivity(intent);
        });

        binding.btnCerrarSesion.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        binding.chipGroupEstatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipPendiente) {
                viewModel.setFiltroEstatus(Incidencia.ESTATUS_PENDIENTE);
            } else if (id == R.id.chipProceso) {
                viewModel.setFiltroEstatus(Incidencia.ESTATUS_EN_PROCESO);
            } else if (id == R.id.chipResuelto) {
                viewModel.setFiltroEstatus(Incidencia.ESTATUS_RESUELTO);
            } else {
                viewModel.setFiltroEstatus(IncidenciasViewModel.FILTRO_TODOS);
            }
        });

        binding.cbSoloMios.setOnCheckedChangeListener((buttonView, isChecked) ->
                viewModel.setSoloMisReportes(isChecked));
    }

    private void observarIncidencias() {
        viewModel.getIncidenciasFiltradas().observe(this, lista -> adapter.actualizarLista(lista));
    }
}
package com.tecnm.fixitq.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import com.tecnm.fixitq.databinding.ActivityDetalleIncidenciaBinding;
import com.tecnm.fixitq.model.Incidencia;
import com.tecnm.fixitq.model.Usuario;
import com.tecnm.fixitq.viewmodel.IncidenciasViewModel;
import java.util.List;

public class DetalleIncidenciaActivity extends AppCompatActivity {

    private ActivityDetalleIncidenciaBinding binding;
    private IncidenciasViewModel viewModel;
    private String incidenciaId;
    private String rolActual;
    private Incidencia incidenciaActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetalleIncidenciaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(IncidenciasViewModel.class);

        incidenciaId = getIntent().getStringExtra("EXTRA_INCIDENCIA_ID");
        rolActual = getIntent().getStringExtra("EXTRA_ROL") != null
                ? getIntent().getStringExtra("EXTRA_ROL") : Usuario.ROL_ALUMNO;

        if (Usuario.ROL_ADMIN.equals(rolActual)) {
            binding.layoutAdminControles.setVisibility(View.VISIBLE);
            String[] estatusOpciones = {
                    Incidencia.ESTATUS_PENDIENTE,
                    Incidencia.ESTATUS_EN_PROCESO,
                    Incidencia.ESTATUS_RESUELTO
            };
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_spinner_dropdown_item, estatusOpciones);
            binding.spEstatus.setAdapter(adapter);
        }

        cargarDetalle();

        binding.btnGuardarCambios.setOnClickListener(v -> guardarCambios());
    }

    private void cargarDetalle() {
        if (incidenciaId == null || incidenciaId.isEmpty()) return;

        FirebaseFirestore.getInstance().collection("incidencias").document(incidenciaId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;
                    incidenciaActual = doc.toObject(Incidencia.class);
                    if (incidenciaActual == null) return;

                    binding.tvDetalleTitulo.setText(incidenciaActual.getTitulo());
                    binding.tvDetalleMeta.setText(
                            "Edificio: " + incidenciaActual.getEdificio()
                                    + " • Prioridad: " + incidenciaActual.getPrioridad()
                                    + " • Estatus: " + incidenciaActual.getEstatus());
                    binding.tvDetalleDescripcion.setText(incidenciaActual.getDescripcion());

                    if (incidenciaActual.getUbicacion() != null) {
                        binding.tvDetalleCoords.setText(String.format(
                                "GPS: %.5f, %.5f",
                                incidenciaActual.getUbicacion().getLatitude(),
                                incidenciaActual.getUbicacion().getLongitude()));
                    }

                    List<String> comentarios = incidenciaActual.getComentarios();
                    if (comentarios != null && !comentarios.isEmpty()) {
                        StringBuilder sb = new StringBuilder();
                        for (String c : comentarios) {
                            sb.append("• ").append(c).append("\n");
                        }
                        binding.tvListaComentarios.setText(sb.toString().trim());
                    }

                    if (Usuario.ROL_ADMIN.equals(rolActual) && binding.spEstatus.getAdapter() != null) {
                        @SuppressWarnings("unchecked")
                        ArrayAdapter<String> adapter = (ArrayAdapter<String>) binding.spEstatus.getAdapter();
                        int pos = adapter.getPosition(incidenciaActual.getEstatus());
                        if (pos >= 0) binding.spEstatus.setSelection(pos);
                        if (incidenciaActual.getFotos() != null && !incidenciaActual.getFotos().isEmpty()) {
                            android.graphics.Bitmap bmp = com.tecnm.fixitq.util.ImagenBase64.base64ABitmap(
                                    incidenciaActual.getFotos().get(0));
                            if (bmp != null) {
                                binding.ivDetalleFoto.setVisibility(View.VISIBLE);
                                binding.ivDetalleFoto.setImageBitmap(bmp);
                            }
                        }
                    }
                });
    }

    private void guardarCambios() {
        if (incidenciaId == null || incidenciaActual == null) return;

        String nuevoEstatus = incidenciaActual.getEstatus() != null
                ? incidenciaActual.getEstatus() : Incidencia.ESTATUS_PENDIENTE;

        if (Usuario.ROL_ADMIN.equals(rolActual) && binding.spEstatus.getSelectedItem() != null) {
            nuevoEstatus = binding.spEstatus.getSelectedItem().toString();
        }

        String comentario = binding.etNuevoComentario.getText() != null
                ? binding.etNuevoComentario.getText().toString().trim() : "";

        viewModel.actualizarEstatusYComentario(incidenciaId, nuevoEstatus, comentario)
                .observe(this, exito -> {
                    if (Boolean.TRUE.equals(exito)) {
                        Toast.makeText(this, "Seguimiento actualizado.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "No se pudo actualizar el reporte.", Toast.LENGTH_LONG).show();
                    }
                });
    }
}
package com.tecnm.fixitq.ui;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.GeoPoint;
import com.tecnm.fixitq.databinding.ActivityNuevaIncidenciaBinding;
import com.tecnm.fixitq.model.Incidencia;
import com.tecnm.fixitq.repository.IncidenciaRepository;
import com.tecnm.fixitq.util.ImagenBase64;
import com.tecnm.fixitq.util.ValidadorCampus;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class NuevaIncidenciaActivity extends AppCompatActivity {

    private ActivityNuevaIncidenciaBinding binding;
    private FusedLocationProviderClient fusedLocationClient;
    private IncidenciaRepository incidenciaRepository;

    private final List<Uri> fotosSeleccionadas = new ArrayList<>();
    private Uri uriFotoCamara;
    private GeoPoint ubicacionValidada;

    private final ActivityResultLauncher<String[]> permisosLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                if (Boolean.TRUE.equals(fine)) {
                    obtenerUbicacionActual();
                }
            });

    private final ActivityResultLauncher<Uri> tomarFotoLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), exito -> {
                if (Boolean.TRUE.equals(exito) && uriFotoCamara != null) {
                    agregarFoto(uriFotoCamara);
                }
            });

    private final ActivityResultLauncher<String> seleccionarGaleriaLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    agregarFoto(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNuevaIncidenciaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        incidenciaRepository = new IncidenciaRepository();

        configurarPrioridades();
        configurarBotones();
    }

    private void configurarPrioridades() {
        String[] prioridades = {
                Incidencia.PRIORIDAD_BAJA,
                Incidencia.PRIORIDAD_MEDIA,
                Incidencia.PRIORIDAD_ALTA,
                Incidencia.PRIORIDAD_CRITICA
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, prioridades);
        binding.spPrioridad.setAdapter(adapter);
        binding.spPrioridad.setSelection(1);
    }

    private void configurarBotones() {
        binding.btnCamara.setOnClickListener(v -> abrirCamara());
        binding.btnGaleria.setOnClickListener(v -> seleccionarGaleriaLauncher.launch("image/*"));
        binding.btnObtenerUbicacion.setOnClickListener(v -> solicitarYValidarUbicacion());
        binding.btnGuardarReporte.setOnClickListener(v -> validarYGuardarReporte());
    }

    private void abrirCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permisosLauncher.launch(new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION
            });
            return;
        }

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "FixITQ_" + System.currentTimeMillis());
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        uriFotoCamara = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        if (uriFotoCamara != null) {
            tomarFotoLauncher.launch(uriFotoCamara);
        } else {
            Toast.makeText(this, "No se pudo preparar la captura de foto.", Toast.LENGTH_SHORT).show();
        }
    }

    private void agregarFoto(Uri uri) {
        fotosSeleccionadas.add(uri);
        binding.tvFotosSeleccionadas.setText("Fotos seleccionadas: " + fotosSeleccionadas.size());
        binding.ivPreviewFoto.setVisibility(android.view.View.VISIBLE);
        binding.ivPreviewFoto.setImageURI(uri);
    }

    private void solicitarYValidarUbicacion() {
        boolean tieneFine = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (!tieneFine) {
            List<String> permisos = new ArrayList<>();
            permisos.add(Manifest.permission.ACCESS_FINE_LOCATION);
            permisos.add(Manifest.permission.ACCESS_COARSE_LOCATION);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permisos.add(Manifest.permission.POST_NOTIFICATIONS);
            }
            permisosLauncher.launch(permisos.toArray(new String[0]));
            return;
        }

        obtenerUbicacionActual();
    }

    private void obtenerUbicacionActual() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        binding.tvEstadoUbicacion.setText("Consultando GPS...");
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location == null) {
                        binding.tvEstadoUbicacion.setText("No se obtuvo ubicación. Activa el GPS en el emulador/dispositivo.");
                        return;
                    }

                    double lat = location.getLatitude();
                    double lng = location.getLongitude();

                    if (ValidadorCampus.estaDentroDelCampus(lat, lng)) {
                        ubicacionValidada = new GeoPoint(lat, lng);
                        binding.tvEstadoUbicacion.setText(String.format(
                                "Dentro del campus ITQ (%.5f, %.5f)", lat, lng));
                    } else {
                        ubicacionValidada = null;
                        binding.tvEstadoUbicacion.setText(String.format(
                                "Fuera del perímetro del campus ITQ (%.5f, %.5f)", lat, lng));
                        Toast.makeText(this,
                                "Debes encontrarte dentro del campus ITQ para registrar el reporte.",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e ->
                        binding.tvEstadoUbicacion.setText("Error al leer GPS: " + e.getMessage()));
    }

    private void validarYGuardarReporte() {
        String titulo = binding.etTitulo.getText() != null ? binding.etTitulo.getText().toString().trim() : "";
        String edificio = binding.etEdificio.getText() != null ? binding.etEdificio.getText().toString().trim() : "";
        String descripcion = binding.etDescripcion.getText() != null ? binding.etDescripcion.getText().toString().trim() : "";
        String comentarioInicial = binding.etComentarioInicial.getText() != null
                ? binding.etComentarioInicial.getText().toString().trim() : "";
        String prioridad = binding.spPrioridad.getSelectedItem() != null
                ? binding.spPrioridad.getSelectedItem().toString() : Incidencia.PRIORIDAD_MEDIA;

        if (titulo.isEmpty() || edificio.isEmpty() || descripcion.isEmpty()) {
            Toast.makeText(this, "Completa título, edificio y descripción.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ubicacionValidada == null) {
            Toast.makeText(this, "Primero valida tu ubicación GPS dentro del campus ITQ.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "anonimo";

        binding.progressGuardar.setVisibility(android.view.View.VISIBLE);
        binding.btnGuardarReporte.setEnabled(false);

        List<Uri> copiaUris = new ArrayList<>(fotosSeleccionadas);
        Executors.newSingleThreadExecutor().execute(() -> {
            List<String> fotosCodificadas = new ArrayList<>();
            for (Uri uri : copiaUris) {
                String b64 = ImagenBase64.uriABase64(getApplicationContext(), uri);
                if (b64 != null) {
                    fotosCodificadas.add(b64);
                }
            }

            runOnUiThread(() -> {
                Incidencia nueva = new Incidencia();
                nueva.setTitulo(titulo);
                nueva.setEdificio(edificio);
                nueva.setPrioridad(prioridad);
                nueva.setDescripcion(descripcion);
                nueva.setUbicacion(ubicacionValidada);
                nueva.setFotos(fotosCodificadas);
                nueva.setEstatus(Incidencia.ESTATUS_PENDIENTE);
                nueva.setUsuario_id(uid);
                nueva.setTimestamp(Timestamp.now());

                if (!comentarioInicial.isEmpty()) {
                    List<String> listaComentarios = new ArrayList<>();
                    listaComentarios.add(comentarioInicial);
                    nueva.setComentarios(listaComentarios);
                }

                incidenciaRepository.crearIncidencia(nueva).observe(this, guardado -> {
                    binding.progressGuardar.setVisibility(android.view.View.GONE);
                    binding.btnGuardarReporte.setEnabled(true);

                    if (Boolean.TRUE.equals(guardado)) {
                        Toast.makeText(this, "Reporte enviado correctamente.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Error al guardar el reporte en Firestore.", Toast.LENGTH_LONG).show();
                    }
                });
            });
        });
    }
}
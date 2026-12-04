package com.tecnm.fixitq.ui;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.tecnm.fixitq.R;
import com.tecnm.fixitq.databinding.ActivityMapaIncidenciasBinding;
import com.tecnm.fixitq.model.Incidencia;
import com.tecnm.fixitq.model.Usuario;
import com.tecnm.fixitq.viewmodel.IncidenciasViewModel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapaIncidenciasActivity extends AppCompatActivity implements OnMapReadyCallback {

    private ActivityMapaIncidenciasBinding binding;
    private IncidenciasViewModel viewModel;
    private GoogleMap googleMap;
    private final Map<String, Incidencia> mapaMarcadores = new HashMap<>();
    private String rolActual = Usuario.ROL_ALUMNO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMapaIncidenciasBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        rolActual = getIntent().getStringExtra("EXTRA_ROL") != null
                ? getIntent().getStringExtra("EXTRA_ROL") : Usuario.ROL_ALUMNO;

        viewModel = new ViewModelProvider(this).get(IncidenciasViewModel.class);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapIncidencias);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        this.googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(true);

        // Centro aproximado del Campus ITQ
        LatLng centroCampus = new LatLng(20.6065, -100.4090);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(centroCampus, 16f));

        googleMap.setOnInfoWindowClickListener((Marker marker) -> {
            Incidencia seleccionada = mapaMarcadores.get(marker.getId());
            if (seleccionada != null && seleccionada.getId() != null) {
                Intent intent = new Intent(this, DetalleIncidenciaActivity.class);
                intent.putExtra("EXTRA_INCIDENCIA_ID", seleccionada.getId());
                intent.putExtra("EXTRA_ROL", rolActual);
                startActivity(intent);
            }
        });

        observarIncidenciasParaMapa();
    }

    private void observarIncidenciasParaMapa() {
        viewModel.getIncidenciasFiltradas().observe(this, this::pintarMarcadores);
    }

    private void pintarMarcadores(List<Incidencia> lista) {
        if (googleMap == null) return;
        googleMap.clear();
        mapaMarcadores.clear();

        int contador = 0;
        if (lista != null) {
            for (Incidencia item : lista) {
                if (item.getUbicacion() != null) {
                    LatLng pos = new LatLng(
                            item.getUbicacion().getLatitude(),
                            item.getUbicacion().getLongitude());

                    String titulo = item.getTitulo() != null ? item.getTitulo() : "Incidencia";
                    String snippet = (item.getEdificio() != null ? item.getEdificio() : "")
                            + " • " + (item.getEstatus() != null ? item.getEstatus() : "");

                    Marker marker = googleMap.addMarker(new MarkerOptions()
                            .position(pos)
                            .title(titulo)
                            .snippet(snippet));

                    if (marker != null) {
                        mapaMarcadores.put(marker.getId(), item);
                        contador++;
                    }
                }
            }
        }
        binding.tvContadorMapa.setText("Incidencias en mapa: " + contador);
    }
}
package com.tecnm.fixitq.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.tecnm.fixitq.model.Incidencia;
import com.tecnm.fixitq.model.Usuario;
import com.tecnm.fixitq.repository.IncidenciaRepository;
import java.util.ArrayList;
import java.util.List;

public class IncidenciasViewModel extends ViewModel {

    public static final String FILTRO_TODOS = "Todos";

    private final IncidenciaRepository repository;
    private final LiveData<List<Incidencia>> todasLasIncidencias;
    private final MutableLiveData<String> filtroEstatus = new MutableLiveData<>(FILTRO_TODOS);
    private final MutableLiveData<String> filtroRol = new MutableLiveData<>(Usuario.ROL_ALUMNO);
    private final MutableLiveData<String> uidActual = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> soloMisReportes = new MutableLiveData<>(false);
    private final MediatorLiveData<List<Incidencia>> incidenciasFiltradas = new MediatorLiveData<>();

    public IncidenciasViewModel() {
        this.repository = new IncidenciaRepository();
        this.todasLasIncidencias = repository.observarIncidencias();

        incidenciasFiltradas.addSource(todasLasIncidencias, lista -> aplicarFiltros());
        incidenciasFiltradas.addSource(filtroEstatus, f -> aplicarFiltros());
        incidenciasFiltradas.addSource(filtroRol, r -> aplicarFiltros());
        incidenciasFiltradas.addSource(uidActual, u -> aplicarFiltros());
        incidenciasFiltradas.addSource(soloMisReportes, s -> aplicarFiltros());
    }

    public LiveData<List<Incidencia>> getIncidenciasFiltradas() {
        return incidenciasFiltradas;
    }

    public void configurarUsuario(String rol, String uid) {
        filtroRol.setValue(rol != null ? rol : Usuario.ROL_ALUMNO);
        uidActual.setValue(uid != null ? uid : "");
    }

    public void setFiltroEstatus(String estatus) {
        filtroEstatus.setValue(estatus);
    }

    public void setSoloMisReportes(boolean soloMios) {
        soloMisReportes.setValue(soloMios);
    }

    public LiveData<Boolean> actualizarEstatusYComentario(String id, String estatus, String comentario) {
        return repository.actualizarEstatusYComentario(id, estatus, comentario);
    }

    private void aplicarFiltros() {
        List<Incidencia> origen = todasLasIncidencias.getValue();
        if (origen == null) {
            incidenciasFiltradas.setValue(new ArrayList<>());
            return;
        }

        String estatusSel = filtroEstatus.getValue() != null ? filtroEstatus.getValue() : FILTRO_TODOS;
        String rolSel = filtroRol.getValue() != null ? filtroRol.getValue() : Usuario.ROL_ALUMNO;
        String uidSel = uidActual.getValue() != null ? uidActual.getValue() : "";
        boolean filtrarPropios = Boolean.TRUE.equals(soloMisReportes.getValue());

        List<Incidencia> salida = new ArrayList<>();
        for (Incidencia item : origen) {
            boolean cumpleEstatus = FILTRO_TODOS.equals(estatusSel)
                    || estatusSel.equalsIgnoreCase(item.getEstatus());

            boolean cumplePropiedad = true;
            if (Usuario.ROL_ALUMNO.equals(rolSel) && filtrarPropios && !uidSel.isEmpty()) {
                cumplePropiedad = uidSel.equals(item.getUsuario_id());
            }

            if (cumpleEstatus && cumplePropiedad) {
                salida.add(item);
            }
        }
        incidenciasFiltradas.setValue(salida);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        repository.detenerEscucha();
    }
}
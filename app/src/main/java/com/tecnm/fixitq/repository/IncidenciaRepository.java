package com.tecnm.fixitq.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.tecnm.fixitq.model.Incidencia;
import java.util.ArrayList;
import java.util.List;

public class IncidenciaRepository {

    private final FirebaseFirestore db;
    private ListenerRegistration listenerRegistration;

    public IncidenciaRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    public LiveData<List<Incidencia>> observarIncidencias() {
        MutableLiveData<List<Incidencia>> liveData = new MutableLiveData<>(new ArrayList<>());

        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }

        listenerRegistration = db.collection("incidencias")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) {
                        return;
                    }
                    List<Incidencia> lista = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : snapshots.getDocuments()) {
                        Incidencia item = doc.toObject(Incidencia.class);
                        if (item != null) {
                            if (item.getId() == null || item.getId().isEmpty()) {
                                item.setId(doc.getId());
                            }
                            lista.add(item);
                        }
                    }
                    liveData.setValue(lista);
                });

        return liveData;
    }

    public LiveData<Boolean> crearIncidencia(Incidencia incidencia) {
        MutableLiveData<Boolean> resultado = new MutableLiveData<>();
        String docId = db.collection("incidencias").document().getId();
        incidencia.setId(docId);

        db.collection("incidencias").document(docId)
                .set(incidencia)
                .addOnSuccessListener(unused -> resultado.setValue(true))
                .addOnFailureListener(e -> resultado.setValue(false));

        return resultado;
    }

    public LiveData<Boolean> actualizarEstatusYComentario(String idIncidencia, String nuevoEstatus, String nuevoComentario) {
        MutableLiveData<Boolean> resultado = new MutableLiveData<>();

        db.collection("incidencias").document(idIncidencia).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        resultado.setValue(false);
                        return;
                    }
                    Incidencia actual = doc.toObject(Incidencia.class);
                    List<String> comentarios = (actual != null && actual.getComentarios() != null)
                            ? new ArrayList<>(actual.getComentarios())
                            : new ArrayList<>();

                    if (nuevoComentario != null && !nuevoComentario.trim().isEmpty()) {
                        comentarios.add(nuevoComentario.trim());
                    }

                    db.collection("incidencias").document(idIncidencia)
                            .update(
                                    "estatus", nuevoEstatus,
                                    "comentarios", comentarios
                            )
                            .addOnSuccessListener(unused -> resultado.setValue(true))
                            .addOnFailureListener(e -> resultado.setValue(false));
                })
                .addOnFailureListener(e -> resultado.setValue(false));

        return resultado;
    }

    public void detenerEscucha() {
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
    }
}
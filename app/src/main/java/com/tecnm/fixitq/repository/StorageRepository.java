package com.tecnm.fixitq.repository;

import android.net.Uri;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StorageRepository {

    private final StorageReference storageRef;

    public StorageRepository() {
        this.storageRef = FirebaseStorage.getInstance().getReference("incidencias_fotos");
    }

    public LiveData<List<String>> subirImagenes(List<Uri> uris) {
        MutableLiveData<List<String>> urlsDescarga = new MutableLiveData<>();
        List<String> urlsAcumuladas = new ArrayList<>();

        if (uris == null || uris.isEmpty()) {
            urlsDescarga.setValue(urlsAcumuladas);
            return urlsDescarga;
        }

        subirRecursivo(uris, 0, urlsAcumuladas, urlsDescarga);
        return urlsDescarga;
    }

    private void subirRecursivo(List<Uri> uris, int indice, List<String> acumuladas, MutableLiveData<List<String>> resultado) {
        if (indice >= uris.size()) {
            resultado.setValue(acumuladas);
            return;
        }

        Uri uriActual = uris.get(indice);
        StorageReference archivoRef = storageRef.child(UUID.randomUUID().toString() + ".jpg");

        archivoRef.putFile(uriActual)
                .continueWithTask(task -> {
                    if (!task.isSuccessful()) {
                        throw task.getException() != null
                                ? task.getException()
                                : new RuntimeException("Error al subir imagen");
                    }
                    return archivoRef.getDownloadUrl();
                })
                .addOnSuccessListener(downloadUri -> {
                    acumuladas.add(downloadUri.toString());
                    subirRecursivo(uris, indice + 1, acumuladas, resultado);
                })
                .addOnFailureListener(e -> subirRecursivo(uris, indice + 1, acumuladas, resultado));
    }
}
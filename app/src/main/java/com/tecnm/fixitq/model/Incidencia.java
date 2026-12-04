package com.tecnm.fixitq.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.GeoPoint;
import java.util.ArrayList;
import java.util.List;

public class Incidencia {
    public static final String ESTATUS_PENDIENTE = "Pendiente";
    public static final String ESTATUS_EN_PROCESO = "En proceso";
    public static final String ESTATUS_RESUELTO = "Resuelto";

    public static final String PRIORIDAD_BAJA = "Baja";
    public static final String PRIORIDAD_MEDIA = "Media";
    public static final String PRIORIDAD_ALTA = "Alta";
    public static final String PRIORIDAD_CRITICA = "Crítica";

    private String id;
    private String titulo;
    private String descripcion;
    private String edificio;
    private GeoPoint ubicacion;
    private List<String> fotos;
    private String estatus;
    private String prioridad;
    private List<String> comentarios;
    private String usuario_id;
    private Timestamp timestamp;

    public Incidencia() {
        this.fotos = new ArrayList<>();
        this.comentarios = new ArrayList<>();
        this.estatus = ESTATUS_PENDIENTE;
        this.prioridad = PRIORIDAD_MEDIA;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getEdificio() { return edificio; }
    public void setEdificio(String edificio) { this.edificio = edificio; }

    public GeoPoint getUbicacion() { return ubicacion; }
    public void setUbicacion(GeoPoint ubicacion) { this.ubicacion = ubicacion; }

    public List<String> getFotos() { return fotos; }
    public void setFotos(List<String> fotos) { this.fotos = fotos; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }

    public List<String> getComentarios() { return comentarios; }
    public void setComentarios(List<String> comentarios) { this.comentarios = comentarios; }

    public String getUsuario_id() { return usuario_id; }
    public void setUsuario_id(String usuario_id) { this.usuario_id = usuario_id; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
}
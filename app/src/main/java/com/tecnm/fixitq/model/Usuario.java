package com.tecnm.fixitq.model;

import com.google.firebase.Timestamp;

public class Usuario {
    public static final String ROL_ALUMNO = "alumno";
    public static final String ROL_ADMIN = "admin";

    private String uid;
    private String nombre;
    private String correo;
    private String rol;
    private Timestamp fecha_registro;

    public Usuario() {
    }

    public Usuario(String uid, String nombre, String correo, String rol, Timestamp fecha_registro) {
        this.uid = uid;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.fecha_registro = fecha_registro;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Timestamp getFecha_registro() { return fecha_registro; }
    public void setFecha_registro(Timestamp fecha_registro) { this.fecha_registro = fecha_registro; }
}
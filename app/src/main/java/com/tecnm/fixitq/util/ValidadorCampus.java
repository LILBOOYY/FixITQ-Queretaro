package com.tecnm.fixitq.util;

import java.util.Locale;

public class ValidadorCampus {
    // Coordenadas aproximadas de referencia del Campus ITQ y radio en metros
    public static final double LAT_CAMPUS_ITQ = 20.6056;
    public static final double LNG_CAMPUS_ITQ = -100.3905;
    public static final double RADIO_PERIMETRO_METROS = 650.0;

    private ValidadorCampus() {
    }

    public static boolean esCorreoInstitucionalValido(String correo) {
        if (correo == null) return false;
        String normalizado = correo.trim().toLowerCase();
        return normalizado.endsWith("@itq.edu.mx") || normalizado.endsWith("@queretaro.tecnm.mx");
    }

    public static double calcularDistanciaMetros(double lat1, double lng1, double lat2, double lng2) {
        double radioTierra = 6371000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return radioTierra * c;
    }

    public static boolean estaDentroDelCampus(double lat, double lng) {
        double distancia = calcularDistanciaMetros(lat, lng, LAT_CAMPUS_ITQ, LNG_CAMPUS_ITQ);
        return distancia <= RADIO_PERIMETRO_METROS;
    }
}
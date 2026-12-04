package com.tecnm.fixitq.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ImagenBase64 {

    private static final int MAX_ANCHO = 640;
    private static final int CALIDAD_JPEG = 45;

    private ImagenBase64() {
    }

    public static String uriABase64(Context context, Uri uri) {
        if (context == null || uri == null) return null;
        try (InputStream inputStream = context.getContentResolver().openInputStream(uri)) {
            if (inputStream == null) return null;
            Bitmap original = BitmapFactory.decodeStream(inputStream);
            if (original == null) return null;

            Bitmap escalada = redimensionarSiNecesario(original, MAX_ANCHO);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            escalada.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, baos);
            byte[] bytes = baos.toByteArray();

            if (escalada != original) {
                escalada.recycle();
            }
            original.recycle();

            return Base64.encodeToString(bytes, Base64.NO_WRAP);
        } catch (Exception e) {
            return null;
        }
    }

    public static Bitmap base64ABitmap(String base64Str) {
        if (base64Str == null || base64Str.isEmpty()) return null;
        try {
            byte[] bytes = Base64.decode(base64Str, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) {
            return null;
        }
    }

    private static Bitmap redimensionarSiNecesario(Bitmap bitmap, int maxAncho) {
        int ancho = bitmap.getWidth();
        int alto = bitmap.getHeight();
        if (ancho <= maxAncho || ancho == 0) {
            return bitmap;
        }
        float proporcion = (float) maxAncho / (float) ancho;
        int nuevoAlto = Math.max(1, Math.round(alto * proporcion));
        return Bitmap.createScaledBitmap(bitmap, maxAncho, nuevoAlto, true);
    }
}
package com.ejemplo.rdmproyecto;

import android.content.Context;
import android.util.Log;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class DatabaseHelper {
    private Context context;
    private RequestQueue requestQueue;
    private static final String BASE_URL = "http://192.168.200.99/rdm_proyecto/";
    private static final String TAG = "DatabaseHelper";

    public DatabaseHelper(Context context) {
        this.context = context;
        this.requestQueue = Volley.newRequestQueue(context);
    }

    public interface DatabaseCallback {
        void onSuccess(JSONObject response);
        void onError(String error);
    }

    public void makePostRequest(String endpoint, Map<String, String> params, final DatabaseCallback callback) {
        String url = BASE_URL + endpoint;

        Log.d(TAG, "🔗 Conectando a: " + url);
        Log.d(TAG, "📤 Parámetros: " + params.toString());

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                new JSONObject(params),
                response -> {
                    Log.d(TAG, "✅ Respuesta exitosa de " + endpoint + ": " + response.toString());
                    callback.onSuccess(response);
                },
                error -> {
                    String errorMessage = handleVolleyError(error, endpoint);
                    Log.e(TAG, "❌ Error en " + endpoint + ": " + errorMessage);
                    callback.onError(errorMessage);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json; charset=utf-8");
                headers.put("Accept", "application/json");
                return headers;
            }

            @Override
            public byte[] getBody() {
                try {
                    JSONObject jsonBody = new JSONObject(params);
                    String requestBody = jsonBody.toString();
                    Log.d(TAG, "📦 Cuerpo de la petición: " + requestBody);
                    return requestBody.getBytes(StandardCharsets.UTF_8);
                } catch (Exception e) {
                    Log.e(TAG, "Error creando cuerpo JSON: " + e.getMessage());
                    return null;
                }
            }
        };

        // Configurar política de reintentos
        request.setRetryPolicy(new DefaultRetryPolicy(
                10000, // 10 segundos timeout
                0,     // No reintentos
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        requestQueue.add(request);
    }

    private String handleVolleyError(VolleyError error, String endpoint) {
        if (error.networkResponse != null) {
            int statusCode = error.networkResponse.statusCode;
            String errorBody = "No disponible";

            try {
                errorBody = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                Log.e(TAG, "Cuerpo del error HTTP " + statusCode + ": " + errorBody);
            } catch (Exception e) {
                Log.e(TAG, "Error leyendo cuerpo de error", e);
            }

            switch (statusCode) {
                case 404:
                    return "Archivo PHP no encontrado: " + endpoint;
                case 500:
                    return "Error interno del servidor en: " + endpoint;
                case 403:
                    return "Acceso denegado al servidor";
                default:
                    return "Error HTTP " + statusCode + " en: " + endpoint;
            }
        } else {
            if (error.getMessage() != null) {
                if (error.getMessage().contains("Failed to connect")) {
                    return "No se pudo conectar al servidor. Verifica la IP y que Apache esté corriendo";
                } else if (error.getMessage().contains("timeout")) {
                    return "Timeout de conexión con el servidor";
                } else if (error.getMessage().contains("NoConnectionError")) {
                    return "Sin conexión a internet";
                }
            }
            return "Error de red: " + (error.getMessage() != null ? error.getMessage() : "Desconocido");
        }
    }

    // Métodos específicos
    public void login(String email, String password, DatabaseCallback callback) {
        Map<String, String> params = new HashMap<>();
        params.put("email", email);
        params.put("password", password);
        makePostRequest("login.php", params, callback);
    }

    public void registrarUsuario(String nombre, String email, String password, DatabaseCallback callback) {
        Map<String, String> params = new HashMap<>();
        params.put("nombre", nombre);
        params.put("email", email);
        params.put("password", password);
        makePostRequest("registro.php", params, callback);
    }

    public void registrarMascota(int idUsuario, String nombre, String especie, String raza,
                                 int edad, String color, double peso, DatabaseCallback callback) {
        Map<String, String> params = new HashMap<>();
        params.put("id_usuario", String.valueOf(idUsuario));
        params.put("nombre", nombre);
        params.put("especie", especie);
        params.put("raza", raza);
        params.put("edad", String.valueOf(edad));
        params.put("color", color);
        params.put("peso", String.valueOf(peso));
        makePostRequest("guardar_mascota.php", params, callback);
    }

    public void obtenerMascotas(int idUsuario, DatabaseCallback callback) {
        Map<String, String> params = new HashMap<>();
        params.put("id_usuario", String.valueOf(idUsuario));
        makePostRequest("obtener_mascotas.php", params, callback);
    }
}
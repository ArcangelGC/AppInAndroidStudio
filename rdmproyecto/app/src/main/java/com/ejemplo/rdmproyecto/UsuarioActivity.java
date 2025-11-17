package com.ejemplo.rdmproyecto;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UsuarioActivity extends AppCompatActivity {

    private TextInputEditText etNombreMascota, etEspecie, etRaza, etEdad, etColor, etPeso;
    private Button btnGuardarMascota;
    private ProgressBar progressBar;
    private RecyclerView recyclerViewMascotas;
    private TextView tvListaMascotas;

    private RequestQueue requestQueue;
    private MascotaAdapter mascotaAdapter;
    private List<JSONObject> listaMascotas;

    private int idUsuario;
    private String nombreUsuario, emailUsuario;

    private static final String URL_GUARDAR_MASCOTA = "http://192.168.200.99/rdm_proyecto/guardar_mascota.php";
    private static final String URL_OBTENER_MASCOTAS = "http://192.168.200.99/rdm_proyecto/obtener_mascotas.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuario);

        // Obtener datos del usuario
        idUsuario = getIntent().getIntExtra("id_usuario", 0);
        nombreUsuario = getIntent().getStringExtra("nombre");
        emailUsuario = getIntent().getStringExtra("email");

        initViews();
        setupRecyclerView();
        setupClickListeners();

        requestQueue = Volley.newRequestQueue(this);

        // Cargar mascotas existentes
        cargarMascotas();
    }

    private void initViews() {
        etNombreMascota = findViewById(R.id.etNombreMascota);
        etEspecie = findViewById(R.id.etEspecie);
        etRaza = findViewById(R.id.etRaza);
        etEdad = findViewById(R.id.etEdad);
        etColor = findViewById(R.id.etColor);
        etPeso = findViewById(R.id.etPeso);
        btnGuardarMascota = findViewById(R.id.btnGuardarMascota);
        progressBar = findViewById(R.id.progressBar);
        recyclerViewMascotas = findViewById(R.id.recyclerViewMascotas);
        tvListaMascotas = findViewById(R.id.tvListaMascotas);

        // Actualizar título con nombre del usuario
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bienvenido " + nombreUsuario);
        }
    }

    private void setupRecyclerView() {
        listaMascotas = new ArrayList<>();
        mascotaAdapter = new MascotaAdapter(listaMascotas);
        recyclerViewMascotas.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewMascotas.setAdapter(mascotaAdapter);
    }

    private void setupClickListeners() {
        btnGuardarMascota.setOnClickListener(v -> guardarMascota());
    }

    private void guardarMascota() {
        String nombre = etNombreMascota.getText().toString().trim();
        String especie = etEspecie.getText().toString().trim();
        String raza = etRaza.getText().toString().trim();
        String edadStr = etEdad.getText().toString().trim();
        String color = etColor.getText().toString().trim();
        String pesoStr = etPeso.getText().toString().trim();

        if (nombre.isEmpty() || especie.isEmpty() || raza.isEmpty() || edadStr.isEmpty()) {
            Toast.makeText(this, "Por favor complete los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        int edad;
        double peso = 0;

        try {
            edad = Integer.parseInt(edadStr);
            if (!pesoStr.isEmpty()) {
                peso = Double.parseDouble(pesoStr);
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Edad y peso deben ser números válidos", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        Map<String, String> params = new HashMap<>();
        params.put("id_usuario", String.valueOf(idUsuario));
        params.put("nombre", nombre);
        params.put("especie", especie);
        params.put("raza", raza);
        params.put("edad", String.valueOf(edad));
        params.put("color", color);
        params.put("peso", String.valueOf(peso));

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                URL_GUARDAR_MASCOTA,
                new JSONObject(params),
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        showLoading(false);
                        try {
                            String status = response.getString("status");
                            String message = response.getString("message");

                            Toast.makeText(UsuarioActivity.this, message, Toast.LENGTH_SHORT).show();

                            if (status.equals("success")) {
                                limpiarFormulario();
                                cargarMascotas(); // Recargar la lista
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(UsuarioActivity.this, "Error al procesar respuesta", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        showLoading(false);
                        Toast.makeText(UsuarioActivity.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(request);
    }

    private void cargarMascotas() {
        showLoading(true);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_OBTENER_MASCOTAS,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        showLoading(false);
                        listaMascotas.clear();
                        try {
                            Log.d("MASCOTAS_RESPONSE", "Respuesta completa: " + response);

                            // Intentar parsear como JSONObject primero
                            try {
                                JSONObject jsonResponse = new JSONObject(response);

                                // Verificar diferentes estructuras posibles
                                if (jsonResponse.has("mascotas")) {
                                    JSONArray mascotasArray = jsonResponse.getJSONArray("mascotas");
                                    procesarMascotasArray(mascotasArray);
                                }
                                else if (jsonResponse.has("data")) {
                                    JSONArray mascotasArray = jsonResponse.getJSONArray("data");
                                    procesarMascotasArray(mascotasArray);
                                }
                                else if (jsonResponse.has("status")) {
                                    String status = jsonResponse.getString("status");
                                    if (status.equals("success") && jsonResponse.has("mascotas")) {
                                        JSONArray mascotasArray = jsonResponse.getJSONArray("mascotas");
                                        procesarMascotasArray(mascotasArray);
                                    } else {
                                        String message = jsonResponse.optString("message", "No se encontraron mascotas");
                                        Toast.makeText(UsuarioActivity.this, message, Toast.LENGTH_SHORT).show();
                                    }
                                }
                                else {
                                    // Si no coincide con ninguna estructura conocida, intentar como array
                                    procesarRespuestaComoArray(response);
                                }

                            } catch (JSONException e) {
                                // Si falla como objeto, intentar como array directamente
                                Log.d("MASCOTAS_DEBUG", "No es JSONObject, intentando como array...");
                                procesarRespuestaComoArray(response);
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.e("MASCOTAS_ERROR", "Error general: " + e.getMessage());
                            Toast.makeText(UsuarioActivity.this, "Error al procesar mascotas: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        showLoading(false);
                        Log.e("MASCOTAS_ERROR", "Error Volley: " + error.toString());
                        Toast.makeText(UsuarioActivity.this, "Error al cargar mascotas: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_usuario", String.valueOf(idUsuario));
                return params;
            }

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/x-www-form-urlencoded");
                return headers;
            }
        };

        requestQueue.add(request);
    }

    private void procesarRespuestaComoArray(String response) {
        try {
            JSONArray mascotasArray = new JSONArray(response);
            procesarMascotasArray(mascotasArray);
        } catch (JSONException e) {
            Log.e("MASCOTAS_ERROR", "No se pudo parsear como array: " + e.getMessage());
            Toast.makeText(UsuarioActivity.this, "Formato de respuesta no válido", Toast.LENGTH_SHORT).show();
        }
    }

    private void procesarMascotasArray(JSONArray mascotasArray) throws JSONException {
        for (int i = 0; i < mascotasArray.length(); i++) {
            listaMascotas.add(mascotasArray.getJSONObject(i));
        }
        mascotaAdapter.notifyDataSetChanged();

        // Actualizar texto según si hay mascotas o no
        if (listaMascotas.isEmpty()) {
            tvListaMascotas.setText("No hay mascotas registradas");
        } else {
            tvListaMascotas.setText("Mis Mascotas Registradas (" + listaMascotas.size() + ")");
        }

        Log.d("MASCOTAS_DEBUG", "Mascotas cargadas: " + listaMascotas.size());
    }

    private void limpiarFormulario() {
        etNombreMascota.setText("");
        etEspecie.setText("");
        etRaza.setText("");
        etEdad.setText("");
        etColor.setText("");
        etPeso.setText("");
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnGuardarMascota.setEnabled(!show);
    }
}
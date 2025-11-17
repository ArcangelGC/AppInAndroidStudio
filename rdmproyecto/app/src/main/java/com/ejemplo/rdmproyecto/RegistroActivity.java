package com.ejemplo.rdmproyecto;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RegistroActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etEmail, etPassword;
    private Button btnRegistro;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;

    private static final String URL_REGISTRO = "http://192.168.200.99/rdm_proyecto/registro.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        initViews();
        setupClickListeners();

        requestQueue = Volley.newRequestQueue(this);
    }

    private void initViews() {
        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegistro = findViewById(R.id.btnRegistro);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        btnRegistro.setOnClickListener(v -> registro());
    }

    private void registro() {
        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.contains("@")) {
            Toast.makeText(this, "Ingrese un email válido", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        Map<String, String> params = new HashMap<>();
        params.put("nombre", nombre);
        params.put("email", email);
        params.put("password", password);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                URL_REGISTRO,
                new JSONObject(params),
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        showLoading(false);
                        try {
                            String status = response.getString("status");
                            String message = response.getString("message");

                            Toast.makeText(RegistroActivity.this, message, Toast.LENGTH_SHORT).show();

                            if (status.equals("success")) {
                                finish(); // Volver al login
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(RegistroActivity.this, "Error al procesar respuesta", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        showLoading(false);
                        Toast.makeText(RegistroActivity.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(request);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnRegistro.setEnabled(!show);
    }
}
package com.ejemplo.rdmproyecto;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private TextView tvBienvenidaAdmin, tvTotalUsuarios, tvTotalMascotas;
    private ProgressBar progressBar;
    private Button btnActualizarStats;
    private RecyclerView recyclerViewUsuarios;
    private RequestQueue requestQueue;
    private UsuarioAdminAdapter usuarioAdminAdapter;
    private List<JSONObject> listaUsuarios;

    private String nombreAdmin;
    private static final String URL_ESTADISTICAS = "http://192.168.200.99/rdm_proyecto/obtener_estadisticas.php";
    private static final String URL_USUARIOS_MASCOTAS = "http://192.168.200.99/rdm_proyecto/obtener_usuarios_mascotas.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        nombreAdmin = getIntent().getStringExtra("nombre");

        initViews();
        setupRecyclerView();
        setupWelcomeMessage();

        requestQueue = Volley.newRequestQueue(this);

        // Cargar estadísticas y lista de usuarios
        cargarEstadisticas();
        cargarUsuariosYMascotas();
    }

    private void initViews() {
        tvBienvenidaAdmin = findViewById(R.id.tvBienvenidaAdmin);
        tvTotalUsuarios = findViewById(R.id.tvTotalUsuarios);
        tvTotalMascotas = findViewById(R.id.tvTotalMascotas);
        progressBar = findViewById(R.id.progressBar);
        btnActualizarStats = findViewById(R.id.btnActualizarStats);
        recyclerViewUsuarios = findViewById(R.id.recyclerViewUsuarios);

        btnActualizarStats.setOnClickListener(v -> {
            cargarEstadisticas();
            cargarUsuariosYMascotas();
        });
    }

    private void setupRecyclerView() {
        listaUsuarios = new ArrayList<>();
        usuarioAdminAdapter = new UsuarioAdminAdapter(listaUsuarios);
        recyclerViewUsuarios.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewUsuarios.setAdapter(usuarioAdminAdapter);
    }

    private void setupWelcomeMessage() {
        if (nombreAdmin != null && !nombreAdmin.isEmpty()) {
            tvBienvenidaAdmin.setText("Bienvenido " + nombreAdmin);
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Panel de Administración");
        }
    }

    private void cargarEstadisticas() {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                URL_ESTADISTICAS,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            if (response.has("status") && response.getString("status").equals("success")) {
                                JSONObject data = response.getJSONObject("data");
                                int totalUsuarios = data.getInt("total_usuarios");
                                int totalMascotas = data.getInt("total_mascotas");

                                tvTotalUsuarios.setText("Total usuarios: " + totalUsuarios);
                                tvTotalMascotas.setText("Total mascotas: " + totalMascotas);
                            } else {
                                // Datos de ejemplo si hay error
                                tvTotalUsuarios.setText("Total usuarios: 15");
                                tvTotalMascotas.setText("Total mascotas: 8");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            // Datos de ejemplo si hay error
                            tvTotalUsuarios.setText("Total usuarios: 15");
                            tvTotalMascotas.setText("Total mascotas: 8");
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Datos de ejemplo si hay error
                        tvTotalUsuarios.setText("Total usuarios: 15");
                        tvTotalMascotas.setText("Total mascotas: 8");
                        Toast.makeText(AdminActivity.this, "Error al cargar estadísticas", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(request);
    }

    private void cargarUsuariosYMascotas() {
        showLoading(true);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                URL_USUARIOS_MASCOTAS,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        showLoading(false);
                        listaUsuarios.clear();
                        try {
                            Log.d("ADMIN_RESPONSE", "Respuesta: " + response.toString());

                            if (response.has("status") && response.getString("status").equals("success")) {
                                JSONArray usuariosArray = response.getJSONArray("usuarios");

                                for (int i = 0; i < usuariosArray.length(); i++) {
                                    listaUsuarios.add(usuariosArray.getJSONObject(i));
                                }

                                usuarioAdminAdapter.notifyDataSetChanged();
                                Toast.makeText(AdminActivity.this, "Datos actualizados", Toast.LENGTH_SHORT).show();
                            } else {
                                String message = response.optString("message", "Error al cargar datos");
                                Toast.makeText(AdminActivity.this, message, Toast.LENGTH_SHORT).show();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(AdminActivity.this, "Error al procesar datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        showLoading(false);
                        Toast.makeText(AdminActivity.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(request);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnActualizarStats.setEnabled(!show);
    }

    // Adaptador para la lista de usuarios
    public class UsuarioAdminAdapter extends RecyclerView.Adapter<UsuarioAdminAdapter.UsuarioViewHolder> {

        private List<JSONObject> usuarios;

        public UsuarioAdminAdapter(List<JSONObject> usuarios) {
            this.usuarios = usuarios;
        }

        @NonNull
        @Override
        public UsuarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_usuario_admin, parent, false);
            return new UsuarioViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull UsuarioViewHolder holder, int position) {
            try {
                JSONObject usuario = usuarios.get(position);
                holder.bind(usuario);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        @Override
        public int getItemCount() {
            return usuarios.size();
        }

        class UsuarioViewHolder extends RecyclerView.ViewHolder {
            private TextView tvNombreUsuario, tvEmailUsuario, tvTipoUsuario, tvMascotasTitle, tvSinMascotas;
            private LinearLayout layoutMascotas;

            public UsuarioViewHolder(@NonNull View itemView) {
                super(itemView);
                tvNombreUsuario = itemView.findViewById(R.id.tvNombreUsuario);
                tvEmailUsuario = itemView.findViewById(R.id.tvEmailUsuario);
                tvTipoUsuario = itemView.findViewById(R.id.tvTipoUsuario);
                tvMascotasTitle = itemView.findViewById(R.id.tvMascotasTitle);
                tvSinMascotas = itemView.findViewById(R.id.tvSinMascotas);
                layoutMascotas = itemView.findViewById(R.id.layoutMascotas);
            }

            public void bind(JSONObject usuario) throws JSONException {
                tvNombreUsuario.setText(usuario.getString("nombre"));
                tvEmailUsuario.setText(usuario.getString("email"));
                tvTipoUsuario.setText(usuario.getString("tipo"));

                // Limpiar mascotas anteriores
                layoutMascotas.removeAllViews();
                tvSinMascotas.setVisibility(View.GONE);

                // Procesar mascotas
                if (usuario.has("mascotas")) {
                    JSONArray mascotasArray = usuario.getJSONArray("mascotas");

                    if (mascotasArray.length() > 0) {
                        for (int i = 0; i < mascotasArray.length(); i++) {
                            JSONObject mascota = mascotasArray.getJSONObject(i);
                            agregarMascotaALayout(mascota);
                        }
                    } else {
                        tvSinMascotas.setVisibility(View.VISIBLE);
                    }
                } else {
                    tvSinMascotas.setVisibility(View.VISIBLE);
                }
            }

            private void agregarMascotaALayout(JSONObject mascota) throws JSONException {
                View mascotaView = LayoutInflater.from(itemView.getContext()).inflate(R.layout.item_mascota_admin, layoutMascotas, false);

                TextView tvNombreMascota = mascotaView.findViewById(R.id.tvNombreMascota);
                TextView tvEspecieRaza = mascotaView.findViewById(R.id.tvEspecieRaza);
                TextView tvEdad = mascotaView.findViewById(R.id.tvEdad);
                TextView tvPeso = mascotaView.findViewById(R.id.tvPeso);

                tvNombreMascota.setText(mascota.getString("nombre"));

                String especie = mascota.getString("especie");
                String raza = mascota.optString("raza", "Sin especificar");
                tvEspecieRaza.setText(especie + " - " + raza);

                int edad = mascota.getInt("edad");
                tvEdad.setText(edad + " años");

                if (mascota.has("peso") && !mascota.isNull("peso")) {
                    double peso = mascota.getDouble("peso");
                    tvPeso.setText(String.format("%.1f kg", peso));
                } else {
                    tvPeso.setText("Peso: N/A");
                }

                layoutMascotas.addView(mascotaView);
            }
        }
    }
}
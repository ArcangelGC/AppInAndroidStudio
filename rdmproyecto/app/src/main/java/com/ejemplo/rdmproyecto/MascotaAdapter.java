package com.ejemplo.rdmproyecto;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class MascotaAdapter extends RecyclerView.Adapter<MascotaAdapter.MascotaViewHolder> {

    private List<JSONObject> mascotas;

    public MascotaAdapter(List<JSONObject> mascotas) {
        this.mascotas = mascotas;
    }

    @NonNull
    @Override
    public MascotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mascota, parent, false);
        return new MascotaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MascotaViewHolder holder, int position) {
        try {
            JSONObject mascota = mascotas.get(position);
            holder.bind(mascota);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return mascotas.size();
    }

    public static class MascotaViewHolder extends RecyclerView.ViewHolder {
        private TextView tvNombreMascota, tvEspecieRaza, tvEdad, tvColor, tvPeso;

        public MascotaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreMascota = itemView.findViewById(R.id.tvNombreMascota);
            tvEspecieRaza = itemView.findViewById(R.id.tvEspecieRaza);
            tvEdad = itemView.findViewById(R.id.tvEdad);
            tvColor = itemView.findViewById(R.id.tvColor);
            tvPeso = itemView.findViewById(R.id.tvPeso);
        }

        public void bind(JSONObject mascota) throws JSONException {
            tvNombreMascota.setText(mascota.getString("nombre"));

            String especie = mascota.getString("especie");
            String raza = mascota.optString("raza", "Sin especificar");
            tvEspecieRaza.setText(especie + " - " + raza);

            int edad = mascota.getInt("edad");
            tvEdad.setText(edad + " años");

            String color = mascota.optString("color", "Sin especificar");
            tvColor.setText("Color: " + color);

            if (mascota.has("peso") && !mascota.isNull("peso")) {
                double peso = mascota.getDouble("peso");
                tvPeso.setText(String.format("%.1f kg", peso));
            } else {
                tvPeso.setText("Peso: N/A");
            }
        }
    }
}
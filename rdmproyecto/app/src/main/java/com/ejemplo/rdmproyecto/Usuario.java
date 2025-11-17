package com.ejemplo.rdmproyecto;

public class Usuario {
    private int id;
    private String nombre;
    private String email;
    private String tipo;
    private String password;

    public Usuario() {
        // Constructor vacío
    }

    public Usuario(int id, String nombre, String email, String tipo) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.tipo = tipo;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
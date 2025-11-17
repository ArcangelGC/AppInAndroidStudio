package com.ejemplo.rdmproyecto;

public class Mascota {
    private int id;
    private int idUsuario;
    private String nombre;
    private String especie;
    private String raza;
    private int edad;
    private String color;
    private double peso;

    public Mascota() {
        // Constructor vacío necesario para algunas operaciones
    }

    public Mascota(int id, int idUsuario, String nombre, String especie, String raza,
                   int edad, String color, double peso) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.especie = especie;
        this.raza = raza;
        this.edad = edad;
        this.color = color;
        this.peso = peso;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }

    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }
}
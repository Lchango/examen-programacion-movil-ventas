package com.teclemas.examensegundoparcial.models;

import com.google.firebase.Timestamp;

import java.util.HashMap;
import java.util.Map;

public class Venta {

    private String id;
    private String libro;
    private int cantidad;
    private double precioUnitario;
    private double total;
    private Timestamp fechaRegistro;

    public Venta() {
        // Constructor vacio requerido por Firestore.
    }

    public Venta(String libro, int cantidad, double precioUnitario) {
        this.libro = libro;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;

        // TODO ESTUDIANTE 1:
        // Calcular el total de la venta.
        // Formula: total = cantidad * precioUnitario
        total = cantidad * precioUnitario;

        // TODO ESTUDIANTE 2:
        // Asignar la fecha/hora actual usando Timestamp.now() la variable fechaRegistro
        fechaRegistro = Timestamp.now();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> data = new HashMap<>();

        // TODO ESTUDIANTE 3:
        // Mapear todos los campos requeridos para Firestore:
        // "libro" -> libro
        // "cantidad" -> cantidad
        // "precioUnitario" -> precioUnitario
        // "total" -> total
        // "fechaRegistro" -> fechaRegistro

        data.put("libro", libro);
        data.put("cantidad", cantidad);
        data.put("precioUnitario", precioUnitario);
        data.put("total", total);
        data.put("fechaRegistro", fechaRegistro);

        return data;
    }

    public static Venta fromMap(String id, Map<String, Object> map) {
        Venta venta = new Venta();
        venta.setId(id);
        if (map.get("libro") instanceof String) venta.setLibro((String) map.get("libro"));
        if (map.get("cantidad") instanceof Number) venta.setCantidad(((Number) map.get("cantidad")).intValue());
        if (map.get("precioUnitario") instanceof Number) venta.setPrecioUnitario(((Number) map.get("precioUnitario")).doubleValue());
        if (map.get("total") instanceof Number) venta.setTotal(((Number) map.get("total")).doubleValue());
        if (map.get("fechaRegistro") instanceof Timestamp) venta.setFechaRegistro((Timestamp) map.get("fechaRegistro"));
        return venta;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLibro() { return libro; }
    public void setLibro(String libro) { this.libro = libro; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public Timestamp getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Timestamp fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}

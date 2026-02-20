#!/usr/bin/env bash
set -euo pipefail

cat > app/src/main/java/com/teclemas/examensegundoparcial/models/Venta.java << 'JAVA'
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

        // TODO ESTUDIANTE 2:
        // Asignar la fecha/hora actual usando Timestamp.now()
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
JAVA

cat > app/src/main/java/com/teclemas/examensegundoparcial/ui/adapters/VentaAdapter.java << 'JAVA'
package com.teclemas.examensegundoparcial.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.teclemas.examensegundoparcial.R;
import com.teclemas.examensegundoparcial.models.Venta;

import java.util.List;

public class VentaAdapter extends RecyclerView.Adapter<VentaAdapter.VentaViewHolder> {

    private final List<Venta> ventas;

    public VentaAdapter(List<Venta> ventas) {
        this.ventas = ventas;
    }

    @NonNull
    @Override
    public VentaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_venta, parent, false);
        return new VentaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VentaViewHolder holder, int position) {
        Venta venta = ventas.get(position);

        // TODO ESTUDIANTE 4:
        // Mostrar libro, detalle y total en los 3 TextView:
        // holder.tvLibro   -> nombre del libro
        // holder.tvDetalle -> "Cantidad: X | Precio: $Y"
        // holder.tvTotal   -> "Total: $Z"

        holder.tvLibro.setText(venta.getLibro());
    }

    @Override
    public int getItemCount() {
        return ventas.size();
    }

    static class VentaViewHolder extends RecyclerView.ViewHolder {
        TextView tvLibro;
        TextView tvDetalle;
        TextView tvTotal;

        public VentaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLibro = itemView.findViewById(R.id.tv_item_libro);
            tvDetalle = itemView.findViewById(R.id.tv_item_detalle);
            tvTotal = itemView.findViewById(R.id.tv_item_total);
        }
    }
}
JAVA

cat > app/src/main/java/com/teclemas/examensegundoparcial/ui/activities/MainActivity.java << 'JAVA'
package com.teclemas.examensegundoparcial.ui.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.teclemas.examensegundoparcial.R;
import com.teclemas.examensegundoparcial.models.Venta;
import com.teclemas.examensegundoparcial.ui.adapters.VentaAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText etLibro;
    private EditText etCantidad;
    private EditText etPrecio;
    private Button btnRegistrar;
    private RecyclerView rvVentas;

    private FirebaseFirestore db;
    private final List<Venta> ventas = new ArrayList<>();
    private VentaAdapter ventaAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initRecycler();
        initFirestore();

        btnRegistrar.setOnClickListener(v -> {
            Venta venta = leerFormulario();
            if (venta == null) {
                Toast.makeText(this, "Datos invalidos", Toast.LENGTH_SHORT).show();
                return;
            }
            guardarVentaFirestore(venta);
        });

        cargarVentasFirestore();
    }

    private void initViews() {
        etLibro = findViewById(R.id.et_main_libro);
        etCantidad = findViewById(R.id.et_main_cantidad);
        etPrecio = findViewById(R.id.et_main_precio);
        btnRegistrar = findViewById(R.id.btn_main_registrar);
        rvVentas = findViewById(R.id.rv_main_ventas);
    }

    private void initRecycler() {
        ventaAdapter = new VentaAdapter(ventas);
        rvVentas.setLayoutManager(new LinearLayoutManager(this));
        rvVentas.setAdapter(ventaAdapter);
    }

    private void initFirestore() {
        db = FirebaseFirestore.getInstance();
    }

    private Venta leerFormulario() {
        String libro = etLibro.getText().toString().trim();
        String cantidadTxt = etCantidad.getText().toString().trim();
        String precioTxt = etPrecio.getText().toString().trim();

        // TODO ESTUDIANTE 5:
        // Validar campos y conversion numerica segura (try/catch NumberFormatException).
        // Si hay error, retornar null.
        if (!validarCampos(libro, cantidadTxt, precioTxt)) {
            return null;
        }

        int cantidad = Integer.parseInt(cantidadTxt);
        double precio = Double.parseDouble(precioTxt);
        double total = calcularTotal(cantidad, precio);

        Venta venta = new Venta();
        venta.setLibro(libro);
        venta.setCantidad(cantidad);
        venta.setPrecioUnitario(precio);
        venta.setTotal(total);
        venta.setFechaRegistro(Timestamp.now());
        return venta;
    }

    private boolean validarCampos(String libro, String cantidadTxt, String precioTxt) {
        // TODO ESTUDIANTE 6:
        // Reforzar validaciones:
        // - no vacios
        // - cantidad > 0
        // - precio > 0
        return !TextUtils.isEmpty(libro)
                && !TextUtils.isEmpty(cantidadTxt)
                && !TextUtils.isEmpty(precioTxt);
    }

    private double calcularTotal(int cantidad, double precioUnitario) {
        // TODO ESTUDIANTE 7:
        // Implementar: cantidad * precioUnitario
        return 0;
    }

    private void guardarVentaFirestore(@NonNull Venta venta) {
        // TODO ESTUDIANTE 8:
        // Guardar en coleccion "ventas" usando venta.toMap()
        // Manejar exito/error con Toast y refrescar lista al guardar.
        Map<String, Object> data = venta.toMap();
        db.collection("ventas").add(data)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Venta registrada", Toast.LENGTH_SHORT).show();
                    limpiarFormulario();
                    cargarVentasFirestore();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show());
    }

    private void cargarVentasFirestore() {
        // TODO ESTUDIANTE 9:
        // Consultar "ventas", convertir cada documento con Venta.fromMap,
        // actualizar lista y notificar adapter.
        Task<QuerySnapshot> task = db.collection("ventas").get();
        task.addOnSuccessListener(queryDocumentSnapshots -> {
            ventas.clear();
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                Map<String, Object> map = document.getData();
                ventas.add(Venta.fromMap(document.getId(), map));
            }
            ventaAdapter.notifyDataSetChanged();
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error al cargar ventas", Toast.LENGTH_SHORT).show());
    }

    private void limpiarFormulario() {
        etLibro.setText("");
        etCantidad.setText("");
        etPrecio.setText("");
        etLibro.requestFocus();
    }
}
JAVA

echo "Cambios aplicados."
rg "TODO ESTUDIANTE" app/src/main/java -n

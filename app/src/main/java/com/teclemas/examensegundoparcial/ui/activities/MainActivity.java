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
            Venta venta = leerFormulario(); // TODO 5
            if (venta == null) {
                Toast.makeText(this, "Datos inválidos", Toast.LENGTH_SHORT).show();
                return;
            }
            guardarVentaFirestore(venta); // TODO 8
        });

        cargarVentasFirestore(); // TODO 9
    }

    private void initViews() {
        // ✅ Mantengo tus IDs existentes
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

    // TODO 5: Validar campos + conversión numérica segura (sin crash)
    private Venta leerFormulario() {
        String libro = etLibro.getText().toString().trim();
        String cantidadTxt = etCantidad.getText().toString().trim();
        String precioTxt = etPrecio.getText().toString().trim();

        if (!validarCampos(libro, cantidadTxt, precioTxt)) { // TODO 6
            return null;
        }

        try {
            int cantidad = Integer.parseInt(cantidadTxt);
            double precio = Double.parseDouble(precioTxt);

            if (cantidad <= 0 || precio <= 0) return null;

            double total = calcularTotal(cantidad, precio); // TODO 7

            Venta venta = new Venta();
            venta.setLibro(libro);
            venta.setCantidad(cantidad);
            venta.setPrecioUnitario(precio);
            venta.setTotal(total);
            venta.setFechaRegistro(Timestamp.now());
            return venta;

        } catch (NumberFormatException e) {
            return null;
        }
    }

    // TODO 6: Validaciones completas y seguras
    private boolean validarCampos(String libro, String cantidadTxt, String precioTxt) {
        if (TextUtils.isEmpty(libro) || TextUtils.isEmpty(cantidadTxt) || TextUtils.isEmpty(precioTxt)) {
            return false;
        }
        try {
            int cantidad = Integer.parseInt(cantidadTxt);
            double precio = Double.parseDouble(precioTxt);
            return cantidad > 0 && precio > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // TODO 7
    private double calcularTotal(int cantidad, double precioUnitario) {
        return cantidad * precioUnitario;
    }

    // TODO 8
    private void guardarVentaFirestore(@NonNull Venta venta) {
        Map<String, Object> data = venta.toMap();

        db.collection("ventas").add(data)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Venta registrada", Toast.LENGTH_SHORT).show();
                    limpiarFormulario();
                    cargarVentasFirestore();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
                );
    }

    // TODO 9
    private void cargarVentasFirestore() {
        Task<QuerySnapshot> task = db.collection("ventas").get();

        task.addOnSuccessListener(queryDocumentSnapshots -> {
            ventas.clear();
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                Map<String, Object> map = document.getData();
                ventas.add(Venta.fromMap(document.getId(), map));
            }
            ventaAdapter.notifyDataSetChanged();
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error al cargar ventas", Toast.LENGTH_SHORT).show()
        );
    }

    private void limpiarFormulario() {
        etLibro.setText("");
        etCantidad.setText("");
        etPrecio.setText("");
        etLibro.requestFocus();
    }
}

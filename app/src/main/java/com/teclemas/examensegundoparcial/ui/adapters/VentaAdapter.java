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
        String detailText = String.format("Cantidad: %d | Precio: $%.2f",
                venta.getCantidad(),
                venta.getPrecioUnitario());
        holder.tvDetalle.setText(detailText);
        String totalText = String.format("Total: $%.2f",venta.getTotal());
        holder.tvTotal.setText(totalText);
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

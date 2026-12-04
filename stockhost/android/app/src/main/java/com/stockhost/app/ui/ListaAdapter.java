package com.stockhost.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.stockhost.app.databinding.ItemListaBinding;

import java.util.ArrayList;
import java.util.List;

/** Adaptador del RecyclerView para los listados de productos y proveedores. */
public class ListaAdapter extends RecyclerView.Adapter<ListaAdapter.Fila> {

    public interface AlPulsar {
        void pulsado(long id);
    }

    private final List<ItemLista> items = new ArrayList<>();
    private final AlPulsar alPulsar;

    public ListaAdapter(AlPulsar alPulsar) {
        this.alPulsar = alPulsar;
    }

    public void setItems(List<ItemLista> nuevos) {
        items.clear();
        items.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemListaBinding b = ItemListaBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new Fila(b);
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        ItemLista item = items.get(posicion);
        fila.b.textoTitulo.setText(item.titulo);
        fila.b.textoSubtitulo.setText(item.subtitulo);
        if (item.etiqueta != null) {
            fila.b.textoEtiqueta.setText(item.etiqueta);
            fila.b.textoEtiqueta.setVisibility(View.VISIBLE);
        } else {
            fila.b.textoEtiqueta.setVisibility(View.GONE);
        }
        fila.b.getRoot().setOnClickListener(v -> alPulsar.pulsado(item.id));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Fila extends RecyclerView.ViewHolder {
        final ItemListaBinding b;

        Fila(ItemListaBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}

package de.schnitzel.lagerapp;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProdukteAdapter extends RecyclerView.Adapter<ProdukteAdapter.ViewHolder> {

    private List<Produkte> produkteListe;

    public ProdukteAdapter(List<Produkte> lebensmittelListe) {
        this.produkteListe = lebensmittelListe;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_produkte, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Produkte item = produkteListe.get(position);

        holder.tvProduktname.setText(item.getProduktname());
        holder.tvMenge.setText("Menge: " + item.getMenge());

        try {
            // Datum formatieren (von API-Format in Display-Format)
            SimpleDateFormat apiFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat displayFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

            Date ablaufDate = apiFormat.parse(item.getAblaufdatum());
            String ablaufAnzeigen = displayFormat.format(ablaufDate);
            holder.tvAblaufdatum.setText("Ablaufdatum: " + ablaufAnzeigen);

            // Berechnung der verbleibenden Tage bis zum Ablauf
            LocalDate heute = LocalDate.now();
            LocalDate ablauf = ablaufDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            long daysBetween = ChronoUnit.DAYS.between(heute, ablauf);

            // Farbgebung des Ablaufdatums je nach Tagen zum Ablauf
            if (daysBetween < 0) {
                // Ablaufdatum ist bereits vergangen
                holder.tvAblaufdatum.setTextColor(Color.RED);
            } else if (daysBetween <= 3) {
                // Ablaufdatum in 3 Tagen oder weniger
                holder.tvAblaufdatum.setTextColor(Color.parseColor("#FFA500"));
            } else {
                // Noch nicht abgelaufen
                holder.tvAblaufdatum.setTextColor(Color.parseColor("#FF03DAC5"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            holder.tvAblaufdatum.setText("Ablauf: Unbekannt");
            holder.tvAblaufdatum.setTextColor(Color.GRAY);
        }
    }

    @Override
    public int getItemCount() {
        return produkteListe.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProduktname, tvMenge, tvAblaufdatum;

        public ViewHolder(View itemView) {
            super(itemView);
            tvProduktname = itemView.findViewById(R.id.tvProduktname);
            tvMenge = itemView.findViewById(R.id.tvMenge);
            tvAblaufdatum = itemView.findViewById(R.id.tvAblaufdatum);
        }
    }
}

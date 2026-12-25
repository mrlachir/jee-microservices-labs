package ma.banque.retrofit;

import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CompteAdapter extends RecyclerView.Adapter<CompteAdapter.Holder> {
    private final List<Compte> comptes = new ArrayList<>();
    private final Consumer<Compte> edit;
    private final Consumer<Compte> delete;

    public CompteAdapter(Consumer<Compte> edit, Consumer<Compte> delete) {
        this.edit = edit;
        this.delete = delete;
    }

    public void setComptes(List<Compte> values) {
        comptes.clear();
        if (values != null) comptes.addAll(values);
        notifyDataSetChanged();
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        LinearLayout row = new LinearLayout(parent.getContext());
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(20, 12, 20, 12);
        TextView details = new TextView(parent.getContext());
        row.addView(details);
        LinearLayout actions = new LinearLayout(parent.getContext());
        Button editButton = new Button(parent.getContext());
        editButton.setText("Modifier");
        Button deleteButton = new Button(parent.getContext());
        deleteButton.setText("Supprimer");
        actions.addView(editButton);
        actions.addView(deleteButton);
        row.addView(actions);
        return new Holder(row, details, editButton, deleteButton);
    }

    @Override
    public void onBindViewHolder(Holder holder, int position) {
        Compte compte = comptes.get(position);
        holder.details.setText("#" + compte.id + " · " + compte.type + "\nSolde : "
                + compte.solde + " · " + compte.dateCreation);
        holder.edit.setOnClickListener(view -> edit.accept(compte));
        holder.delete.setOnClickListener(view -> delete.accept(compte));
    }

    @Override
    public int getItemCount() {
        return comptes.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView details;
        final Button edit;
        final Button delete;

        Holder(LinearLayout row, TextView details, Button edit, Button delete) {
            super(row);
            this.details = details;
            this.edit = edit;
            this.delete = delete;
        }
    }
}

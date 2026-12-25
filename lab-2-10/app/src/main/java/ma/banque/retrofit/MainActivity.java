package ma.banque.retrofit;

import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private BanqueApi jsonApi;
    private XmlBanqueApi xmlApi;
    private CompteAdapter adapter;
    private Spinner format;
    private TextView status;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        jsonApi = ApiClient.json();
        xmlApi = ApiClient.xml();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        TextView title = new TextView(this);
        title.setText("Comptes bancaires");
        title.setTextSize(24);
        root.addView(title);
        format = spinner(new String[]{"JSON", "XML"});
        root.addView(format);
        Button refresh = new Button(this);
        refresh.setText("Actualiser");
        root.addView(refresh);
        Button add = new Button(this);
        add.setText("Ajouter un compte");
        root.addView(add);
        status = new TextView(this);
        root.addView(status);
        RecyclerView list = new RecyclerView(this);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CompteAdapter(this::showForm, this::confirmDelete);
        list.setAdapter(adapter);
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        refresh.setOnClickListener(view -> load());
        add.setOnClickListener(view -> showForm(null));
        format.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                load();
            }
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private Spinner spinner(String[] options) {
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> choices = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        choices.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(choices);
        return spinner;
    }

    private boolean xml() {
        return format.getSelectedItemPosition() == 1;
    }

    private void load() {
        status.setText("Chargement…");
        if (xml()) {
            send(xmlApi.all(), result -> showList(result == null ? null : result.comptes));
        } else {
            send(jsonApi.all(), this::showList);
        }
    }

    private void showList(List<Compte> comptes) {
        List<Compte> values = comptes == null ? Collections.emptyList() : comptes;
        adapter.setComptes(values);
        status.setText(values.isEmpty() ? "Aucun compte" : values.size() + " compte(s)");
    }

    private <T> void send(Call<T> call, Consumer<T> success) {
        call.enqueue(new Callback<T>() {
            @Override
            public void onResponse(Call<T> request, Response<T> response) {
                if (response.isSuccessful()) {
                    success.accept(response.body());
                } else {
                    status.setText("Erreur HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<T> request, Throwable error) {
                status.setText("Connexion ou réponse invalide : " + error.getMessage());
            }
        });
    }

    private void showForm(Compte existing) {
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(24, 8, 24, 8);
        EditText solde = new EditText(this);
        solde.setHint("Solde");
        solde.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText date = new EditText(this);
        date.setHint("Date YYYY-MM-DD");
        Spinner type = spinner(new String[]{"COURANT", "EPARGNE"});
        if (existing != null) {
            solde.setText(String.valueOf(existing.solde));
            date.setText(existing.dateCreation);
            type.setSelection(existing.type == TypeCompte.EPARGNE ? 1 : 0);
        } else {
            date.setText(LocalDate.now().toString());
        }
        fields.addView(solde);
        fields.addView(date);
        fields.addView(type);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Ajouter un compte" : "Modifier le compte")
                .setView(fields).setNegativeButton("Annuler", null).setPositiveButton("Enregistrer", null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            double amount;
            try {
                amount = Double.parseDouble(solde.getText().toString());
                if (!Double.isFinite(amount) || amount < 0) throw new NumberFormatException();
            } catch (NumberFormatException error) {
                solde.setError("Solde invalide");
                return;
            }
            String dateValue = date.getText().toString();
            try {
                LocalDate.parse(dateValue);
            } catch (DateTimeParseException error) {
                date.setError("Date invalide");
                return;
            }
            Compte compte = new Compte(amount, dateValue, TypeCompte.valueOf(type.getSelectedItem().toString()));
            dialog.dismiss();
            save(existing, compte);
        });
    }

    private void save(Compte existing, Compte compte) {
        if (xml()) {
            send(existing == null ? xmlApi.create(compte) : xmlApi.update(existing.id, compte), result -> load());
        } else {
            send(existing == null ? jsonApi.create(compte) : jsonApi.update(existing.id, compte), result -> load());
        }
    }

    private void confirmDelete(Compte compte) {
        new AlertDialog.Builder(this).setTitle("Supprimer le compte #" + compte.id + " ?")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) ->
                        send(xml() ? xmlApi.delete(compte.id) : jsonApi.delete(compte.id), result -> load()))
                .show();
    }
}

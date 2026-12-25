package ma.banque.ksoap

import android.os.Bundle
import android.text.InputType
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private val soap = BanqueSoap()
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var adapter: CompteAdapter
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        root.addView(TextView(this).apply { text = "Comptes SOAP"; textSize = 24f })
        root.addView(Button(this).apply {
            text = "Actualiser"
            setOnClickListener { load() }
        })
        root.addView(Button(this).apply {
            text = "Créer un compte"
            setOnClickListener { createDialog() }
        })
        status = TextView(this)
        root.addView(status)
        val list = RecyclerView(this)
        adapter = CompteAdapter { confirmDelete(it) }
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter
        root.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        load()
    }

    private fun load() {
        status.text = "Chargement…"
        executor.execute {
            try {
                val comptes = soap.list()
                runOnUiThread {
                    adapter.update(comptes)
                    status.text = if (comptes.isEmpty()) "Aucun compte" else "${comptes.size} compte(s)"
                }
            } catch (error: Exception) {
                runOnUiThread { status.text = "Erreur SOAP : ${error.message}" }
            }
        }
    }

    private fun createDialog() {
        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 8)
        }
        val solde = EditText(this).apply {
            hint = "Solde"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val type = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                TypeCompte.values().map { it.name })
        }
        fields.addView(solde)
        fields.addView(type)
        val dialog = AlertDialog.Builder(this).setTitle("Créer un compte").setView(fields)
            .setNegativeButton("Annuler", null).setPositiveButton("Créer", null).create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val amount = solde.text.toString().toDoubleOrNull()
            if (amount == null || !amount.isFinite() || amount < 0) {
                solde.error = "Solde invalide"
                return@setOnClickListener
            }
            val selected = TypeCompte.valueOf(type.selectedItem.toString())
            dialog.dismiss()
            mutate { soap.create(amount, selected) }
        }
    }

    private fun confirmDelete(compte: Compte) {
        AlertDialog.Builder(this).setTitle("Supprimer le compte #${compte.id} ?")
            .setNegativeButton("Annuler", null).setPositiveButton("Supprimer") { _, _ ->
                mutate { if (!soap.delete(compte.id)) error("Compte introuvable") }
            }.show()
    }

    private fun mutate(action: () -> Unit) {
        status.text = "En cours…"
        executor.execute {
            try {
                action()
                runOnUiThread { load() }
            } catch (error: Exception) {
                runOnUiThread { status.text = "Erreur SOAP : ${error.message}" }
            }
        }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}

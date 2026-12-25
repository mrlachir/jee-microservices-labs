package ma.banque.ksoap

import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CompteAdapter(private val delete: (Compte) -> Unit) : RecyclerView.Adapter<CompteAdapter.Holder>() {
    private var comptes: List<Compte> = emptyList()

    fun update(values: List<Compte>) {
        comptes = values
        notifyDataSetChanged()
    }

    class Holder(val row: LinearLayout, val details: TextView, val delete: Button) :
        RecyclerView.ViewHolder(row)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val row = LinearLayout(parent.context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 12, 20, 12)
        }
        val details = TextView(parent.context)
        val button = Button(parent.context).apply { text = "Supprimer" }
        row.addView(details)
        row.addView(button)
        return Holder(row, details, button)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val compte = comptes[position]
        holder.details.text = "#${compte.id} · ${compte.type}\nSolde : ${compte.solde} · ${compte.dateCreation}"
        holder.delete.setOnClickListener { delete(compte) }
    }

    override fun getItemCount(): Int = comptes.size
}

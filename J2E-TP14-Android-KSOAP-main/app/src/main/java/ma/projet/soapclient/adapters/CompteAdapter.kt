package ma.projet.soapclient.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ma.projet.soapclient.R
import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * RecyclerView adapter rendering one row per account.
 * A long press asks for confirmation before deleting the account.
 */
class CompteAdapter(
    private var comptes: List<Compte>,
    private val onDelete: (Compte) -> Unit
) : RecyclerView.Adapter<CompteAdapter.CompteViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)

    fun updateData(newComptes: List<Compte>) {
        comptes = newComptes
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_compte, parent, false)
        return CompteViewHolder(view)
    }

    override fun onBindViewHolder(holder: CompteViewHolder, position: Int) {
        holder.bind(comptes[position])
    }

    override fun getItemCount(): Int = comptes.size

    inner class CompteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvId: TextView = itemView.findViewById(R.id.tvId)
        private val tvSolde: TextView = itemView.findViewById(R.id.tvSolde)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvType: TextView = itemView.findViewById(R.id.tvType)

        fun bind(compte: Compte) {
            tvId.text = "#${compte.id ?: "-"}"
            tvSolde.text = String.format(Locale.FRANCE, "%.2f DH", compte.solde)
            tvDate.text = dateFormat.format(compte.dateCreation)
            tvType.text = if (compte.type == TypeCompte.COURANT) "Courant" else "Épargne"

            itemView.setOnLongClickListener {
                onDelete(compte)
                true
            }
        }
    }
}

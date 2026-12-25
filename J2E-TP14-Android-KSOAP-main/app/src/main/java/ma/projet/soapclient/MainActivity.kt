package ma.projet.soapclient

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ma.projet.soapclient.adapters.CompteAdapter
import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import ma.projet.soapclient.databinding.ActivityMainBinding
import ma.projet.soapclient.ws.Service

/**
 * Screen wiring the SOAP service to the RecyclerView.
 * Network calls run on Dispatchers.IO, never on the main thread.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: CompteAdapter
    private val service = Service()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupTypeSpinner()

        binding.btnAjouter.setOnClickListener { ajouterCompte() }

        chargerComptes()
    }

    private fun setupRecyclerView() {
        adapter = CompteAdapter(emptyList()) { compte -> confirmerSuppression(compte) }
        binding.recyclerComptes.layoutManager = LinearLayoutManager(this)
        binding.recyclerComptes.adapter = adapter
    }

    private fun setupTypeSpinner() {
        val types = listOf("Courant", "Épargne")
        binding.spinnerType.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            types
        )
    }

    private fun chargerComptes() {
        lifecycleScope.launch {
            val comptes = withContext(Dispatchers.IO) { service.getComptes() }
            afficherComptes(comptes)
            if (comptes.isEmpty()) {
                Toast.makeText(
                    this@MainActivity,
                    "Aucun compte. Vérifiez que le service SOAP tourne sur le port 8084.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun afficherComptes(comptes: List<Compte>) {
        adapter.updateData(comptes)
        binding.tvEmpty.visibility =
            if (comptes.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun ajouterCompte() {
        val solde = binding.etSolde.text.toString().toDoubleOrNull()
        if (solde == null || solde < 0) {
            Toast.makeText(this, "Saisissez un solde valide", Toast.LENGTH_SHORT).show()
            return
        }

        val type = if (binding.spinnerType.selectedItemPosition == 0) {
            TypeCompte.COURANT
        } else {
            TypeCompte.EPARGNE
        }

        lifecycleScope.launch {
            val ok = withContext(Dispatchers.IO) { service.createCompte(solde, type) }
            if (ok) {
                binding.etSolde.text?.clear()
                Toast.makeText(this@MainActivity, "Compte créé", Toast.LENGTH_SHORT).show()
                chargerComptes()
            } else {
                Toast.makeText(this@MainActivity, "Création impossible", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun confirmerSuppression(compte: Compte) {
        val id = compte.id ?: return
        AlertDialog.Builder(this)
            .setTitle("Supprimer le compte #$id ?")
            .setMessage("Cette action est définitive.")
            .setPositiveButton("Supprimer") { _, _ -> supprimerCompte(id) }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun supprimerCompte(id: Long) {
        lifecycleScope.launch {
            val ok = withContext(Dispatchers.IO) { service.deleteCompte(id) }
            if (ok) {
                Toast.makeText(this@MainActivity, "Compte supprimé", Toast.LENGTH_SHORT).show()
                chargerComptes()
            } else {
                Toast.makeText(this@MainActivity, "Suppression impossible", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

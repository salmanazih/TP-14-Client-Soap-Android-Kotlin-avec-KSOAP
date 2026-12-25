package ma.projet.soapclient.beans

import java.util.Date

/**
 * Bank account received from the SOAP service or sent to it.
 */
data class Compte(
    val id: Long? = null,
    val solde: Double = 0.0,
    val dateCreation: Date = Date(),
    val type: TypeCompte = TypeCompte.COURANT
)

package ma.projet.soapclient.ws

import android.util.Log
import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import org.ksoap2.SoapEnvelope
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * SOAP client built on ksoap2.
 *
 * <p>10.0.2.2 is the host machine as seen from the Android emulator, so the
 * Spring Boot SOAP service (TP 13) running locally is reachable.</p>
 */
class Service {

    private val NAMESPACE = "http://ws.demo.example.com/"
    private val URL = "http://10.0.2.2:8084/ws"
    private val SOAP_ACTION_BASE = "http://ws.demo.example.com/"

    private val METHOD_GET_COMPTES = "getComptes"
    private val METHOD_CREATE_COMPTE = "createCompte"
    private val METHOD_DELETE_COMPTE = "deleteCompte"

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    /**
     * Calls getComptes and maps each SoapObject to a [Compte].
     */
    fun getComptes(): List<Compte> {
        val request = SoapObject(NAMESPACE, METHOD_GET_COMPTES)
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }
        val transport = HttpTransportSE(URL)
        val comptes = mutableListOf<Compte>()

        try {
            transport.call(SOAP_ACTION_BASE + METHOD_GET_COMPTES, envelope)
            val response = envelope.bodyIn
            when (response) {
                is SoapObject -> {
                    // A single account may come back as one object instead of a list
                    val items = if (response.propertyCount > 0 &&
                        response.getProperty(0) is SoapObject
                    ) {
                        (0 until response.propertyCount).map { response.getProperty(it) as SoapObject }
                    } else {
                        listOf(response)
                    }
                    items.forEach { soapCompte ->
                        val rawDate = soapCompte.getPropertySafelyAsString("dateCreation")
                        comptes.add(
                            Compte(
                                id = soapCompte.getPropertySafelyAsString("id")?.toLongOrNull(),
                                solde = soapCompte.getPropertySafelyAsString("solde")?.toDoubleOrNull() ?: 0.0,
                                dateCreation = parseDate(rawDate),
                                type = runCatching {
                                    TypeCompte.valueOf(
                                        soapCompte.getPropertySafelyAsString("type").uppercase(Locale.US)
                                    )
                                }.getOrDefault(TypeCompte.COURANT)
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "getComptes failed", e)
        }

        return comptes
    }

    /**
     * Calls createCompte.
     * @param solde initial balance
     * @param type COURANT or EPARGNE
     */
    fun createCompte(solde: Double, type: TypeCompte): Boolean {
        val request = SoapObject(NAMESPACE, METHOD_CREATE_COMPTE).apply {
            addProperty("solde", solde)
            addProperty("type", type.name)
        }
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }
        val transport = HttpTransportSE(URL)

        return try {
            transport.call(SOAP_ACTION_BASE + METHOD_CREATE_COMPTE, envelope)
            true
        } catch (e: Exception) {
            Log.e(TAG, "createCompte failed", e)
            false
        }
    }

    /**
     * Calls deleteCompte.
     * @param id identifier of the account to remove
     */
    fun deleteCompte(id: Long): Boolean {
        val request = SoapObject(NAMESPACE, METHOD_DELETE_COMPTE).apply {
            addProperty("id", id)
        }
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }
        val transport = HttpTransportSE(URL)

        return try {
            transport.call(SOAP_ACTION_BASE + METHOD_DELETE_COMPTE, envelope)
            true
        } catch (e: Exception) {
            Log.e(TAG, "deleteCompte failed", e)
            false
        }
    }

    private fun parseDate(value: String?): Date =
        if (value.isNullOrBlank()) Date() else runCatching { dateFormat.parse(value) ?: Date() }
            .getOrDefault(Date())

    companion object {
        private const val TAG = "SoapService"
    }
}

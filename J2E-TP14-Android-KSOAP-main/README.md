
cd ../J2E-TP13-SOAP-SpringBoot
mvn spring-boot:run      # http://localhost:8084/ws?wsdl
```

Depuis l'émulateur Android, la machine hôte est joignable sur **10.0.2.2**, d'où l'URL :

```kotlin
private val URL = "http://10.0.2.2:8084/ws"
private val NAMESPACE = "http://ws.demo.example.com/"
```

## Lancer

```bash
# Ouvrir le dossier dans Android Studio puis
./gradlew installDebug
```

Ou en ligne de commande avec le SDK Android configuré (`local.properties` avec `sdk.dir`).

## Structure

```
app/src/main/java/ma/projet/soapclient/
├── beans/
│   ├── Compte.kt          data class id / solde / dateCreation / type
│   └── TypeCompte.kt      enum COURANT, EPARGNE
├── ws/
│   └── Service.kt         client ksoap2 : getComptes, createCompte, deleteCompte
├── adapters/
│   └── CompteAdapter.kt   RecyclerView adapter (appui long = suppression)
├── MainActivity.kt        écran : formulaire + liste + confirmation
└── res/layout/
    ├── activity_main.xml
    └── item_compte.xml
```

## Fonctionnement ksoap2

Chaque appel suit la même séquence :

```kotlin
val request = SoapObject(NAMESPACE, METHOD_GET_COMPTES)
val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
    dotNet = false
    setOutputSoapObject(request)
}
val transport = HttpTransportSE(URL)
transport.call("http://ws.demo.example.com/getComptes", envelope)
val response = envelope.bodyIn as SoapObject
```

| Méthode | Requête | Réponse |
|---|---|---|
| `getComptes()` | `getComptes` sans argument | liste de `SoapObject` → `List<Compte>` |
| `createCompte(solde, type)` | `solde` + `type` | booléen |
| `deleteCompte(id)` | `id` | booléen |

Les appels réseau tournent sur `Dispatchers.IO` : jamais sur le thread principal.

## Écran

- **Champ solde** + **spinner Courant/Épargne** + bouton **Ajouter**
- **Liste** (RecyclerView) : id, solde formaté en DH, date `dd/MM/yyyy`, type
- **Appui long** sur une ligne → boîte de dialogue de confirmation → suppression SOAP puis rechargement



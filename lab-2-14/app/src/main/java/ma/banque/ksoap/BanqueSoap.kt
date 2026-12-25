package ma.banque.ksoap

import org.ksoap2.SoapEnvelope
import org.ksoap2.serialization.PropertyInfo
import org.ksoap2.serialization.Marshal
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlSerializer

private object DoubleMarshal : Marshal {
    override fun readInstance(parser: XmlPullParser, namespace: String?, name: String?, info: PropertyInfo?): Any =
        parser.nextText().toDouble()

    override fun writeInstance(serializer: XmlSerializer, instance: Any) {
        serializer.text(instance.toString())
    }

    override fun register(envelope: SoapSerializationEnvelope) {
        envelope.addMapping("http://www.w3.org/2001/XMLSchema", "double", Double::class.javaObjectType, this)
    }
}

class BanqueSoap {
    private val namespace = "http://ws.soapAcount/"
    private val url = "http://10.0.2.2:8082/services/ws"

    private fun call(operation: String, parameters: Map<String, Any> = emptyMap()): Any? {
        val request = SoapObject(namespace, operation)
        for ((name, value) in parameters) {
            val property = PropertyInfo().apply {
                this.name = name
                this.value = value
                type = when (value) {
                    is Double -> Double::class.javaObjectType
                    is Long -> PropertyInfo.LONG_CLASS
                    else -> PropertyInfo.STRING_CLASS
                }
            }
            request.addProperty(property)
        }
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            DoubleMarshal.register(this)
            setOutputSoapObject(request)
            dotNet = false
        }
        val transport = HttpTransportSE(url, 10000)
        transport.call("", envelope)
        return envelope.response
    }

    fun list(): List<Compte> {
        val response = call("getComptes") ?: return emptyList()
        if (response is List<*>) {
            return response.mapNotNull { (it as? SoapObject)?.let(::parseCompte) }
        }
        if (response !is SoapObject) error("Réponse SOAP invalide")
        if (response.hasProperty("id")) return listOf(parseCompte(response))
        return (0 until response.propertyCount).mapNotNull { index ->
            (response.getProperty(index) as? SoapObject)?.let { parseCompte(it) }
        }
    }

    fun create(solde: Double, type: TypeCompte) {
        call("createCompte", mapOf("solde" to solde, "type" to type.name))
    }

    fun delete(id: Long): Boolean = call("deleteCompte", mapOf("id" to id)).toString().toBooleanStrict()

    private fun parseCompte(value: SoapObject): Compte = Compte(
        value.getProperty("id").toString().toLong(),
        value.getProperty("solde").toString().toDouble(),
        value.getProperty("dateCreation").toString(),
        TypeCompte.valueOf(value.getProperty("type").toString())
    )
}

package ma.banque.ksoap

enum class TypeCompte { COURANT, EPARGNE }

data class Compte(val id: Long, val solde: Double, val dateCreation: String, val type: TypeCompte)

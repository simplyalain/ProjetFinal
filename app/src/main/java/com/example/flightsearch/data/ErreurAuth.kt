
package com.example.flightsearch.data

/** Les erreurs possibles à la connexion et à l'inscription. */
enum class ErreurAuth {
    CHAMPS_VIDES,
    NOM_VIDE,
    COURRIEL_INVALIDE,
    MOT_DE_PASSE_COURT,
    MOT_DE_PASSE_DIFFERENT,
    COURRIEL_DEJA_UTILISE,
    IDENTIFIANTS_INCORRECTS,
    INCONNUE
}

/** Transforme une erreur en message affichable à l'écran. */
fun ErreurAuth.message(): String {
    return when (this) {
        ErreurAuth.CHAMPS_VIDES ->
            "Veuillez remplir tous les champs."

        ErreurAuth.NOM_VIDE ->
            "Veuillez saisir votre nom."

        ErreurAuth.COURRIEL_INVALIDE ->
            "L'adresse courriel est invalide."

        ErreurAuth.MOT_DE_PASSE_COURT ->
            "Le mot de passe est trop court."

        ErreurAuth.MOT_DE_PASSE_DIFFERENT ->
            "Les mots de passe ne correspondent pas."

        ErreurAuth.COURRIEL_DEJA_UTILISE ->
            "Cette adresse courriel est déjà utilisée."

        ErreurAuth.IDENTIFIANTS_INCORRECTS ->
            "Courriel ou mot de passe incorrect."

        ErreurAuth.INCONNUE ->
            "Une erreur inattendue est survenue."
    }
}

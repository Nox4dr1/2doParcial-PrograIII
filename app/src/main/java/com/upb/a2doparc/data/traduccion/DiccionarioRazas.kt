package com.upb.a2doparc.data.traduccion

/**
 * Correcciones para nombres de razas y subrazas de Dog CEO.
 *
 * ML Kit traduce palabra por palabra y sin contexto, así que con nombres de perros a veces se equivoca:
 * "boxer" → "boxeador", "toy" → "juguete", "border" → "frontera", "chow" → "comida"…
 * Estas palabras se buscan **primero** aquí; si no están, se traducen con ML Kit.
 * Varias se dejan igual a propósito, porque en español la raza se conoce por su nombre en inglés.
 */
object DiccionarioRazas {

    private val correcciones = mapOf(
        // Razas (la palabra principal)
        "boxer" to "bóxer",
        "chow" to "chow chow",
        "pug" to "carlino",
        "pointer" to "pointer",
        "setter" to "setter",
        "retriever" to "retriever",
        "spaniel" to "spaniel",
        "springer" to "springer",
        "terrier" to "terrier",
        "collie" to "collie",
        "corgi" to "corgi",
        "husky" to "husky",
        "mix" to "mestizo",
        "hound" to "sabueso",
        "sheepdog" to "perro pastor",
        "waterdog" to "perro de agua",
        "cattledog" to "boyero",
        "mountain" to "boyero",
        "dane" to "danés",
        "frise" to "frisé",
        "bullterrier" to "bull terrier",
        "pitbull" to "pitbull",
        "germanshepherd" to "pastor alemán",
        "stbernard" to "san bernardo",
        "mexicanhairless" to "xoloitzcuintle",
        "shihtzu" to "shih tzu",
        "sharpei" to "shar pei",
        "cotondetulear" to "cotón de tuléar",
        "lhasa" to "lhasa apso",
        "papillon" to "papillón",
        "wolfhound" to "lobero",
        "deerhound" to "deerhound",
        "elkhound" to "elkhound",
        "otterhound" to "otterhound",
        "coonhound" to "coonhound",
        "redbone" to "redbone",
        "bluetick" to "bluetick",
        "kelpie" to "kelpie",
        "puggle" to "puggle",
        "labradoodle" to "labradoodle",
        "cavapoo" to "cavapoo",
        "cockapoo" to "cockapoo",
        "malamute" to "malamute",
        "schipperke" to "schipperke",
        "keeshond" to "keeshond",
        "leonberg" to "leonberger",
        "pembroke" to "pembroke",
        "clumber" to "clumber",
        "segugio" to "segugio",
        "pyrenees" to "pirineo",
        "ridgeback" to "ridgeback",
        // Subrazas
        "toy" to "toy",
        "medium" to "mediano",
        "standard" to "estándar",
        "border" to "border",
        "fox" to "fox",
        "walker" to "walker",
        "plott" to "plott",
        "blood" to "San Huberto",
        "great" to "gran",
        "bull" to "bull",
        "golden" to "golden",
        "cocker" to "cocker",
        "russell" to "russell",
        "curly" to "de pelo rizado",
        "flatcoated" to "de pelo liso",
        "germanlonghair" to "alemán de pelo largo",
        "kerryblue" to "kerry blue",
        "westhighland" to "west highland",
        "chesapeake" to "chesapeake",
        "cardigan" to "cardigan",
        "bichon" to "bichón",
        "bernese" to "de Berna",
        "ibizan" to "ibicenco",
        "blenheim" to "blenheim",
        "brittany" to "bretón",
        "basset" to "basset",
        "wheaten" to "wheaten",
        "dandie" to "dandie dinmont"
    )

    /** Devuelve la traducción corregida de [palabra], o `null` si hay que traducirla con ML Kit. */
    fun buscar(palabra: String): String? = correcciones[palabra.lowercase()]
}

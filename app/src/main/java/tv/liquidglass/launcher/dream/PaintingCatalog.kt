package tv.liquidglass.launcher.dream

data class Painting(val title: String, val artist: String, val url: String)

object PaintingCatalog {
    val all = listOf(
        Painting("La Gioconda", "Leonardo da Vinci", "https://commons.wikimedia.org/wiki/Special:FilePath/Mona_Lisa%2C_by_Leonardo_da_Vinci%2C_from_C2RMF_retouched.jpg?width=2400"),
        Painting("La noche estrellada", "Vincent van Gogh", "https://commons.wikimedia.org/wiki/Special:FilePath/Van_Gogh_-_Starry_Night_-_Google_Art_Project.jpg?width=2400"),
        Painting("La joven de la perla", "Johannes Vermeer", "https://commons.wikimedia.org/wiki/Special:FilePath/Meisje_met_de_parel.jpg?width=2000"),
        Painting("El caminante sobre el mar de nubes", "Caspar David Friedrich", "https://commons.wikimedia.org/wiki/Special:FilePath/Caspar_David_Friedrich_-_Wanderer_above_the_Sea_of_Fog.jpg?width=2400")
    )
}

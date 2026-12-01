package io.github.sebasgl1.sintonia

/** Paquete de cartas que se puede escoger antes de jugar. */
data class Pack(val id: String, val name: String, val emoji: String, val adults: Boolean = false)

/** Cartas del juego: dos extremos opuestos, agrupadas en paquetes. */
object Cartas {
    /** Id del paquete de cartas que crea el grupo. */
    const val MIAS = "mias"

    val packs = listOf(
        Pack("clasicas", "Clásicas", "🎯"),
        Pack("parche", "Colombia y el parche", "🇨🇴"),
        Pack("comida", "Comida y bebida", "🍽️"),
        Pack("entretenimiento", "Cine, música y deporte", "🎬"),
        Pack("vida", "Vida diaria", "🏙️"),
        Pack("navidad", "Navidad y fin de año", "🎄"),
        Pack("picante", "Picante", "🌶️", adults = true),
    )

    private val bloques = mapOf(
        "clasicas" to """
            Frío|Caliente
            Barato|Caro
            Feo|Bonito
            Aburrido|Divertido
            Inútil|Útil
            Fácil|Difícil
            Sano|Dañino
            Silencioso|Ruidoso
            Pequeño|Grande
            Lento|Rápido
            Seguro|Peligroso
            Suave|Áspero
            Triste|Feliz
            Viejo|Nuevo
            Pasado de moda|De moda
            Raro|Común
            Malo|Bueno
            Débil|Fuerte
            Liviano|Pesado
            Limpio|Sucio
            Corto|Largo
            Oscuro|Brillante
            Simple|Complicado
            Tranquilo|Estresante
            Natural|Artificial
            Olvidable|Inolvidable
            Sobrevalorado|Subvalorado
            Mal invento|Gran invento
            Infancia|Adultez
            Fácil de pronunciar|Difícil de pronunciar
            Huele feo|Huele rico
            Inofensivo|Mortal
            Mal talento|Gran talento
            Habilidad inútil|Habilidad útil
            Cosa de perro|Cosa de gato
            Mejor solo|Mejor acompañado
            Para el día|Para la noche
            Invierno|Verano
            Hecho a mano|Hecho en fábrica
            Peor nombre para un perro|Mejor nombre para un perro
            Peor época del año|Mejor época del año
            Peor día de la semana|Mejor día de la semana
            Peor olor|Mejor olor
            Peor ruido|Mejor ruido
            Normal|Extraño
            Ilegal|Legal
            Tierno|Aterrador
            Calmado|Intenso
            Fácil de dibujar|Difícil de dibujar
            Fácil de deletrear|Difícil de deletrear
            Fácil de aprender|Difícil de aprender
            Fácil de olvidar|Difícil de olvidar
            Fácil de encontrar|Difícil de encontrar
            Dura un segundo|Dura para siempre
            Se arregla con cinta|No tiene arreglo
            Pasa desapercibido|Llama la atención
            Pecado leve|Pecado mortal
            Cosa de niños|Cosa de adultos
            Mal consejo|Buen consejo
            Mala idea|Gran idea
            Rural|Urbano
            Se rompe fácil|Indestructible
            Misterioso|Obvio
            Inocente|Sospechoso
            Elegante|Ordinario
            Lujo|Necesidad
            Animal feo|Animal bonito
            Animal tierno|Animal peligroso
            Animal inútil|Animal útil
            Planta fácil de cuidar|Planta difícil de cuidar
            Fantasía|Realidad
            Ciencia|Magia
            Textura asquerosa|Textura agradable
            Cosa que da miedo de niño|Cosa que da miedo de adulto
            Fobia normal|Fobia rara
            Sueño normal|Sueño rarísimo
            Dato inútil|Dato que salva vidas
            Superstición tonta|Superstición que sí funciona
            Tiene sentido|No tiene sentido
            Se hereda|Se aprende
            Delito menor|Delito grave
            Mito|Hecho
        """,
        "parche" to """
            Plan de viernes aburrido|Plan de viernes épico
            Mal regalo|Buen regalo
            Barrio tranquilo|Barrio con mucha rumba
            Lo menos colombiano|Lo más colombiano
            Lo menos paisa|Lo más paisa
            Lo menos rolo|Lo más rolo
            Lo menos costeño|Lo más costeño
            Peor lugar para una primera cita|Mejor lugar para una primera cita
            Peor excusa para llegar tarde|Mejor excusa para llegar tarde
            Peor regalo de navidad|Mejor regalo de navidad
            Peor plan de domingo|Mejor plan de domingo
            Mentira piadosa|Mentira grave
            Insulto suave|Insulto fuerte
            Talento de fiesta malo|Talento de fiesta bueno
            Se compra en la tienda de barrio|Se compra en el centro comercial
            Persona aburrida en una fiesta|El alma de la fiesta
            Mal vecino|Buen vecino
            Música de tienda de barrio|Música de discoteca
            Frase de mamá|Frase de papá
            Tradición navideña aburrida|Tradición navideña épica
            Pregunta incómoda leve|Pregunta muy incómoda
            Tema para hablar con el taxista|Tema prohibido en la familia
            Chisme irrelevante|Chisme del año
            Cumplido flojo|Cumplido increíble
            Sabe a hospital|Sabe a fiesta
            Bueno para la resaca|Empeora la resaca
            Bebida de abuela|Bebida de rumba
            Plan para dormir temprano|Plan para trasnochar
            Normal en Colombia|Raro en Colombia
            Algo que haces en el bus|Algo que nunca harías en el bus
            Plan con la familia|Plan con el parche
            Llegó temprano|Llegó a la hora colombiana
            Grupo de WhatsApp muerto|Grupo de WhatsApp intenso
            Lo menos caleño|Lo más caleño
            Lo menos santandereano|Lo más santandereano
            Novena aburrida|Novena épica
            Paseo de olla tranquilo|Paseo de olla legendario
            Apodo normal|Apodo que nadie entiende
            Regalo de amigo secreto malo|Regalo de amigo secreto épico
            Excusa para no ir creíble|Excusa para no ir increíble
        """,
        "comida" to """
            Dulce|Salado
            Comida económica|Comida de lujo
            Amargo|Dulce
            Peor bocadillo|Mejor bocadillo
            Peor sabor de helado|Mejor sabor de helado
            Peor ingrediente de pizza|Mejor ingrediente de pizza
            Peor fruta|Mejor fruta
            Peor bebida|Mejor bebida
            Peor desayuno|Mejor desayuno
            Fácil de cocinar|Difícil de cocinar
            Mejor caliente|Mejor frío
            Mejor crudo|Mejor cocinado
            Comida rápida|Comida gourmet
            Se come con la mano|Se come con cubiertos
            Sabe mal|Sabe delicioso
            Postre liviano|Postre pesado
            Picante suave|Picante extremo
            Comida de paseo|Comida de restaurante
            Almuerzo corriente|Almuerzo de domingo
            Fruta para jugo|Fruta para comer entera
            Arepa mala|Arepa perfecta
            Mejor con queso|Arruinado con queso
            Mejor con aguacate|Arruinado con aguacate
            Sopa de diario|Sopa de domingo
            Se come en la playa|Se come en la montaña
            Antojo dulce|Antojo salado
            Comida de la abuela|Comida de restaurante caro
            Fritanga mala|Fritanga perfecta
            Tinto aguado|Tinto cargado
            Mejor al desayuno|Mejor a medianoche
            Empanada mala|Empanada perfecta
            Fácil de compartir|Imposible de compartir
            Se toma frío|Se toma caliente
            Comida de estadio|Comida de matrimonio
        """,
        "entretenimiento" to """
            Película para dormirse|Película para no parpadear
            Peor deporte para ver|Mejor deporte para ver
            Peor superpoder|Mejor superpoder
            Peor villano|Mejor villano
            Peor canción para bailar|Mejor canción para bailar
            Peor emoji|Mejor emoji
            Peor app|Mejor app
            Peor programa de TV|Mejor programa de TV
            Película para llorar|Película para reír
            Hobby barato|Hobby caro
            Hobby relajante|Hobby emocionante
            Deporte fácil|Deporte difícil
            Deporte seguro|Deporte peligroso
            Mal personaje de película|Buen personaje de película
            Héroe|Villano
            Reguetón viejo|Reguetón nuevo
            Música para estudiar|Música para rumbear
            Canción triste|Canción alegre
            Instrumento fácil|Instrumento difícil
            Cantante aburrido|Cantante emocionante
            Juego de mesa fácil|Juego de mesa difícil
            Videojuego relajado|Videojuego estresante
            Película mala|Obra maestra
            Serie para maratonear|Serie que se abandona
            Sobreviviría un apocalipsis zombi|No duraría ni un día
            Gol feo|Golazo
            Partido aburrido|Partido de infarto
            Jugador del montón|Leyenda
            Celebración de gol aburrida|Celebración épica
            Final predecible|Final inesperado
            Canción para la ducha|Canción para el karaoke
            Meme viejo|Meme del momento
            Película para ver en familia|Película para ver solo
            Novela aburrida|Novela de la que todos hablan
            Concierto malo|Concierto inolvidable
        """,
        "vida" to """
            Mascota fácil|Mascota difícil
            Se dice en la casa|Se dice en la oficina
            Cosa de abuelos|Cosa de jóvenes
            Peor profesión|Mejor profesión
            Peor transporte|Mejor transporte
            Peor trabajo de verano|Mejor trabajo de verano
            Peor manera de despertarse|Mejor manera de despertarse
            Mal hábito|Buen hábito
            Habilidad que no impresiona|Habilidad que impresiona
            Humilde|Creído
            Tacaño|Generoso
            Ordenado|Desordenado
            Puntual|Impuntual
            Introvertido|Extrovertido
            Optimista|Pesimista
            Torpe|Ágil
            Ingenuo|Desconfiado
            Serio|Chistoso
            Fácil de perdonar|Difícil de perdonar
            Sin chiste|Muy chistoso
            Mejor en grupo|Mejor en pareja
            Ropa de casa|Ropa de gala
            Accesorio feo|Accesorio elegante
            Inversión mala|Inversión buena
            Mal jefe|Buen jefe
            Mal compañero de viaje|Buen compañero de viaje
            Mala primera impresión|Buena primera impresión
            Clima feo|Clima perfecto
            Ciudad aburrida|Ciudad emocionante
            Destino barato|Destino caro
            Vacaciones de playa|Vacaciones de montaña
            Tecnología vieja|Tecnología del futuro
            Romántico|Nada romántico
            Plan de pareja aburrido|Plan de pareja perfecto
            Señal sutil de que te gusta alguien|Señal obvia de que te gusta alguien
            Talento escondido raro|Talento escondido útil
            Algo que se hace con prisa|Algo que se hace con calma
            Es un trabajo|Es un placer
            Madrugar|Trasnochar
            Productivo|Vago
            Cosa de influencer|Cosa de persona normal
            Mala foto de perfil|Foto de perfil perfecta
            Mensaje para dejar en visto|Mensaje para responder ya
            Notificación molesta|Notificación emocionante
            Contraseña débil|Contraseña segura
            Marca barata|Marca de lujo
            Carro de abuelo|Carro de lujo
            Medio de transporte lento|Medio de transporte rápido
            Viaje corto|Viaje eterno
            Fila corta|Fila infinita
            Trámite fácil|Trámite imposible
            Se arregla hablando|Se arregla con abogado
        """,
        "navidad" to """
            Novena aburrida|Novena con todo el despliegue
            Buñuelo crudo|Buñuelo perfecto
            Natilla aguada|Natilla que se para sola
            Aguinaldo barato|Aguinaldo soñado
            Pesebre sencillo|Pesebre de concurso
            Alumbrado normal|Alumbrado que se ve desde el espacio
            Regalo de última hora|Regalo planeado desde junio
            Tío callado en la cena|Tío que no para de hablar
            Villancico que nadie se sabe|Villancico que todos gritan
            Cena de 24 sencilla|Cena de 24 para un batallón
            Abrazo de año nuevo rápido|Abrazo de año nuevo eterno
            Propósito fácil de cumplir|Propósito imposible
            Agüero que no sirve|Agüero que sí funciona
            Maleta para darle la vuelta a la cuadra|Maleta para viajar de verdad
            Uvas a las doce: fácil|Uvas a las doce: misión imposible
            31 tranquilo en casa|31 de rumba hasta el amanecer
            Pólvora mansita|Pólvora peligrosa
            Prima bien gastada|Prima que se esfumó
            Amigo secreto aburrido|Amigo secreto épico
            Vacaciones en casa|Vacaciones soñadas
            Ropa de estreno sencilla|Ropa de estreno espectacular
            Árbol minimalista|Árbol con mil adornos
            Hojaldra seca|Hojaldra deliciosa
            Ajiaco de diciembre normal|Ajiaco de diciembre legendario
            Familia pequeña en navidad|Familia de 40 personas
            Juego de aguinaldo fácil|Juego de aguinaldo imposible
            Película navideña mala|Clásico navideño
            Decoración para el 1 de diciembre|Decoración desde octubre
            Muñeco de año viejo feo|Muñeco de año viejo de concurso
            Mensaje de feliz año copiado|Mensaje de feliz año sentido
            Guayabo del 1 de enero leve|Guayabo del 1 de enero mortal
            Regalo útil|Regalo que nadie va a usar
            Cuento de navidad tierno|Cuento de navidad que da miedo
            Calma en el centro comercial|Centro comercial el 23 de diciembre
            Cenar a las 8|Cenar a las 12
            Sentimental en navidad|Grinch total
        """,
        "picante" to """
            Inocente|Pervertido
            Coqueteo sutil|Coqueteo descarado
            Beso de pico|Beso apasionado
            Primera cita normal|Primera cita intensa
            Mala excusa para no salir|Excusa perfecta para no salir
            Chisme de oficina leve|Escándalo de oficina
            Ex que se olvida|Ex inolvidable
            Mensaje a las 2 a.m. inocente|Mensaje a las 2 a.m. peligroso
            Rumba tranquila|Rumba descontrolada
            Guayabo leve|Guayabo mortal
            Pena ajena leve|Pena ajena total
            Secreto que se cuenta|Secreto que te llevas a la tumba
            Infidelidad perdonable|Infidelidad imperdonable
            Foto que se puede mostrar|Foto que nadie debe ver
            Búsqueda de Google normal|Búsqueda de Google comprometedora
            Mentira para ligar inocente|Mentira para ligar grave
            Atrevido|Tímido
            Sexy|Nada sexy
            Romance de novela|Romance de la vida real
            Celos normales|Celos tóxicos
            Red flag leve|Red flag gigante
            Green flag pequeña|Green flag enorme
            Despecho leve|Despecho de cantina
            Tusa corta|Tusa eterna
            Plan de soltero aburrido|Plan de soltero legendario
        """,
    )

    val todas: List<Card> = bloques.flatMap { (pack, block) ->
        block.lines().map { it.trim() }.filter { it.contains('|') }.map { val (l, r) = it.split('|'); Card(l.trim(), r.trim(), pack) }
    }

    fun count(pack: String) = todas.count { it.pack == pack }

    /** Paquetes que salen por defecto (todos menos el picante). */
    val defaultPacks: Set<String> = packs.filter { !it.adults }.map { it.id }.toSet() + MIAS
}

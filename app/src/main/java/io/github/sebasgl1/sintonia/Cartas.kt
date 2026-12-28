package io.github.sebasgl1.sintonia

/** Paquete de cartas que se puede escoger antes de jugar. */
data class Pack(val id: String, val name: String, val emoji: String, val adults: Boolean = false)

/**
 * Cartas del juego: dos extremos opuestos, agrupadas en paquetes.
 * Los extremos son de gusto o percepción ("Maluco ↔ Delicioso"), no de datos con respuesta correcta ("Barato ↔ Caro").
 */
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
            Nada grave|Gravísimo
            Feo|Bonito
            Aburrido|Divertido
            Me da pereza|Me emociona
            Me da igual|Me obsesiona
            Lo odio|Lo amo
            No me da miedo|Me da pánico
            No me da asco|Me da náuseas
            No me estresa|Me saca canas
            No me molesta|Me saca la piedra
            No me da pena|Me quiero enterrar vivo
            No me da risa|Me orino de la risa
            No me da ternura|Me derrite
            No me da nostalgia|Me hace llorar de nostalgia
            No me da curiosidad|Necesito saberlo ya
            No me da envidia|Me muero de la envidia
            No me impresiona|Me deja boquiabierto
            No me relaja|Me deja como nuevo
            No me duele|Me parte el alma
            No me hace falta|No vivo sin eso
            No me tienta|No me puedo resistir
            Le huyo|Lo busco
            Lo haría gratis|Ni por mil millones
            Lo olvido en un minuto|Lo recuerdo toda la vida
            Lo perdono fácil|No lo perdono jamás
            Me quita energía|Me carga las pilas
            Me baja el ánimo|Me alegra el día
            Me parece ridículo|Me parece admirable
            Me parece normal|Me parece rarísimo
            Me parece de mal gusto|Me parece elegantísimo
            Me parece una bobada|Me parece importantísimo
            Me parece exagerado|Me parece poquito
            Me parece sospechoso|Me da toda la confianza
            Me parece inmaduro|Me parece muy adulto
            Me parece un castigo|Me parece un premio
            Pérdida de tiempo|Tiempo bien invertido
            Pérdida de plata|Vale cada peso
            Sobrevalorado|Subvalorado
            Mal invento|Gran invento
            Mala idea|Gran idea
            Mal consejo|Buen consejo
            Superpoder inútil|Superpoder soñado
            Talento que me da igual|Talento que envidio
            Habilidad inútil|Habilidad que quisiera tener
            Olor maluco|Olor delicioso
            Ruido que me relaja|Ruido que me desespera
            Textura asquerosa|Textura deliciosa
            Color horrible|Color hermoso
            Palabra fea|Palabra bonita
            Animal que me da asco|Animal que abrazaría
            Animal feo|Animal hermoso
            Peor mascota|Mejor mascota
            Peor nombre para un perro|Mejor nombre para un perro
            Peor nombre para un hijo|Mejor nombre para un hijo
            Peor época del año|Mejor época del año
            Peor día de la semana|Mejor día de la semana
            Peor manera de pasar una hora|Mejor manera de pasar una hora
            Pecado que no cuenta|Pecado imperdonable
            Superstición tonta|Superstición que sí respeto
            Miedo tonto|Miedo totalmente válido
            Moda horrible|Moda que ojalá vuelva
            Mejor solo|Mejor acompañado
            No lo creo ni loco|Lo creo totalmente
            Me siento viejo|Me siento niño
        """,
        "parche" to """
            Plan de viernes aburrido|Plan de viernes épico
            Plan de domingo maluco|Plan de domingo perfecto
            Plan al que digo que no|Plan al que llego de primero
            Mal regalo|Regalo soñado
            Poco colombiano|Lo más colombiano que hay
            Nada paisa|Demasiado paisa
            Nada rolo|Demasiado rolo
            Nada costeño|Demasiado costeño
            Nada caleño|Demasiado caleño
            Nada santandereano|Demasiado santandereano
            Nada ñero|Demasiado ñero
            Nada gomelo|Demasiado gomelo
            Nada boleta|Boletísima
            Peor lugar para una primera cita|Mejor lugar para una primera cita
            Excusa que nadie cree|Excusa que le creo a cualquiera
            Mentira que perdono|Mentira que no perdono
            Insulto que me da risa|Insulto que me duele
            Talento de fiesta que da pena|Talento de fiesta que admiro
            Música para apagar el parlante|Música para subirle al parlante
            Mal vecino|Vecino soñado
            Pregunta que respondo tranquilo|Pregunta que me incomoda
            Tema que me aburre|Tema del que hablo horas
            Tema para la cena familiar|Tema que arma pelea en la familia
            Chisme que me da igual|Chisme que necesito ya
            Cumplido que me da igual|Cumplido que me alegra la semana
            Frase de mamá que ignoro|Frase de mamá con toda la razón
            Consejo de tía que ignoro|Consejo de tía que sigo
            No me da pena en el bus|Qué pena que me vean en el bus
            Grupo de WhatsApp que silencio|Grupo de WhatsApp que leo completo
            Paseo de olla maluco|Paseo de olla soñado
            Apodo cruel|Apodo cariñoso
            Invitado que cae mal|Invitado que no puede faltar
            Costumbre colombiana que quitaría|Costumbre colombiana que defiendo
            Dicho que no soporto|Dicho que uso todo el día
            No presto eso|Lo presto sin pensarlo
            No me metería al sancocho por eso|Me peleo con el parche por eso
            Se lo cuento a todo el mundo|Solo se lo cuento a mi mejor amigo
            Nada grave en una familia|Gravísimo en una familia
            Tradición que me da pereza|Tradición que espero todo el año
            Se me olvida invitarlo|Sin eso no hay fiesta
        """,
        "comida" to """
            Maluco|Delicioso
            Nada empalagoso|Demasiado empalagoso
            No me pica|Me hace llorar del picante
            Me deja con hambre|Me deja para la siesta
            No me antoja|Lo quiero ya
            Me lo como por educación|Repito tres veces
            Se ve horrible|Se ve provocativo
            Huele maluco|Huele delicioso
            Textura rara|Textura perfecta
            Le falta sal|Está saladísimo
            Muy simple para mi gusto|Demasiados sabores juntos
            Me da culpa comerlo|Me lo como sin remordimiento
            Peor sabor de helado|Mejor sabor de helado
            Peor ingrediente de pizza|Mejor ingrediente de pizza
            Peor relleno de empanada|Mejor relleno de empanada
            Peor cosa para ponerle a una arepa|Mejor cosa para ponerle a una arepa
            Peor fruta|Mejor fruta
            Peor verdura|Mejor verdura
            Peor jugo|Mejor jugo
            Peor bebida|Mejor bebida
            Peor desayuno|Mejor desayuno
            Peor sopa|Mejor sopa
            Peor mecato|Mejor mecato
            Peor salsa|Mejor salsa
            Peor comida para una cita|Mejor comida para una cita
            Peor comida para el guayabo|Mejor comida para el guayabo
            Peor comida de avión o paseo|Mejor comida de avión o paseo
            Queda peor con queso|Queda mejor con queso
            Queda peor con aguacate|Queda mejor con aguacate
            No pagaría por eso|Pagaría lo que fuera por eso
            Comida que no comparto|Comida que comparto feliz
            Combinación asquerosa|Combinación ganadora
            Lo comería una vez en la vida|Lo comería todos los días
            No sabe a casa de la abuela|Sabe a casa de la abuela
        """,
        "entretenimiento" to """
            Película para dormirse|Película para no parpadear
            Película que me aburre|Película que me sé de memoria
            Película que no me mueve|Película que me hace llorar
            Película sobrevalorada|Película subvalorada
            Peor deporte para ver|Mejor deporte para ver
            Peor deporte para practicar|Mejor deporte para practicar
            Peor superpoder|Mejor superpoder
            Villano que odio|Villano al que apoyo
            Héroe que me cae mal|Héroe que quisiera ser
            Personaje que no soporto|Personaje que adoro
            Personaje mal amigo|Personaje que invitaría a mi casa
            Canción que salto|Canción que repito
            Canción que no me hace bailar|Canción que me saca a bailar
            Canción que me da igual|Canción que me parte el alma
            Canción que me da pena que me guste|Canción que canto con orgullo
            Peor canción para un karaoke|Mejor canción para un karaoke
            Género musical que no soporto|Género musical que amo
            Cantante que me aburre|Cantante al que iría a ver ya
            Instrumento que suena maluco|Instrumento que suena hermoso
            Concierto al que no voy ni gratis|Concierto por el que me endeudo
            Peor emoji|Mejor emoji
            App que borraría|App sin la que no vivo
            Programa de TV que apago|Programa de TV que me atrapa
            Serie que abandoné|Serie que me trasnochó
            Final que me dio rabia|Final perfecto
            Novela que me da pereza|Novela que me engancha
            Hobby que me aburre|Hobby que me encantaría
            Juego de mesa que me aburre|Juego de mesa que pido siempre
            Videojuego que me relaja|Videojuego que me hace gritar
            Partido que me da igual|Partido que me quita el sueño
            Meme que no me da risa|Meme que le mando a todos
            Influencer que no soporto|Influencer que sigo feliz
            Celebridad que me da igual|Celebridad con la que lloraría
            Disfraz que da pena|Disfraz que da envidia
        """,
        "vida" to """
            Peor profesión|Mejor profesión
            Trabajo que no haría ni loco|Trabajo que haría gratis
            Peor transporte|Mejor transporte
            Peor manera de despertarse|Mejor manera de despertarse
            Mal hábito que tolero|Mal hábito que no soporto
            Oficio de la casa que odio|Oficio de la casa que disfruto
            Trámite que hago tranquilo|Trámite que me amarga la vida
            Defecto que perdono|Defecto que no perdono
            Cualidad que me da igual|Cualidad que me enamora
            Mal jefe|Jefe soñado
            Compañero de trabajo insoportable|Compañero de trabajo ideal
            Mal compañero de viaje|Compañero de viaje ideal
            Peor compañero de apartamento|Mejor compañero de apartamento
            Mala primera impresión|Gran primera impresión
            Clima maluco|Clima perfecto
            Ciudad donde no viviría|Ciudad donde viviría feliz
            Destino que me da pereza|Destino soñado
            Vacaciones que me cansan|Vacaciones que me renuevan
            Prenda que nunca usaría|Prenda que usaría todos los días
            Accesorio feo|Accesorio con estilo
            Tatuaje del que me arrepentiría|Tatuaje que me haría ya
            Gasto que me duele|Gasto que hago feliz
            Regalo que escondería|Regalo que presumiría
            Nada romántico|Demasiado romántico
            Gesto que me empalaga|Gesto que me derrite
            Peor plan de pareja|Mejor plan de pareja
            Mensaje que dejo en visto|Mensaje que respondo al instante
            Notificación que me estresa|Notificación que me alegra
            Conversación que me agota|Conversación que no quiero que acabe
            Cosa que hago por obligación|Cosa que hago por gusto
            Etapa de la vida que no repetiría|Etapa de la vida que repetiría
            Materia que odiaba|Materia que me encantaba
            Situación que manejo tranquilo|Situación que me pone nervioso
            Espera que aguanto|Espera que me desespera
            Espacio de la casa que me da igual|Mi lugar favorito de la casa
            Tecnología que me estresa|Tecnología que me facilita la vida
            Cosa de viejos|Cosa de jóvenes
            Me da igual perderlo|Lloraría si lo pierdo
            Me lo compro usado|Eso solo lo compro nuevo
            No le pongo cuidado|Soy psicorrígido con eso
            Me da pereza madrugar por eso|Madrugo feliz por eso
            No lo publicaría jamás|Lo publico de una
            Ahí ahorro|Ahí no ahorro ni un peso
            Presume mucho|Demasiado humilde
        """,
        "navidad" to """
            Novena que me da pereza|Novena que no me pierdo
            Villancico que no soporto|Villancico que canto a grito herido
            Comida navideña que dejo|Comida navideña que repito
            Peor regalo de navidad|Mejor regalo de navidad
            Peor regalo de amigo secreto|Mejor regalo de amigo secreto
            Regalo que cambiaría|Regalo que guardaría toda la vida
            Adorno navideño horrible|Adorno navideño hermoso
            Decoración con la que no viviría|Decoración que dejaría todo el año
            Alumbrado que me da igual|Alumbrado que me deja boquiabierto
            Tío que me agota en la cena|Tío que alegra la cena
            Pregunta que me da igual en la cena|Pregunta que me arruina la cena
            Película navideña que me aburre|Película navideña que veo cada año
            Agüero que me parece bobo|Agüero que hago sin falta
            Propósito que no cumplo ni en enero|Propósito que sí cumplo
            Plan de 31 maluco|Plan de 31 soñado
            Peor plan para el 25|Mejor plan para el 25
            Peor pinta para el 24|Mejor pinta para el 24
            Canción de diciembre que apago|Canción de diciembre que me saca a bailar
            Tradición navideña que quitaría|Tradición navideña que defiendo
            Cosa de diciembre que me estresa|Cosa de diciembre que me hace feliz
            Recuerdo navideño que me da igual|Recuerdo navideño que me hace llorar
            Excusa mala para no ir a la novena|Excusa perfecta para no ir a la novena
            Juego de aguinaldo aburrido|Juego de aguinaldo que me pica
            Mensaje de feliz año que ignoro|Mensaje de feliz año que me llega al alma
            Muñeco de año viejo sin gracia|Muñeco de año viejo que da risa
            No me da guayabo|Me mata del guayabo
            Vacaciones de diciembre que me cansan|Vacaciones de diciembre soñadas
            Me siento Grinch|Me siento Papá Noel
        """,
        "picante" to """
            Inocente|Pervertido
            Nada grave en una pareja|Gravísimo en una pareja
            Nada sexy|Demasiado sexy
            Coqueteo que me espanta|Coqueteo que me conquista
            Frase de conquista que da pena|Frase de conquista que sí funciona
            Beso maluco|Beso inolvidable
            Me quita las ganas|Me prende
            Peor primera cita|Mejor primera cita
            Peor lugar para un beso|Mejor lugar para un beso
            Ex que ya olvidé|Ex que todavía me duele
            Mensaje a las 2 a.m. que ignoro|Mensaje a las 2 a.m. que respondo
            Rumba que me da pereza|Rumba a la que voy sin dormir
            Pena ajena que aguanto|Pena ajena que me hace huir
            Secreto que cuento|Secreto que me llevo a la tumba
            Para mí no es infidelidad|Para mí es infidelidad total
            Celos que me parecen tiernos|Celos que me parecen tóxicos
            Red flag que ignoro|Red flag que me hace correr
            Green flag que me da igual|Green flag que me enamora
            Peor canción para la tusa|Mejor canción para la tusa
            Foto que mostraría|Foto que nadie puede ver
            Pregunta que respondo sin pena|Pregunta que no respondo ni borracho
            Parte del cuerpo que me da igual|Parte del cuerpo que me encanta
            Pinta que me espanta|Pinta que me mata
            Apodo de pareja que odio|Apodo de pareja que me derrite
            Lo haría en la primera cita|Ni después de diez años
            Fantasía que me da risa|Fantasía que me llama la atención
        """,
    )

    val todas: List<Card> = bloques.flatMap { (pack, block) ->
        block.lines().map { it.trim() }.filter { it.contains('|') }.map { val (l, r) = it.split('|'); Card(l.trim(), r.trim(), pack) }
    }

    fun count(pack: String) = todas.count { it.pack == pack }

    /** Paquetes que salen por defecto (todos menos el picante). */
    val defaultPacks: Set<String> = packs.filter { !it.adults }.map { it.id }.toSet() + MIAS
}

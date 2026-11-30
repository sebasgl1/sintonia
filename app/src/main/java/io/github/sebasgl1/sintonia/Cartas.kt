package io.github.sebasgl1.sintonia

/** Cartas del juego: dos extremos opuestos. Las marcadas como picantes solo salen si se activan. */
object Cartas {
    private val normales = """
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
        Dulce|Salado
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
        Mala película|Buena película
        Mal invento|Gran invento
        Comida económica|Comida de lujo
        Plan de viernes aburrido|Plan de viernes épico
        Infancia|Adultez
        Fácil de pronunciar|Difícil de pronunciar
        Huele feo|Huele rico
        Mal regalo|Buen regalo
        Mascota fácil|Mascota difícil
        Se dice en la casa|Se dice en la oficina
        Inofensivo|Mortal
        Cosa de abuelos|Cosa de jóvenes
        Mal talento|Gran talento
        Habilidad inútil|Habilidad útil
        Amargo|Dulce
        Cosa de perro|Cosa de gato
        Mejor solo|Mejor acompañado
        Para el día|Para la noche
        Invierno|Verano
        Hecho a mano|Hecho en fábrica
        Barrio tranquilo|Barrio con mucha rumba
        Peor deporte para ver|Mejor deporte para ver
        Lo menos colombiano|Lo más colombiano
        Lo menos paisa|Lo más paisa
        Lo menos rolo|Lo más rolo
        Lo menos costeño|Lo más costeño
        Peor bocadillo|Mejor bocadillo
        Peor sabor de helado|Mejor sabor de helado
        Peor ingrediente de pizza|Mejor ingrediente de pizza
        Peor fruta|Mejor fruta
        Peor bebida|Mejor bebida
        Peor desayuno|Mejor desayuno
        Peor superpoder|Mejor superpoder
        Peor villano|Mejor villano
        Peor profesión|Mejor profesión
        Peor lugar para una primera cita|Mejor lugar para una primera cita
        Peor canción para bailar|Mejor canción para bailar
        Peor nombre para un perro|Mejor nombre para un perro
        Peor excusa para llegar tarde|Mejor excusa para llegar tarde
        Peor época del año|Mejor época del año
        Peor día de la semana|Mejor día de la semana
        Peor olor|Mejor olor
        Peor ruido|Mejor ruido
        Peor emoji|Mejor emoji
        Peor app|Mejor app
        Peor transporte|Mejor transporte
        Peor regalo de navidad|Mejor regalo de navidad
        Peor programa de TV|Mejor programa de TV
        Peor plan de domingo|Mejor plan de domingo
        Peor trabajo de verano|Mejor trabajo de verano
        Peor manera de despertarse|Mejor manera de despertarse
        Mal hábito|Buen hábito
        Habilidad que no impresiona|Habilidad que impresiona
        Normal|Extraño
        Ilegal|Legal
        Tierno|Aterrador
        Calmado|Intenso
        Humilde|Creído
        Tacaño|Generoso
        Ordenado|Desordenado
        Puntual|Impuntual
        Introvertido|Extrovertido
        Optimista|Pesimista
        Torpe|Ágil
        Ingenuo|Desconfiado
        Serio|Chistoso
        Mentira piadosa|Mentira grave
        Insulto suave|Insulto fuerte
        Talento de fiesta malo|Talento de fiesta bueno
        Fácil de dibujar|Difícil de dibujar
        Fácil de deletrear|Difícil de deletrear
        Fácil de cocinar|Difícil de cocinar
        Fácil de aprender|Difícil de aprender
        Fácil de olvidar|Difícil de olvidar
        Fácil de encontrar|Difícil de encontrar
        Fácil de perdonar|Difícil de perdonar
        Dura un segundo|Dura para siempre
        Se arregla con cinta|No tiene arreglo
        Pasa desapercibido|Llama la atención
        Pecado leve|Pecado mortal
        Sin chiste|Muy chistoso
        Cosa de niños|Cosa de adultos
        Película para llorar|Película para reír
        Mejor caliente|Mejor frío
        Mejor crudo|Mejor cocinado
        Mejor en grupo|Mejor en pareja
        Se compra en la tienda de barrio|Se compra en el centro comercial
        Comida rápida|Comida gourmet
        Se come con la mano|Se come con cubiertos
        Ropa de casa|Ropa de gala
        Accesorio feo|Accesorio elegante
        Inversión mala|Inversión buena
        Mal consejo|Buen consejo
        Mala idea|Gran idea
        Persona aburrida en una fiesta|El alma de la fiesta
        Mal vecino|Buen vecino
        Mal jefe|Buen jefe
        Mal compañero de viaje|Buen compañero de viaje
        Mala primera impresión|Buena primera impresión
        Clima feo|Clima perfecto
        Ciudad aburrida|Ciudad emocionante
        Destino barato|Destino caro
        Vacaciones de playa|Vacaciones de montaña
        Rural|Urbano
        Tecnología vieja|Tecnología del futuro
        Se rompe fácil|Indestructible
        Misterioso|Obvio
        Inocente|Sospechoso
        Romántico|Nada romántico
        Elegante|Ordinario
        Lujo|Necesidad
        Hobby barato|Hobby caro
        Hobby relajante|Hobby emocionante
        Deporte fácil|Deporte difícil
        Deporte seguro|Deporte peligroso
        Animal feo|Animal bonito
        Animal tierno|Animal peligroso
        Animal inútil|Animal útil
        Planta fácil de cuidar|Planta difícil de cuidar
        Mal personaje de película|Buen personaje de película
        Héroe|Villano
        Fantasía|Realidad
        Ciencia|Magia
        Sabe mal|Sabe delicioso
        Textura asquerosa|Textura agradable
        Se escucha en la tienda|Se escucha en el carro
        Reguetón viejo|Reguetón nuevo
        Música para estudiar|Música para rumbear
        Canción triste|Canción alegre
        Instrumento fácil|Instrumento difícil
        Cantante aburrido|Cantante emocionante
        Juego de mesa fácil|Juego de mesa difícil
        Videojuego relajado|Videojuego estresante
        Película mala|Obra maestra
        Serie para maratonear|Serie que se abandona
        Postre liviano|Postre pesado
        Picante suave|Picante extremo
        Comida de paseo|Comida de restaurante
        Almuerzo corriente|Almuerzo de domingo
        Frase de mamá|Frase de papá
        Cosa que hace un tío en navidad|Cosa que hace una abuela en navidad
        Plan de pareja aburrido|Plan de pareja perfecto
        Señal de que alguien te gusta débil|Señal de que alguien te gusta obvia
        Pregunta incómoda leve|Pregunta muy incómoda
        Tema para hablar con el taxista|Tema prohibido en la familia
        Chisme irrelevante|Chisme del año
        Cumplido flojo|Cumplido increíble
        Talento escondido raro|Talento escondido útil
        Sabe a hospital|Sabe a fiesta
        Algo que se hace con prisa|Algo que se hace con calma
        Es un trabajo|Es un placer
        Sobreviviría un apocalipsis zombi|No duraría ni un día
        Cosa que da miedo de niño|Cosa que da miedo de adulto
        Fobia normal|Fobia rara
        Sueño normal|Sueño rarísimo
        Bueno para la resaca|Empeora la resaca
        Bebida de abuela|Bebida de rumba
        Mejor hora para dormir temprano|Mejor hora para trasnochar
        Madrugar|Trasnochar
        Productivo|Vago
        Dato inútil|Dato que salva vidas
        Superstición tonta|Superstición que sí funciona
        Tiene sentido|No tiene sentido
        Se hereda|Se aprende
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
        Delito menor|Delito grave
        Mito|Hecho
        Normal en Colombia|Raro en Colombia
        Fruta para jugo|Fruta para comer entera
        Arepa mala|Arepa perfecta
        Mejor con queso|Arruinado con queso
        Mejor con aguacate|Arruinado con aguacate
        Sopa de diario|Sopa de domingo
        Se come en la playa|Se come en la montaña
        Antojo dulce|Antojo salado
        Algo que haces en el bus|Algo que nunca harías en el bus
    """

    private val picantes = """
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
    """

    private fun parse(block: String, spicy: Boolean) = block.lines().map { it.trim() }.filter { it.contains('|') }
        .map { val (l, r) = it.split('|'); Card(l.trim(), r.trim(), spicy) }

    val todas: List<Card> = parse(normales, false) + parse(picantes, true)
}

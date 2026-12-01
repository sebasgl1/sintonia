package io.github.sebasgl1.sintonia

/**
 * Modo Opinión: cada tema tiene espectros (dos extremos) y elementos conocidos.
 * El psíquico recibe un espectro y 3 elementos del mismo tema, escoge uno y lo ubica según su opinión.
 */
data class Tema(
    val id: String,
    val name: String,
    val emoji: String,
    val spectra: List<Pair<String, String>>,
    val items: List<String>,
)

object Temas {
    /** Tema con los nombres de los jugadores y la gente que agregue el grupo. */
    const val PARCHE = "parche"

    private fun tema(id: String, name: String, emoji: String, spectra: String, items: String) = Tema(
        id, name, emoji,
        spectra.lines().map { it.trim() }.filter { it.contains('|') }.map { val (l, r) = it.split('|'); l.trim() to r.trim() },
        items.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
    )

    val all: List<Tema> = listOf(
        tema(
            "peliculas", "Películas", "🎬",
            """
                Nunca la vería|La repetiría siempre
                Aburrida|Épica
                Mala|Obra maestra
                Para llorar|Para reír
                Para niños|Para adultos
                Olvidable|Inolvidable
                Para ver solo|Para ver en parche
                Infravalorada|Sobrevalorada
            """,
            """
                Titanic
                Shrek
                El Rey León
                Avengers: Endgame
                Harry Potter
                Rápidos y furiosos
                El Padrino
                Coco
                Encanto
                Toy Story
                Jurassic Park
                Mi pobre angelito
                El Conjuro
                Barbie
                Oppenheimer
                Matrix
                Volver al futuro
                Forrest Gump
                Intensamente
                Frozen
                Avatar
                Star Wars
                El señor de los anillos
                Buscando a Nemo
                Batman: El caballero de la noche
                Spider-Man
                Mamma Mia!
                Crepúsculo
                ¿Qué pasó ayer?
                Mean Girls
                Rocky
                Top Gun
                Piratas del Caribe
                Mi villano favorito
                Los Increíbles
                It (Eso)
                Pulp Fiction
                Joker
                Interestelar
                Diario de una pasión
                Ratatouille
                Up
                Kung Fu Panda
                Escuela de rock
                Esposa de mentira
                El diablo viste a la moda
                Duro de matar
                Gladiador
                Jumanji
                Son como niños
                Scary Movie
                Sueños de fuga
                La sirenita
                Mujer bonita
                El exorcista
                Misión imposible
                Los Juegos del Hambre
                Cars
                Madagascar
                La era de hielo
            """,
        ),
        tema(
            "series", "Series y novelas", "📺",
            """
                Nunca la vería|La repetiría siempre
                Aburrida|Adictiva
                Mala|Obra maestra
                Para llorar|Para reír
                Pasada de moda|Sigue vigente
                Para ver en familia|Para ver a escondidas
                Mal final|Final perfecto
                Infravalorada|Sobrevalorada
            """,
            """
                Yo soy Betty, la fea
                Friends
                La casa de papel
                Breaking Bad
                Stranger Things
                Game of Thrones
                Los Simpson
                El Chavo del 8
                Pablo Escobar, el patrón del mal
                Narcos
                The Office
                Café con aroma de mujer
                Pedro el escamoso
                Merlina
                El juego del calamar
                Dragon Ball
                La reina del flow
                Sin senos no hay paraíso
                Rosario Tijeras
                Pasión de gavilanes
                El Chapulín Colorado
                Bob Esponja
                Grey's Anatomy
                The Walking Dead
                Peaky Blinders
                Bridgerton
                Dark
                The Last of Us
                Black Mirror
                Gossip Girl
                How I Met Your Mother
                The Big Bang Theory
                La rosa de Guadalupe
                Padres e hijos
                Sábados Felices
                Diomedes, el cacique de La Junta
                Hasta que la plata nos separe
                Los Reyes
                Señora Isabel
                El man es Germán
                Pokémon
                Naruto
                Rick and Morty
                Gravity Falls
                Bob's Burgers
                Lost
                Prison Break
                Dexter
                Elite
                Euphoria
                Desperate Housewives
                Two and a Half Men
                Casados con hijos
                Masterchef Celebrity
                La isla de los famosos
                Aventura en pañales
                Phineas y Ferb
                Avatar: la leyenda de Aang
            """,
        ),
        tema(
            "comida", "Comida y bebida", "🍽️",
            """
                Asquerosa|Deliciosa
                Saludable|Chatarra
                Para el diario|Para ocasión especial
                Liviana|Pesadísima
                Fácil de preparar|Difícil de preparar
                Para el guayabo|Para la dieta
                Barata|Cara
                Sobrevalorada|Infravalorada
            """,
            """
                Bandeja paisa
                Ajiaco
                Sushi
                Pizza con piña
                Hígado encebollado
                Arepa con quesito
                Buñuelos
                Natilla
                Lechona
                Tamal
                Salchipapa
                Perro caliente
                Mondongo
                Changua
                Brócoli
                Aguacate
                Morcilla
                Ceviche
                Hamburguesa
                Lentejas
                Sancocho
                Patacón
                Empanada
                Chocolate con queso
                Pandebono
                Mazamorra
                Obleas
                Postre de natas
                Ensalada de frutas
                Kumis
                Pollo asado
                Mango biche con sal
                Chicharrón
                Arroz chino
                Tacos
                Helado de ron con pasas
                Coliflor
                Remolacha
                Tinto
                Aguapanela
                Pony Malta
                Avena
                Fríjoles
                Arroz con leche
                Sopa de verduras
                Lasaña
                Cereal con leche
                Huevos pericos
                Pan de bono con gaseosa
                Chuzo de carne
                Arepa de huevo
                Mote de queso
                Cazuela de mariscos
                Pescado frito
                Carne en polvo
                Torta de chocolate
                Gelatina de pata
                Alitas BBQ
                Ramen
                Pasta con salsa roja
            """,
        ),
        tema(
            "musica", "Música y artistas", "🎵",
            """
                No lo soporto|Lo amo
                Para la tusa|Para la rumba
                Pasado de moda|Muy actual
                Placer culposo|Orgullo total
                Para bailar|Para escuchar tranquilo
                Infravalorado|Sobrevalorado
                Para la mañana|Para las 3 a.m.
                Para cantar a grito herido|Para poner de fondo
            """,
            """
                Karol G
                Shakira
                J Balvin
                Maluma
                Feid
                Carlos Vives
                Juanes
                Bad Bunny
                Taylor Swift
                Diomedes Díaz
                Silvestre Dangond
                Joe Arroyo
                Grupo Niche
                Darío Gómez
                Jessi Uribe
                Marc Anthony
                Romeo Santos
                Daddy Yankee
                Queen
                The Beatles
                Michael Jackson
                Coldplay
                Metallica
                Ryan Castro
                Blessd
                Peso Pluma
                Rosalía
                Ricardo Arjona
                Morat
                Camilo
                Reik
                Luis Miguel
                Juan Gabriel
                Vicente Fernández
                Rocío Dúrcal
                Los Hermanos Zuleta
                Fruko y sus Tesos
                Héctor Lavoe
                Celia Cruz
                Ozuna
                Anuel AA
                Don Omar
                Wisin & Yandel
                Bruno Mars
                Dua Lipa
                The Weeknd
                Ed Sheeran
                Billie Eilish
                Soda Stereo
                Maná
                Aterciopelados
                ChocQuibTown
                Sebastián Yatra
                Manuel Turizo
                Greeicy
                Paola Jara
                Pipe Bueno
                Galy Galiano
                Los Graduados
                Rammstein
            """,
        ),
        tema(
            "famosos", "Famosos", "⭐",
            """
                Me cae mal|Me cae superbien
                Lo invitaría a mi cumpleaños|Nunca lo invitaría
                Sobrevalorado|Infravalorado
                Aburrido|Divertidísimo
                Sería mal amigo|Sería el mejor amigo
                Sobreviviría poco en una isla|Sobreviviría años en una isla
                Nada de plata|Demasiada plata
            """,
            """
                James Rodríguez
                Radamel Falcao
                Luis Díaz
                Sofía Vergara
                Lionel Messi
                Cristiano Ronaldo
                Shakira
                Mariana Pajón
                Egan Bernal
                Nairo Quintana
                Gabriel García Márquez
                Fernando Botero
                Juanpis González
                Jorge Barón
                Elon Musk
                Taylor Swift
                Bad Bunny
                Kim Kardashian
                Dwayne "La Roca" Johnson
                Keanu Reeves
                Ryan Reynolds
                Jennifer Lopez
                Will Smith
                Tom Cruise
                Leonardo DiCaprio
                Mr. Beast
                Luisito Comunica
                Ibai Llanos
                El Rubius
                Karol G
                J Balvin
                Maluma
                Carlos Vives
                René Higuita
                Carlos "El Pibe" Valderrama
                Caterine Ibargüen
                Juan Pablo Montoya
                Usain Bolt
                Michael Jordan
                LeBron James
                Serena Williams
                Rafael Nadal
                Gordon Ramsay
                Martha Stewart
                Belinda
                Danna Paola
                Eugenio Derbez
                Salma Hayek
                Pedro Pascal
                John Leguizamo
                Selena Gomez
                Zendaya
                Rihanna
                Oprah Winfrey
                Bill Gates
                Mark Zuckerberg
                Paris Hilton
                Lady Gaga
                Bob Ross
            """,
        ),
        tema(
            "personajes", "Personajes", "🦸",
            """
                Me cae mal|Me cae superbien
                Villano|Héroe
                Lo tendría de vecino|Jamás lo tendría de vecino
                Inútil|Superútil
                Aburrido|Divertidísimo
                Tierno|Aterrador
                Tonto|Genio
            """,
            """
                Homero Simpson
                Shrek
                Batman
                El Chavo
                Betty la fea
                Bob Esponja
                Harry Potter
                Mario Bros
                Pikachu
                Goku
                Darth Vader
                La Llorona
                Don Ramón
                Doña Florinda
                El Chapulín Colorado
                Mickey Mouse
                Barbie
                Ken
                Patricio Estrella
                Calamardo
                Bugs Bunny
                Buzz Lightyear
                Woody
                Elsa
                Olaf
                Mirabel
                Bruno Madrigal
                El Grinch
                Papá Noel
                Gollum
                Yoda
                Thanos
                Iron Man
                Capitán América
                Thor
                Hulk
                Wolverine
                Superman
                La Mujer Maravilla
                El Joker
                Voldemort
                Hermione Granger
                Jack Sparrow
                Sherlock Holmes
                Drácula
                Frankenstein
                Chucky
                Freddy Krueger
                Scooby-Doo
                Garfield
                Snoopy
                Pato Donald
                Dora la exploradora
                Peppa Pig
                Minions
                Kung Fu Panda
                Stitch
                Sonic
            """,
        ),
        tema(
            "lugares", "Lugares", "📍",
            """
                Nunca iría|Iría ya mismo
                Aburridor|Divertidísimo
                Barato|Carísimo
                Para ir en pareja|Para ir en parche
                Feo|Hermoso
                Tranquilo|Caótico
                Frío|Caliente
                Sobrevalorado|Infravalorado
            """,
            """
                Cartagena
                San Andrés
                Guatapé
                El Metro de Medellín
                Bogotá
                Cali
                Parque Arví
                Comuna 13
                Monserrate
                Disney
                Las Vegas
                París
                Miami
                Melgar
                Santa Marta
                Parque Tayrona
                Chicamocha
                El Eje Cafetero
                Villa de Leyva
                Leticia
                Barranquilla en carnaval
                Un centro comercial un domingo
                TransMilenio en hora pico
                Una notaría
                La sala de urgencias
                Una finca en Santa Fe de Antioquia
                Una iglesia
                El gimnasio
                Japón
                Nueva York
                Madrid
                Cancún
                Machu Picchu
                Un crucero
                Un camping
                Un estadio de fútbol
                Un concierto
                La casa de la abuela
                La oficina
                Una discoteca
                Un parque de diversiones
                El odontólogo
                Un aeropuerto
                Un museo
                Una biblioteca
                Un supermercado
                La playa
                El desierto de la Tatacoa
                Caño Cristales
                Jardín, Antioquia
                Salento
                Punta Cana
                Londres
                Roma
                Dubái
                La Antártida
                Un pueblo sin señal
                Un spa
            """,
        ),
        tema(
            "situaciones", "Situaciones", "😬",
            """
                Lo odio|Me encanta
                Nada vergonzoso|Vergüenza total
                Pésima idea|Gran idea
                Nada estresante|Estrés total
                Perdonable|Imperdonable
                Lo hago seguido|Nunca lo haría
                Aburridor|Emocionante
            """,
            """
                Escribirle al ex a las 2 a.m.
                Llegar tarde a una cita
                Pedir prestado y no devolver
                Dejar en visto
                Mandar audios de 5 minutos
                Bailar en una boda
                Hablar en público
                Ir al odontólogo
                Cantar karaoke
                Conocer a los suegros
                Hacer fila en un banco
                Perder el celular
                Que se caiga el internet
                Ir al gimnasio a las 5 a.m.
                Montar en avión
                Hacer mercado con hambre
                Ver una película de terror solo
                Contestar un número desconocido
                Ir a una fiesta donde no conoces a nadie
                Una reunión que pudo ser un correo
                Diciembre en casa de los abuelos
                Un lunes festivo
                Hacer un trámite en la notaría
                Mudarse
                Armar un mueble sin instrucciones
                Cocinar para 20 personas
                Ser el conductor elegido
                Pagar la cuenta de todos
                Dividir la cuenta exacta
                Llegar de primero a una fiesta
                Quedarse dormido en el bus
                Tropezarse en la calle
                Saludar a alguien que no era a ti
                Decirle "igualmente" al mesero
                Ver series hasta las 4 a.m.
                Despertar sin alarma un sábado
                Hacer una exposición sin preparar
                Hacer deporte con guayabo
                Ir a cine solo
                Viajar sin plan
                Hacer una vaca
                Que te canten cumpleaños en público
                Contar un chiste que nadie entiende
                Encontrarse al jefe en la rumba
                Enviar un mensaje al chat equivocado
                Olvidar el nombre de alguien
                Comerse el último pedazo de pizza
                Pedir domicilio a las 3 a.m.
                Pasar el día sin celular
                Hacer una dieta
                Ver el partido de la Selección
                Ir a una boda sin conocer a los novios
                Montar en la montaña rusa
                Tomarse el último tinto y no hacer más
                Quedarse callado en el ascensor
                Hablar con el taxista todo el camino
            """,
        ),
        tema(
            "cosas", "Cosas y apps", "🛍️",
            """
                Inútil|Indispensable
                Pasado de moda|De moda
                Barato|Carísimo
                Feo|Bonito
                Sobrevalorado|Vale cada peso
                Nunca lo compraría|Lo compro ya
                Me da igual|No viviría sin eso
            """,
            """
                iPhone
                Crocs
                Medias con sandalias
                Tenis blancos
                Riñonera
                Gafas de sol
                Smartwatch
                Airfryer
                Olla arrocera
                Licuadora
                Netflix
                TikTok
                WhatsApp
                Instagram
                Facebook
                Rappi
                Uber
                Spotify
                YouTube
                ChatGPT
                Una moto
                Un carro eléctrico
                Una bicicleta
                PlayStation
                Nintendo Switch
                Chancletas
                Paraguas
                Termo para el café
                Audífonos inalámbricos
                Power bank
                Cama king
                Hamaca
                Ruana
                Sombrero vueltiao
                Mochila wayuu
                Perfume caro
                Reloj de lujo
                Tatuaje
                Planta de interior
                Robot aspiradora
                Cafetera de cápsulas
                Greca
                Televisor de 80 pulgadas
                Parlante portátil
                Gorra
                Corbata
                Pantuflas
                Pijama de cuerpo entero
                Selfie stick
                Libreta de papel
                Calculadora
                Linterna
                Cinta pegante
                Navaja suiza
                Cobija eléctrica
                Ventilador
                Aire acondicionado
            """,
        ),
        tema(
            PARCHE, "El parche", "👯",
            """
                Llega temprano|Llega tardísimo
                Pésimo bailarín|Rey de la pista
                Ahorrador|Gastador
                Tranquilo|Intenso
                Nada chismoso|Chismoso nivel experto
                Cocina fatal|Chef de cinco estrellas
                Madrugador|Trasnochador
                Tímido|Alma de la fiesta
                Mal consejero|El mejor consejero
                Cero romántico|Romántico empedernido
                Despistado|Detallista
                Sobreviviría una hora en una isla|Sobreviviría años en una isla
                Pésimo con la tecnología|Genio de la tecnología
                Desordenado|Obsesivo del orden
            """,
            "",
        ),
    )

    fun byId(id: String) = all.firstOrNull { it.id == id }

    /** Temas que salen por defecto: todos. */
    val defaultIds: Set<String> = all.map { it.id }.toSet()
}

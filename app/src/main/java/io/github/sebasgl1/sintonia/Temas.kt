package io.github.sebasgl1.sintonia

/**
 * Modo Opinión: cada tema tiene espectros (dos extremos) y elementos conocidos.
 * El psíquico recibe un espectro y 3 elementos del mismo tema, escoge uno y lo ubica según su opinión.
 * Los espectros deben ser de gusto o percepción: si la respuesta es obvia para todos, no hay nada que adivinar.
 */
data class Tema(
    val id: String,
    val name: String,
    val emoji: String,
    val spectra: List<Pair<String, String>>,
    val items: List<String>,
    /** Los elementos son situaciones ("Gritarles a los papás"), no cosas. */
    val situations: Boolean = false,
    /** Solo para adultos: no sale si no lo activan. */
    val adults: Boolean = false,
)

object Temas {
    /** Tema con los nombres de los jugadores y la gente que agregue el grupo. */
    const val PARCHE = "parche"

    private fun tema(id: String, name: String, emoji: String, spectra: String, items: String,
                     situations: Boolean = false, adults: Boolean = false) = Tema(
        id, name, emoji,
        spectra.lines().map { it.trim() }.filter { it.contains('|') }.map { val (l, r) = it.split('|'); l.trim() to r.trim() },
        items.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
        situations, adults,
    )

    val all: List<Tema> = listOf(
        tema(
            "peliculas", "Películas", "🎬",
            """
                Nunca la vería|La repetiría siempre
                Me aburre|Me atrapa
                No me mueve ni un pelo|Me hace llorar a mares
                No me da risa|Me hace reír a carcajadas
                No entiendo su fama|Merece toda su fama
                Me da pena que me guste|La defiendo con orgullo
                La olvidé al otro día|Me marcó la vida
                La quitaría a los 10 minutos|Me trasnocharía por verla
                No la recomendaría|Obligaría a todos a verla
                No viviría en ese mundo|Me iría a vivir a ese mundo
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
                Me aburre|Me engancha
                No me mueve ni un pelo|Me hace llorar
                No me da risa|Me hace reír a carcajadas
                No entiendo su fama|Merece toda su fama
                Me da pena que me guste|La defiendo con orgullo
                La abandonaría en el primer capítulo|Me trasnocharía por verla
                No la extraño|Me dejó un vacío al terminar
                No la recomendaría|Obligaría a todos a verla
                Sus personajes me caen mal|Sus personajes son mi familia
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
                Maluca|Deliciosa
                No me antoja|La quiero ya
                La como por educación|Repito tres veces
                Se ve horrible|Se ve provocativa
                Nada pesada para mí|Me deja sin poder moverme
                No me quita el guayabo|Me revive del guayabo
                La comería una vez en la vida|La comería todos los días
                No la pediría en una cita|La pediría en una cita
                La regalo sin problema|No le doy ni un mordisco a nadie
                Muy simple para mi gusto|Sabor perfecto
                No sabe a casa|Me sabe a infancia
            """,
            """
                Bandeja paisa
                Ajiaco
                Sushi
                Pizza con piña
                Hígado encebollado
                Arepa con quesito
                Buñuelos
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
                Kumis
                Pollo asado
                Mango biche con sal
                Chicharrón
                Arroz chino
                Tacos
                Coliflor
                Remolacha
                Tinto
                Aguapanela
                Pony Malta
                Avena
                Fríjoles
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
                Alitas BBQ
                Ramen
                Pasta con salsa roja
            """,
        ),
        tema(
            "dulces", "Dulces y postres", "🍰",
            """
                Maluco|Delicioso
                Poco empalagoso|Muy empalagoso
                No me antoja|Lo quiero ya
                Con una probada me basta|Me como cinco seguidos
                Me lo como sin remordimiento|Me da culpa comerlo
                Lo regalo sin problema|Lo escondo para no compartir
                No me sabe a infancia|Me sabe a infancia
                No lo daría de regalo|Me encantaría que me lo regalaran
                Textura rara|Textura perfecta
            """,
            """
                Natilla
                Mazamorra con bocadillo
                Obleas con arequipe
                Postre de natas
                Helado de ron con pasas
                Arroz con leche
                Torta de chocolate
                Gelatina de pata
                Arequipe
                Bocadillo con queso
                Tres leches
                Cheesecake
                Tiramisú
                Brownie con helado
                Flan de caramelo
                Torta de zanahoria
                Torta negra
                Merengón
                Fresas con crema
                Cocadas
                Brevas con arequipe
                Dulce de papayuela
                Solterita
                Raspao con leche condensada
                Leche condensada con cuchara
                Leche en polvo a cucharadas
                Panelitas de leche
                Panela a mordiscos
                Chocoramo
                Bon Bon Bum
                Gomitas ácidas
                Masmelos
                Chocolate blanco
                Chocolate amargo
                Nutella a cucharadas
                Donas glaseadas
                Churros con arequipe
                Algodón de azúcar
                Milo en polvo
                Malteada de vainilla
                Helado de mango biche
                Paleta de coco
                Milhoja
                Galletas Oreo
                Galletas de mantequilla
                Roscón con arequipe
                Maduro con queso y bocadillo
                Manzana acaramelada
                Turrón
                Ensalada de frutas con crema
            """,
        ),
        tema(
            "musica", "Música y artistas", "🎵",
            """
                No lo soporto|Lo amo
                No me hace bailar|Me saca a bailar
                No me mueve ni un pelo|Me parte el alma
                Me da pena que me guste|Lo canto con orgullo
                No entiendo su fama|Merece toda su fama
                No iría a verlo ni gratis|Me endeudaría por la boleta
                Lo quito de una|Le subo a todo volumen
                No me sé ni una|Me las sé todas
                No me lo aguantaría en un viaje largo|Todo el viaje con esa música
                No me pone nostálgico|Me devuelve en el tiempo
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
                Nunca lo invitaría a mi casa|Lo invitaría a mi cumpleaños
                No entiendo su fama|Merece toda su fama
                Me parece aburrido|Me parece divertidísimo
                Sería mal amigo|Sería mi mejor amigo
                No le creo nada|Le creo todo
                No le pediría una foto|Lloraría si lo conozco
                No le tengo envidia|Quisiera su vida
                Nada atractivo|Demasiado atractivo
                No le pediría consejos|Seguiría todos sus consejos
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
                Jamás lo tendría de vecino|Lo tendría de vecino
                Me parece aburrido|Me parece divertidísimo
                Me da ternura|Me da miedo
                No me identifico para nada|Soy yo en persona
                No le confiaría ni un lápiz|Le confiaría mi vida
                Mal compañero de rumba|El mejor compañero de rumba
                No me iría de viaje con él|Le daría la vuelta al mundo con él
                Pésimo jefe|Jefe soñado
                Sobrevalorado|Merece más cariño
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
                Me aburre|Me divierte muchísimo
                Me parece feo|Me parece hermoso
                Me relaja|Me estresa
                No viviría ahí ni loco|Viviría ahí feliz
                No le veo nada romántico|Me parece romántico
                Peor lugar para una primera cita|Mejor lugar para una primera cita
                Con una hora me basta|Me quedaría un mes
                No entiendo por qué va la gente|Todos deberían ir
                No me tomaría ni una foto|Lleno el celular de fotos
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
                No me da pena|Me quiero enterrar vivo
                Pésima idea|Gran idea
                No me estresa|Me saca canas
                Se lo perdono a cualquiera|No se lo perdono a nadie
                No lo haría ni loco|Lo haría ya mismo
                Me da pereza|Me emociona
                No me da miedo|Me da pánico
                Me parece normal|Me parece rarísimo
                No me molesta|Me saca la piedra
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
                No me sirve para nada|No viviría sin eso
                Me parece feo|Me parece hermoso
                Ni regalado|Lo compro ya
                No vale lo que cuesta|Vale cada peso
                Me da pena usarlo|Lo uso con orgullo
                Me da igual perderlo|Lloraría si lo pierdo
                Me estresa|Me alegra la vida
                Pésimo regalo|Regalo soñado
                Sobrevalorado|Merece más cariño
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
            "pareja", "Noviazgos e infidelidades", "💔",
            """
                Nada grave|Gravísimo
                Lo perdono|No lo perdono jamás
                Lo hablamos y ya|Termino ahí mismo
                Me da igual|Me saca la piedra
                Me parece normal|Me parece tóxico
                No me dolería|Me partiría el alma
            """,
            """
                Besarte con tu ex teniendo pareja
                Escribirle al ex por su cumpleaños
                Seguir siendo mejor amigo del ex
                Tomarte un café con el ex y no contarlo
                Guardar fotos con el ex
                Revisarle el celular a tu pareja
                Pedirle la clave del celular a tu pareja
                Borrar un chat antes de que tu pareja lo vea
                Tener Tinder solo por curiosidad
                Coquetear por Instagram teniendo pareja
                Darle like a todas las fotos de alguien que te gusta
                Bailar pegado con otra persona en la rumba
                Un beso de una noche estando borracho
                Enamorarte de otra persona sin hacer nada
                Dormir en la misma cama con un amigo
                Irte de viaje con tu mejor amigo del otro sexo
                Olvidar el aniversario
                Terminar por WhatsApp
                Desaparecer sin dar explicaciones
                Decir "te amo" sin sentirlo
                Decir el nombre del ex por error
                Comparar a tu pareja con tu ex
                Mentir sobre con cuántas personas has estado
                Decir que estás en la casa estando de rumba
                No presentarle tu pareja a tu familia
                No subir fotos con tu pareja
                Esconder que tienes pareja
                Salir con el ex de tu mejor amigo
                Que te guste la pareja de tu amigo
                Cuadrarte a la semana de haber terminado
                Volver con alguien que te fue infiel
                Salir con dos personas al tiempo sin decirles
                Contarle tus peleas de pareja a tu mamá
                Contarles intimidades de tu pareja a tus amigos
                Prohibirle una amistad a tu pareja
                Pedirle a tu pareja que se cambie de ropa
                Dejar a tu pareja en visto todo el día
                Compartir la ubicación en tiempo real
                Hacerle una escena de celos en público
                Coquetear para conseguir algo gratis
                Seguir hablando con quien te coqueteó
                Saber de una infidelidad ajena y callarte
                Estar con alguien solo por no estar solo
                Estar con alguien por la plata
                Dejar a tu pareja en plena Navidad
            """,
            situations = true,
        ),
        tema(
            "familia", "Familia y amigos", "🏠",
            """
                Nada grave|Gravísimo
                Lo perdono fácil|No lo perdono jamás
                Me parece normal|Me parece terrible
                Se arregla con un abrazo|Dejo de hablarle
                No me daría culpa|No dormiría de la culpa
            """,
            """
                Gritarles a los papás
                Tirarles la puerta a los papás
                Decirles mentiras a los papás
                No llamar a la mamá en una semana
                Olvidar el cumpleaños de la mamá
                No ir a la cena del 24
                Irte de la casa sin avisar
                Vivir con los papás a los 35
                Dejar de hablarle a un hermano
                Contarles a los papás un secreto de tu hermano
                Tener un hijo preferido
                Mandar a los papás a un hogar geriátrico
                Criticar cómo crían a sus hijos
                Decirle a tu suegra que cocina maluco
                Decirle a alguien que su bebé es feo
                Pelear por una herencia
                No prestarle plata a un hermano
                Cobrarle arriendo a un hijo adulto
                Hablar de política en la cena familiar
                Faltar al matrimonio de un primo
                Ir vestido de blanco a un matrimonio
                No invitar a un tío al matrimonio
                Hablar mal de un amigo a sus espaldas
                Contar el secreto de un amigo
                Cancelar un plan cinco minutos antes
                Dejar plantado a un amigo
                Alejarte de los amigos por tener pareja
                No decirle a un amigo que le son infieles
                Decirle a un amigo que su pareja te cae mal
                Olvidar el cumpleaños de tu mejor amigo
                No pagarle a un amigo lo que le debes
                Cobrarle a un amigo cinco mil pesos
                Regalar algo que te regalaron
                Llegar con las manos vacías a una comida
                Subir una foto donde tu amigo sale feo
                No invitar a alguien del parche a un plan
                Hacer un grupo de WhatsApp sin una persona
                Irte de la fiesta sin despedirte
                Vomitarle el carro a un amigo
                Dañar algo prestado y no decir nada
                Ponerte la ropa de tu hermano sin permiso
                Comerte lo que otro dejó en la nevera
            """,
            situations = true,
        ),
        tema(
            "moral", "Trabajo, plata y convivencia", "⚖️",
            """
                Nada grave|Gravísimo
                Todo el mundo lo hace|Nadie debería hacerlo
                Se lo perdono a cualquiera|No se lo perdono a nadie
                No me daría pena|Me moriría de la pena
                No me daría culpa|No dormiría de la culpa
            """,
            """
                Decir que estás enfermo para no ir a trabajar
                Llegar tarde todos los días al trabajo
                Hablar mal del jefe con los compañeros
                Quedarte con el crédito del trabajo de otro
                Mentir en la hoja de vida
                Renunciar sin avisar
                Buscar otro trabajo en horario laboral
                Enamorarte de alguien de la oficina
                Contarles tu sueldo a los compañeros
                Comerte el almuerzo de un compañero
                Dormirte en una reunión
                Copiar en un examen
                Que la inteligencia artificial te haga la tarea
                Colarte en una fila
                Colarte en TransMilenio
                Quedarte con las vueltas de más
                Encontrarte un billete y no preguntar de quién es
                No dejar propina
                Regatearle a un artesano
                Devolver ropa que ya usaste
                Usar el Netflix de otra persona sin permiso
                Ver películas piratas
                Endeudarte para irte de viaje
                Gastarte la prima en una semana
                Mentir sobre cuánto costó algo
                Poner música duro un domingo a las 7 a.m.
                Hacer fiesta un martes hasta las 3 a.m.
                No saludar en el ascensor
                No recoger el popó del perro
                Ver videos sin audífonos en el bus
                Hacerte el dormido para no dar el puesto
                Dejar los platos sucios tres días
                Hablar en el cine
                Contar el final de una serie
                Quitarte los zapatos en un avión
                Reclinar el asiento del avión
                Escupir en la calle
                Botar un chicle en el piso
                Llevarte las toallas del hotel
                Entrar comida escondida al cine
                Leer el chat de la persona de al lado
                Parquear en el puesto del vecino cinco minutos
                Hacerte pasar por otro para evitar una llamada
                Grabar a un desconocido y subirlo a redes
            """,
            situations = true,
        ),
        tema(
            "intimidad", "Intimidad", "🌶️",
            """
                Nada grave|Gravísimo
                Jamás lo haría|Lo haría sin pensarlo
                Me parece normal|Me parece rarísimo
                Lo contaría tranquilo|Me lo llevo a la tumba
                No me da pena|Me muero de la pena
            """,
            """
                Tener relaciones con un desconocido
                Tener relaciones en la primera cita
                Tener relaciones con un amigo
                Tener relaciones con el ex
                Tener relaciones con alguien del trabajo
                Acostarte con el ex de un amigo
                Pedirle nudes a alguien con quien sales
                Mandarle nudes a tu pareja
                Mandarle nudes a alguien que no conoces en persona
                Tener amigos con derechos
                Una relación abierta
                Un trío con tu pareja
                Un trío con dos desconocidos
                Ir a un bar swinger por curiosidad
                Ver porno teniendo pareja
                Ver porno con tu pareja
                Pagar una suscripción de OnlyFans
                Abrir un OnlyFans
                Fingir un orgasmo
                Pensar en otra persona en pleno acto
                Decir otro nombre en pleno acto
                Dormirte en pleno acto
                Contestar el celular en pleno acto
                Usar juguetes con tu pareja
                Regalarle un juguete sexual a un amigo
                Grabarte con tu pareja si los dos quieren
                Hacerlo en el carro
                Hacerlo en la playa
                Hacerlo en la casa de los suegros
                Hacerlo en la oficina
                Hacerlo en la cama de los papás
                Que los vecinos te oigan
                Que un roommate te encuentre en plena acción
                Ir a un motel a mediodía
                Pasar meses sin intimidad en pareja
                Esperar hasta el matrimonio
                Hablar de tu vida sexual con los amigos
                Hablar de sexo con los papás
                Escribirle a alguien solo para una noche
                Irte de madrugada sin despedirte
                No volver a escribir después de esa noche
                Salir con alguien 20 años mayor
                Ir a una playa nudista
                Bañarte con tu pareja y las luces prendidas
            """,
            situations = true, adults = true,
        ),
        tema(
            PARCHE, "El parche", "👯",
            """
                Pésimo bailarín|Rey de la pista
                Tacaño|Botaratas
                Tranquilo|Intenso
                Nada chismoso|Chismoso nivel experto
                No le comería ni un huevo frito|Chef de cinco estrellas
                Tímido|Alma de la fiesta
                Mal consejero|El mejor consejero
                Cero romántico|Romántico empedernido
                Despistado|No se le escapa nada
                No duraría ni una hora en una isla|Sería el rey de la isla
                Pésimo con la tecnología|Genio de la tecnología
                Desordenado|Psicorrígido del orden
                Nada dramático|Protagonista de novela
                Mal compañero de viaje|El mejor compañero de viaje
                No le contaría un secreto|Le contaría todos mis secretos
                Mal perdedor|El que mejor pierde
                Me gana en todo|Le gano en todo
                Se enoja por todo|No se enoja por nada
            """,
            "",
        ),
    )

    fun byId(id: String) = all.firstOrNull { it.id == id }

    /** Temas que salen por defecto: todos menos los de adultos. */
    val defaultIds: Set<String> = all.filter { !it.adults }.map { it.id }.toSet()
}

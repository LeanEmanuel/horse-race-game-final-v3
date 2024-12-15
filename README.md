<div align="center">

# 🏇 Carrera de caballos 🏇

¡Hola! 👋
Bienvenido a nuestro humilde proyecto. Una pequeña aplicación que te permite pasar un ratillo disfrutando de una carrera de caballos, como lo oyes, ¡y encima puedes hacer apuestas! Pero tranquilo.. no tienes que meter dinero, ni siquiera son monedas virtuales, son ¡CHIPS! 🍪
Ahora podrás disfrutar de una experiencia visual enriquecida, con animaciones, una interfaz gráfica interactiva y una jugabilidad más inmersiva. Nuestra aplicación en JavaFX lleva la "Carrera de Caballos" al siguiente nivel!



Lo que nació siendo un trabajo de clase, se ha convertido en todo un desafió grupal del que estamos super orgullosos, esperamos que disfrutéis de este pequeño trabajo.

</br>

### The Java Scrolls: Shadows of FX 🗡️📜<br>
<br>
<div>
  <img src="src/main/resources/readme-image/TheJavaScrolls_CodeAssasins.png" alt="Logo Grupo The Java Scrolls: Code Assasins" width="300">
</div>
<br>

<table>
  <tr>
    <td align="center">
        <img src= "src/main/resources/readme-image/Roger2.0.webp" alt="Mini Roger" width="80"></td>
      <td align="center">
        <img src= "src/main/resources/readme-image/Sammy2.0.webp" alt="Mini Sammy" width="80"></td>
      <td align="center">
        <img src= "src/main/resources/readme-image/Lean2.0.webp" alt="Mini Leandro" width="80"></td>
  </tr>
  <tr>
    <td>
      <a href="https://github.com/Roger486">
        <img src="https://img.shields.io/badge/Roger-Git?style=flat&logo=github&logoColor=white&labelColor=black&color=50e520&label=GitHub" alt="Badge">
      </a>
    </td>
    <td>
       <a href="https://github.com/SamuelStudying">
      <img src="https://img.shields.io/badge/Sammy-Git?style=flat&logo=github&logoColor=white&labelColor=black&color=50e520&label=GitHub" alt="Badge">
         </a>
    </td>
    <td>
      <a href="https://github.com/LeanEmanuel">
      <img src="https://img.shields.io/badge/Leandro-Git?style=flat&logo=github&logoColor=white&labelColor=black&color=50e520&label=GitHub" alt="Badge">
      </a>
    </td>
  </tr>
</table>

</br>

---

</br>

### **Descripción funcional del juego** 

</br>

### ***🏅 Objetivo:***<br>  
En esta versión de "Carrera de Caballos", los jugadores podrán disfrutar de una interfaz gráfica que simula visualmente la carrera de caballos. Cada turno, las cartas de la baraja española determinan qué caballo avanza o retrocede.
¡El primer caballo en cruzar la meta gana la carrera, y los jugadores ganadores obtienen sus recompensas! 


</br>

### **🚀 Instrucciones Básicas:**

<p align="center">
    
• ***[Inicio del juego]*** Crea tus jugadores (humanos y/o bots) desde la interfaz gráfica y asigna nombres o roles.<br><br>
• ***[Apuestas]*** Selecciona el caballo por el que deseas apostar y define el número de chips.<br><br>
• ***[Inicio de la carrera]*** Observa cómo los caballos avanzan o retroceden según las cartas.<br><br>
• ***[Trascurso]*** Se sacan cartas hasta encontrar un caballo ganador.<br><br>
• ***[Final de la carrera]*** Descubre quién ganó, revisa las clasificaciones y decide si deseas jugar otra carrera.<br><br>
</p>
  
### **📝 Reglas del juego:**<br>
<p align="center">
  
• ***Selección de jugadores humanos:*** mínimo un jugador humano y mínimo dos jugadores en total. El máximo de jugadores permitidos sumando humanos y bots es de 6.<br><br>
• ***Carrera por turnos:*** Cada ronda representa un turno en la carrera, donde se determina el caballo que se movera según el palo de la última carta tirada.<br><br>
• ***Movimiento de los caballos:*** El caballo que se corresponde con el palo de la última carta tirada avanza una casilla en el tablero. Si el turno es múltiplo de 5 se retrocede una casilla.<br><br>
• ***Ganador de la carrera:*** El primer caballo en llegar a la última casilla, se reparten las apuesta entre los jugadores que han ganado.<br><br>
  
### **✨ Características Principales:**<br>

<p align="center">
  
• ***Multijugador:*** Permite entre 2 y 6 jugadores.<br><br>
• ***Apuestas por carrera:*** Los jugadores eligen sus apuestas antes de iniciar la carrera.<br><br>
• ***Clasificación de jugadores:*** Los jugadores se clasifican según el bankroll acumulado tras cada carrera.<br><br>
• ***Narración de la carrera:*** La consola muestra mensajes narrativos, detallando movimientos y posiciones de los caballos en el tablero.<br><br>
• ***Dinámica de eliminación:*** Los jugadores que pierden todas sus fichas quedan eliminados del juego.<br><br>
• ***Interfaz gráfica:*** Experiencia visual mejorada con animaciones en tiempo rea.<br><br>
</p>
<br>

#### 🏁 Muestra de carrera 🏁

<div align="center">
  <img src="" alt="Gif Game Horse Race" width="800">
</div>

</br>

---

</br>

### **📊 Diagramas de Clases**

</br>

#### Main + MVC
![MVC](src/main/resources/readme-image/MVC.png)

</br>

#### CardsDeck
![CardsDeck](src/main/resources/readme-image/CardsDeck.png)

</br>

#### PlayerManager
![PlauerManager](src/main/resources/readme-image/PlayerManager.png)

</br>

---

</br>

### **⚙️ Descripción Técnica:**

<p align="center">
  
El proyecto está organizado en módulos para mantener el código ordenado, fácil de manejar y escalable. Cada módulo tiene una función clara dentro del juego de carreras de caballos,
y a continuación se detalla su propósito y cómo interactúan entre sí:
</p><br>

<p align="center">
  
**🕹 Módulo controller**<br><br>
`controllers`: Gestiona la lógica de interacción del usuario y la funcionalidad de cada vista en la interfaz gráfica. Contiene las siguientes clases principales:<br><br>
`WelcomeController`: Gestiona la pantalla de bienvenida y configuración inicial del juego.<br><br>
`PlayerCreationController`: Permite configurar los jugadores humanos y bots antes de la partida.<br><br>
`BettingController`: Maneja la lógica de apuestas y la validación de entradas del usuario.<br><br>
`RaceController`: Controla la carrera de caballos, incluyendo la lógica de movimiento y las animaciones.<br><br>
`FinishRaceController`: Muestra los resultados de la carrera, el ranking de jugadores y las recompensas.

</p><br>


</p><br>

<p align="center">
  
**🗃 Módulo model**<br><br>
El módulo `model` encapsula toda la lógica central del juego y sus componentes:<br><br>
`Board`: Gestiona el tablero y las posiciones de los caballos.<br><br>
`GameHorsesRace`: Controla el estado del juego y las reglas de movimiento.<br><br>
`PlayerManager`:  Administra jugadores, apuestas y el estado general.<br><br>
`model/deck`: Maneja las cartas del juego (Card, CardFace, CardSuit, FacedCard, NumeredCard).<br><br>
`model/player`: Define jugadores (Player, Human, Bot) y sus apuestas (Bet).<br><br>

</p><br>

<p align="center">
  
**🧰 Módulo utils:**<br><br>
Proporciona herramientas auxiliares:<br><br>
`JsonUtils`: Gestión de datos JSON.<br><br>
`StringManagement`: Utilidades para manejar textos.<br><br>
`ConsoleView`: Soporte auxiliar para pruebas en consola.<br><br>
</p></br>
    
<p align="center">
  
**👀 Módulo view:**<br><br>
`WelcomeView.fxml`: Pantalla de bienvenida.<br><br>
`PlayerCreationView.fxml`: Configuración de jugadores.<br><br>
`BettingView.fxml`: Vista para realizar apuestas.<br><br>
`RaceView.fxml`: Simulación visual de la carrera con animaciones.<br><br>
`FinishRaceView.fxml`: Visualización de resultados y clasificación.<br><br>
Además, los estilos personalizados se encuentran en archivos CSS dentro de `resources`, permitiendo una apariencia coherente y profesional.<br>
</p></br>

### 📁 Estructura de Directorios 📁

<table align="center" border="6px">
  <tr>
    <td>
      <pre>
📦 CarreraCaballos-JavaFX
 ┣ 📂 src
   ┣ 📜 Main.java
   ┣ 📂 controllers
   ┃ ┣ 📜 BettingController.java
   ┃ ┣ 📜 FinishRaceController.java
   ┃ ┣ 📜 PlayerCreationController.java
   ┃ ┣ 📜 RaceController.java
   ┃ ┗ 📜 WelcomeController.java
   ┣ 📂 exceptions
   ┃ ┗ 📜 GameExceptions.java
   ┣ 📂 model
   ┃ ┣ 📜 Board.java
   ┃ ┣ 📜 GameHorsesRace.java
   ┃ ┣ 📜 PlayerManager.java
   ┃ ┣ 📂 deck
   ┃ ┃ ┣ 📜 Card.java
   ┃ ┃ ┣ 📜 CardFace.java
   ┃ ┃ ┣ 📜 CardsDeck.java
   ┃ ┃ ┣ 📜 CardSuit.java
   ┃ ┃ ┣ 📜 FacedCard.java
   ┃ ┃ ┗ 📜 NumeredCard.java
   ┃ ┗ 📂 player
   ┃   ┣ 📜 Bet.java
   ┃   ┣ 📜 Bot.java
   ┃   ┣ 📜 Human.java
   ┃   ┗ 📜 Player.java
   ┗ 📂 utils
       ┣ 📜 ConsoleView.java
       ┣ 📜 JsonUtils.java
       ┗ 📜 StringManagement.java
 ┗ 📂 resources
     ┣ 📜 images/ (imágenes y animaciones)
     ┣ 📜 json/ (archivos JSON)
     ┣ 📜 fxml/ (archivos FXML)
     ┗ 📜 css/ (archivos de estilos)
      </pre>
    </td>
  </tr>
</table>

</br>

### 🛠️ Tecnologías y Herramientas 🛠️

</br>

<img alt="java" src="https://user-images.githubusercontent.com/25181517/117201156-9a724800-adec-11eb-9a9d-3cd0f67da4bc.png" width="80"/>
<img alt="javafx" src="https://www.qftest.com/fileadmin/Webdata/logos-icons/JavaFX.png" width="80"/>
<img alt="github" src="https://user-images.githubusercontent.com/25181517/192108374-8da61ba1-99ec-41d7-80b8-fb2f7c0a4948.png" width="80"/>
<img alt="junit" src="https://user-images.githubusercontent.com/25181517/117533873-484d4480-afef-11eb-9fad-67c8605e3592.png" width="80"/>
<img alt="javafx" src="https://www.qftest.com/fileadmin/Webdata/logos-icons/JavaFX.png" width="80"/>
<img alt="ide" src="https://user-images.githubusercontent.com/25181517/192108890-200809d1-439c-4e23-90d3-b090cf9a4eea.png" width="80"/><br>
<br><br>

<p>
  Integrantes:
  Roger Navarro, 
  Samuel Mateos, 
  Leandro Struni</br>
</p>
</div>

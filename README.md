# Centro Excursionista Carlemany · Grupo 1

Aplicación de consola en Java para inscribir participantes, consultar una expedición, confirmar que cuenta con alpinista y médico registrar el resultado de cima de cada alpinista, consultar quién ha hecho cima en cada montaña y ver el historial de cada persona. Incluye el [diagrama de clases](modelo/Dominio.pdf) y su [fuente PlantUML](modelo/Dominio.puml).

## Compilar y ejecutar

Necesitas un JDK 17 o posterior. Desde la raíz del repositorio, en macOS o Linux:

```sh
mkdir -p clases
javac --release 17 -encoding UTF-8 -d clases src/cec/*.java
java -cp clases cec.Main ensayo-01.txt
```

En PowerShell:

```powershell
New-Item -ItemType Directory -Force clases
$fuentes = (Get-ChildItem src/cec/*.java).FullName
javac --release 17 -encoding UTF-8 -d clases $fuentes
java -cp clases cec.Main ensayo-01.txt
```

Para generar el JAR que se utiliza en la demo, ejecuta después de compilar:

```sh
jar --create --file cec.jar --main-class cec.Main -C clases .
java -jar cec.jar ensayo-01.txt
```

Usa un nombre de archivo nuevo para cada ensayo desde cero. Vuelve a abrir el mismo archivo para recuperar las participaciones y los resultados guardados.

## Recorrido en directo

El [guion del vídeo 1 para Pau y Jonatan](docs/guion-video-1.md) reparte los turnos, las órdenes de la demo y la explicación del UML y del código.

Escribe una orden por línea. Los datos son ficticios: MT1 es el Comapedrosa y MT2 la Pica d'Estats. E01 y E02 son dos salidas al Comapedrosa y E03 una a la Pica d'Estats. A01 es Laia Rius, M01 es Nil Soler y A02 es Ona Vidal. Estas fichas vienen precargadas.

| Orden | Qué observar |
| --- | --- |
| LISTA E01 | Salida abierta sin participantes. |
| ALTA E01 A01 | Laia queda inscrita. |
| CONFIRMAR E01 | Operación rechazada porque falta el médico. |
| ALTA E01 M01 | Nil queda inscrito. |
| CONFIRMAR E01 | Expedición confirmada con dos participantes. |
| CIMA E01 A01 SI | Se guarda la cima de Laia en E01. También se admite NO para un intento sin cima. |
| LISTA E01 | Laia consta con cima alcanzada. Para Nil aparece «no aplica». |
| CIMAS MT1 | Laia aparece como alpinista con cima en el Comapedrosa. |
| HISTORIAL M01 | Nil aparece en E01. |
| SALIR | Finaliza la consola. |

Al reiniciar con el mismo archivo, LISTA E01 debe reproducir el resultado. LISTA E02 debe seguir vacía. AYUDA muestra de nuevo los identificadores y órdenes disponibles.

## Qué se defiende

RF08 inscribe participantes. RF09 lista las personas de una salida. RF10 registra el resultado individual en la expedición seleccionada. RF11 lista los alpinistas que han hecho cima en una montaña. RF12 muestra el historial de una persona. RF13 comprueba la presencia de ambos perfiles y confirma. RF13 procede de la propuesta del grupo de la actividad 2 y queda pendiente de validación por el CEC. El catálogo, los perfiles y las salidas están precargados. La edición del catálogo queda para otra iteración.

El modelo sitúa el resultado en Participacion para conservar resultados independientes cuando una misma persona vuelve a la misma montaña. Como decisión del prototipo, la confirmación cierra las inscripciones y abre el registro de resultados. Estos pueden corregirse repitiendo CIMA. El archivo de texto guarda solo operaciones aceptadas. Al volver a abrirlo, el programa las reproduce sobre las fichas iniciales. Funciona como prototipo local para una persona usuaria y no admite dos consolas sobre el mismo archivo.

## Correspondencia con el código

| Evidencia | Dónde verla |
| --- | --- |
| Primera navegabilidad | Expedicion.participantes() devuelve una copia del conjunto de inscripciones. Main recorre esa colección en LISTA. |
| Segunda navegabilidad | Participacion.persona() devuelve la referencia que usa LISTA para obtener nombre y perfil. |
| Multiplicidad 0..* | Expedicion crea un mapa vacío y añade una participación por persona. La clave impide duplicados. |
| Multiplicidad 1 | Participacion exige un titular mediante Objects.requireNonNull y lo guarda en un campo final. |
| Herencia y polimorfismo | Expedicionario declara rol() y puedeHacerCima(). Alpinista y Medico los sobrescriben. Participacion llama a puedeHacerCima() sobre una referencia de tipo base sin saber si es alpinista o médico. Expedicion.incluye() hace lo mismo con rol(). |
| Contrato de operación | Expedicion.confirmar() documenta PRE, POST y RETURN. Las comprobaciones preceden al cambio de estado. |

## Ejecutar las pruebas

Con las clases de la aplicación compiladas:

```sh
javac --release 17 -encoding UTF-8 -cp clases -d clases pruebas/PruebaDominio.java
java -cp clases cec.PruebaDominio
```

La prueba comprueba la confirmación de las salidas, el rechazo de duplicados la independencia de los resultados de una persona en dos expediciones, las cimas por montaña y el historial. El [recorrido de ejemplo](pruebas/recorrido.txt) contiene las órdenes que pueden introducirse en la consola.

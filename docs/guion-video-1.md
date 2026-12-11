# Vídeo 1 · Defensa técnica del Centro Excursionista Carlemany

**Grupo 1 · Pau Escolà Barba y Jonatan Valverde Aycart · Duración prevista: 6 min 30 s de los 7 min disponibles.**

Antes de grabar, Pau prepara el JAR siguiendo el [README](../README.md) y abre una terminal en la raíz del proyecto. Jonatan deja abiertos el [diagrama de clases](../modelo/Dominio.pdf) y los archivos Java enlazados más abajo. Las frases entre comillas son para decir en voz alta.

## 0:00–0:25 · Pau · Presentación

«Hola, somos Pau y Jonatan, del grupo 1. Para el Centro Excursionista Carlemany hemos preparado una aplicación en Java. Os enseñaré cómo organizamos una salida al Comapedrosa, desde que apuntamos a la primera persona hasta que registramos si ha hecho cima, y cómo el centro consulta después esos datos. Luego, Jonatan enseñará cómo se refleja todo esto en el diagrama y en el código.»

## 0:25–2:50 · Pau · Demostración en la terminal

Arranca con `java -jar cec.jar grabacion-01.txt`. Usa un nombre de archivo nuevo en cada toma para que la salida empiece vacía. Escribe las órdenes de una en una y deja visible cada respuesta mientras la comentas.

| Escribe | Qué decir al ver la respuesta |
| --- | --- |
| `LISTA E01` | «Esta es la salida E01 al Comapedrosa. Ya está creada, está abierta y todavía no hay nadie apuntado.» |
| `ALTA E01 A01` | «Apunto a Laia Rius, que participa como alpinista. Su ficha ya existe, así que para inscribirla basta con indicar la salida y su identificador.» |
| `CONFIRMAR E01` | «¿Podemos confirmar ya la salida? Con la regla que propusimos para este prototipo, hace falta al menos un alpinista y un médico. El programa nos avisa de que falta uno de los perfiles y deja la lista abierta.» |
| `ALTA E01 M01` | «Ahora apunto a Nil Soler, el médico. Seguimos trabajando sobre la misma salida.» |
| `CONFIRMAR E01` | «Repito la misma orden. Ahora sí: la expedición queda confirmada y la consola indica que hay dos participantes.» |
| `CIMA E01 A01 SI` | «Después de la excursión registramos que Laia ha alcanzado la cima. Indicamos tanto a la persona como la salida, porque Laia puede volver a esta montaña otro día.» |
| `LISTA E01` | «Aquí se ve el resultado. Junto a Laia aparece “cima alcanzada”. Junto a Nil aparece “no aplica”, porque solo registramos la cima de los alpinistas.» |
| `CIMAS MT1` | «Ahora la pregunta del centro: ¿quién ha subido el Comapedrosa? Esta consulta recorre todas las salidas a esa montaña y muestra a Laia una sola vez.» |
| `HISTORIAL M01` | «Y desde el punto de vista de una persona: el historial de Nil muestra en qué salidas ha participado.» |
| `SALIR` | «Jonatan, imagina que Laia vuelve al Comapedrosa el mes que viene y se da la vuelta antes de llegar. ¿Cómo guardamos los dos resultados?» |

## 2:50–3:25 · Jonatan · Diagrama de clases

En el [diagrama](../modelo/Dominio.pdf), señala primero `Expedicion`, después `Participacion` y por último `Expedicionario`.

«Cada salida tiene sus propias participaciones. Esta de aquí une a Laia con la primera salida y guarda que hizo cima. Para la segunda salida tendremos otra participación de Laia, con su propio resultado. El rombo junto a Expedicion indica que esas participaciones pertenecen a esa salida. Arriba está la consola, que lee las órdenes y guarda los cambios en un archivo. Vamos a seguir en Java el mismo camino que acaba de recorrer Pau al pedir la lista.»

## 3:25–4:55 · Jonatan · Del UML al código

| Enseña en pantalla | Qué decir |
| --- | --- |
| **1. Sentido de la primera flecha.** [Bucle de LISTA](../src/cec/Main.java#L55-L61) | «Partimos de una expedición. Esta llamada a `participantes()` nos da sus inscripciones y el bucle las recorre. Es la flecha que va de Expedicion a Participacion.» |
| **2. Sentido de la segunda flecha.** [Acceso al titular](../src/cec/Participacion.java#L5-L15) | «Desde cada participación llamamos a `persona()`. Eso nos lleva a la ficha de su titular. Así la consola obtiene el nombre de Laia y puede mostrarlo junto al resultado de esta salida.» |
| **3. Multiplicidad 0..*.** [Mapa e inscripción](../src/cec/Expedicion.java#L12-L31) | «¿Cuántas participaciones admite una salida? El mapa empieza vacío, como vimos en la primera consulta, y va creciendo con cada alta. Usamos el identificador de la persona como clave para evitar apuntarla dos veces a la misma salida.» |
| **4. Multiplicidad 1.** [Constructor de Participacion](../src/cec/Participacion.java#L6-L12) | «Fijaos ahora en el 1 junto a Expedicionario: cada participación tiene exactamente un titular. El constructor exige una persona con `requireNonNull` y la referencia es `final`, así que esa inscripción queda ligada a la misma persona.» |
| **5. Herencia y polimorfismo.** [Expedicionario](../src/cec/Expedicionario.java), [Alpinista](../src/cec/Alpinista.java), [Medico](../src/cec/Medico.java) y [uso en Participacion](../src/cec/Participacion.java#L9-L22) | «Alpinista y Medico heredan de Expedicionario y cada uno implementa `puedeHacerCima()`: el alpinista devuelve verdadero y el médico, falso. Participacion no pregunta qué tipo de persona tiene; solo llama al método y Java ejecuta la versión que corresponde. Por eso Laia empieza con la cima pendiente y Nil con “no aplica”.» |

## 4:55–5:45 · Jonatan · Contrato de confirmar()

Abre el [método completo](../src/cec/Expedicion.java#L38-L51). Señala primero las comprobaciones, después la asignación y al final el `return`.

«Volvamos a los dos intentos de Pau. La **precondición** es que la lista esté abierta y haya al menos un alpinista y un médico. La primera vez faltaba Nil, así que el método lanzó una excepción antes de cambiar el estado. Por eso Pau pudo inscribirlo y volver a intentarlo.

»La segunda vez sí se cumplía. La **postcondición** es que la expedición queda confirmada y conserva las mismas personas y sus resultados. El **valor de retorno** es el número de participantes: el dos que habéis visto en la terminal.»

## 5:45–6:30 · Jonatan · Conclusiones técnicas

Deja a la vista las [comprobaciones de cima en la prueba de dominio](../pruebas/PruebaDominio.java#L34-L46).

«Lo que más nos costó fue decidir dónde guardar la cima. Si estuviera en la ficha de Laia, su segunda salida borraría la primera; el diagrama nos mostró que pertenece a su participación, y una prueba con dos salidas lo confirma. Del código mejoraríamos el alta de montañas y personas desde la consola y una copia de seguridad del archivo. Lo aprendido nos sirve para cualquier proyecto: modelar antes de programar nos dio casos concretos que convertimos en pruebas. Nuestra experiencia: un diseño pequeño y bien pensado es más fácil de explicar y de mantener. Gracias.»

Tras el ensayo, ajustad la última frase a vuestra experiencia real si no os representa.

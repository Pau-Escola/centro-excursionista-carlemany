# Vídeo 1 · Defensa técnica del Centro Excursionista Carlemany

**Grupo 1 · Pau Escolà Barba y Jonatan Valverde Aycart · Duración prevista: 6 min 20 s de los 7 min disponibles.**

Antes de grabar, Pau prepara el JAR siguiendo el [README](../README.md) y abre una terminal en la raíz del proyecto. Jonatan deja abiertos el [diagrama de clases](../modelo/Dominio.pdf) y los archivos Java enlazados más abajo. Las frases entre comillas son para decir en voz alta.

## 0:00–0:25 · Pau · Presentación

«Hola, somos Pau y Jonatan, del grupo 1. Para el Centro Excursionista Carlemany hemos preparado una aplicación en Java. Os enseñaré cómo organizamos una salida al Comapedrosa, desde que apuntamos a la primera persona hasta que registramos si ha hecho cima. Después, Jonatan enseñará cómo se refleja esa misma salida en el diagrama y en el código.»

## 0:25–2:30 · Pau · Demostración en la terminal

Arranca con `java -jar cec.jar grabacion-01.txt`. Usa un nombre de archivo nuevo en cada toma para que la salida empiece vacía. Escribe las órdenes de una en una y deja visible cada respuesta mientras la comentas.

| Escribe | Qué decir al ver la respuesta |
| --- | --- |
| `LISTA E01` | «Esta es la salida E01 al Comapedrosa. Ya está creada, está abierta y todavía no hay nadie apuntado.» |
| `ALTA E01 A01` | «Apunto a Laia Rius, que participa como alpinista. Su ficha ya existe, así que para inscribirla basta con indicar la salida y su identificador.» |
| `CONFIRMAR E01` | «¿Podemos confirmar ya la salida? Con la regla que propusimos para este prototipo, hace falta al menos un alpinista y un médico. El programa nos avisa de que falta uno de los perfiles y deja la lista abierta.» |
| `ALTA E01 M01` | «Ahora apunto a Nil Soler, el médico. Seguimos trabajando sobre la misma salida.» |
| `CONFIRMAR E01` | «Repito la misma orden. Ahora sí: la expedición queda confirmada y la consola indica que hay dos participantes.» |
| `CIMA E01 A01 SI` | «Después de la excursión registramos que Laia ha alcanzado la cima. Indicamos tanto a la persona como la salida, porque Laia puede volver a esta montaña otro día.» |
| `LISTA E01` | «Aquí se ve el resultado. Junto a Laia aparece “cima alcanzada”. Junto a Nil aparece “no aplica”, porque en esta aplicación solo registramos la cima de los alpinistas.» |
| `SALIR` | «Jonatan, imagina que Laia vuelve al Comapedrosa el mes que viene y se da la vuelta antes de llegar. ¿Cómo guardamos los dos resultados?» |

## 2:30–3:10 · Jonatan · Diagrama de clases

En el [diagrama](../modelo/Dominio.pdf), señala primero `Expedicion`, después `Participacion` y por último `Expedicionario`.

«Cada salida tiene sus propias participaciones. Esta de aquí une a Laia con la primera salida y guarda que hizo cima. Para la segunda salida tendremos otra participación de Laia, con su propio resultado. Así podemos consultar qué pasó cada día aunque coincidan la persona y la montaña. El rombo junto a Expedicion indica que esas participaciones pertenecen a esa salida. Vamos a seguir en Java el mismo camino que acaba de recorrer Pau al pedir la lista.»

## 3:10–4:45 · Jonatan · Del UML al código

| Enseña en pantalla | Qué decir |
| --- | --- |
| **1. Sentido de la primera flecha.** [Bucle de LISTA](../src/cec/Main.java#L53-L59) | «Partimos de una expedición. Esta llamada a `participantes()` nos da sus inscripciones y el bucle las recorre. Es la flecha que va de Expedicion a Participacion.» |
| **2. Sentido de la segunda flecha.** [Acceso al titular](../src/cec/Participacion.java#L5-L15) | «Desde cada participación llamamos a `persona()`. Eso nos lleva a la ficha de su titular. Así la consola obtiene el nombre de Laia y puede mostrarlo junto al resultado de esta salida.» |
| **3. Multiplicidad 0..*.** [Mapa e inscripción](../src/cec/Expedicion.java#L12-L30) | «¿Cuántas participaciones admite una salida? El mapa empieza vacío, como vimos en la primera consulta, y va creciendo con cada alta. Usamos el identificador de la persona como clave para evitar apuntarla dos veces a la misma salida.» |
| **4. Multiplicidad 1.** [Constructor de Participacion](../src/cec/Participacion.java#L6-L11) | «Fijaos ahora en el 1 junto a Expedicionario: cada participación tiene exactamente un titular. El constructor exige una persona con `requireNonNull` y la referencia es `final`, así que esa inscripción queda ligada a la misma persona.» |
| **5. Herencia y polimorfismo.** [Expedicionario](../src/cec/Expedicionario.java), [Alpinista](../src/cec/Alpinista.java), [Medico](../src/cec/Medico.java) y [llamada a rol()](../src/cec/Expedicion.java#L33-L35) | «Alpinista y Medico heredan de Expedicionario. Los dos implementan `rol()`. Aquí, al comprobar si la salida incluye un perfil, hacemos la misma llamada para todos. Java ejecuta la versión de Alpinista para Laia y la de Medico para Nil. Eso es el polimorfismo que usamos al confirmar.» |

## 4:45–5:40 · Jonatan · Contrato de confirmar()

Abre el [método completo](../src/cec/Expedicion.java#L37-L50). Señala primero las comprobaciones, después la asignación y al final el `return`.

«Volvamos a los dos intentos de Pau. La **precondición** es que la lista esté abierta y haya al menos un alpinista y un médico. La primera vez faltaba Nil, así que el método lanzó una excepción antes de cambiar el estado. Por eso Pau pudo inscribirlo y volver a intentarlo.

»La segunda vez sí se cumplía la precondición. La **postcondición** es que la expedición queda confirmada y conserva las mismas personas y sus resultados. El **valor de retorno** es el número de participantes. Aquí devuelve el entero dos, que es la cifra que habéis visto en la terminal.»

## 5:40–6:20 · Jonatan · Conclusión

«La decisión que más condiciona el diseño es dónde guardar la cima. Si la guardásemos en la ficha de Laia, su segunda salida podría sobrescribir la primera. El diagrama nos ayudó a ver que el resultado pertenece a su participación. Lo comprobamos con una prueba que inscribe a Laia en dos salidas al Comapedrosa: en una alcanza la cima y en la otra se queda a medio camino. Los dos resultados se conservan.

»Si continuáramos el proyecto, añadiríamos una copia de seguridad del archivo local para poder recuperar las inscripciones si se daña. Gracias.»

Para el cierre, deja a la vista las [dos comprobaciones de cima en la prueba de dominio](../pruebas/PruebaDominio.java#L34-L42).

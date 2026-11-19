# UD 2.- Pràctica BiblioTech Solutions
## Objectiu
L'objectiu principal d'aquest encàrrec és crear un programa robust i altament segur, capaç de gestionar de forma automatitzada el catàleg de llibres, autors, usuaris i el control crític de préstecs.

Com a resposta als requisits de l'empresa, aquest projecte s'ha de executar sota els estàndards més estrictes, dividint el desenvolupament en tres TASQUES clarament diferenciades i documentades pas a pas:


### TASCA 1: Disseny de la base de dades.
S'ha de crear  un model relacional optimitzat on s'han blindat les regles de negoci directament en el motor de la base de dades. Mitjançant restriccions *CHECK, UNIQUE, NOT NULL* i lògica de dates, es garanteix de forma nativa que no es registrin menors d'edat, que no es dupliquin codis ISBN ni correus, i que les devolucions siguin cronològicament coherents, entre altres.


### TASCA 2: Aplicació Java.
S'ha de programar una interfície de control orientada a objectes en Java que encapsula un CRUD complet. Aquest mòdul conté l'automatització de procediments emmagatzemats per optimitzar el rendiment del servidor, així com una arquitectura de transaccions assegurada (ACID) per a la creació de préstecs, garantint que si falla l'actualització de l'estoc o el registre del préstec, el sistema executi un ROLLBACK per evitar la corrupció de dades.


### TASCA 3: Seguretat i robustesa.
En compliment de les directrius de ciberseguretat de BiblioTech Solutions, cal detectar vulnerabilitats d'injecció de codi (SQL Injection). Cal fer servir consultes dinàmiques i  verificar que el programa és immune a atacs externs i errors en temps d'execució.


## Detalls
### TASCA 1.- Creació de la base de dades
Crear una base de dades per gestionar una biblioteca. Com a mínim conté:
#### &emsp; 1. Taula d'autors (autors)
&emsp;&emsp;Guarda la informació de les persones que escriuen els llibres. Cal crear un identificador únic (ID), el nom de l'autor (obligatori, no pot ser nul) i la seva nacionalitat (si es deixa buida, el sistema hi posa 'Desconeguda' per defecte).


#### &emsp; 2. Taula de llibres (llibres)
&emsp;&emsp;Guarda el catàleg de llibres que té la biblioteca. Té un ID propi, el títol, l'ISBN (obligatori i únic, no hi pot haver dos llibres iguals), l'any de publicació (controlat perquè no sigui del futur) i una clau que el connecta amb el seu Autor.

#### &emsp; 3. Taula d'usuaris (usuaris)
&emsp;&emsp;Guarda les dades de la gent que està llogant llibres. Té un ID propi, el nom, el correu electrònic (obligatori i únic), la data de registre (si no es posa, agafa la d'avui automàticament) i la data de naixement (amb una restricció on el motor de la base de dades comprova que l'usuari sigui major d'edat).


#### &emsp; 4. Taula de  préstecs (prestecs)
&emsp;&emsp;És el document o "tiquet" principal que diu qui fa el préstec i quan. Té un ID del préstec, la data en què es demana, l'estat actual ('Actiu', 'Retornat' o 'Retardat', començant sempre com a 'Actiu') i una connexió obligatòria amb l'Usuari que s'emporta els llibres.

#### &emsp; 5. Detall del préstec (detalls_prestec)
&emsp;&emsp;Permet que en un sol registre de préstec  hi pugui haver més d'un llibre a la vegada (com les línies d'un tiquet de la compra). Cal implementar la relació amb el Préstec, una connexió amb el Llibre concret que s'emporta, la data de devolució prevista i la data real (controlant que no es pugui retornar un llibre abans de demanar-lo).

#### &emsp; 6. La taula històric (historic_moviments)
&emsp;&emsp;És una taula d'auditoria de només lectura (només rep INSERTs). La seva funció no és guardar l'estat actual de la biblioteca, sinó registrar el passat: una llista cronològica de absolutament tot el que ha passat amb els llibres.


&emsp;&emsp;A nivell de ciberseguretat i control intern d'una empresa, és vital perquè si un llibre desapareix o les dades es corrompen, l'auditor pot mirar aquesta taula i saber exactament el dia, l'hora i l'acció que es va fer.\
Què conté aquesta taula?
- ID de moviment: Un identificador automàtic per a cada registre.
- ID del llibre: Quin llibre s'ha mogut.
- Tipus de moviment: Una etiqueta que indica clarament què ha passat (per exemple: 'PRÉSTEC' o 'DEVOLUCIÓ').
- Data i Hora: El moment exacte del sistema en què s'ha fet l'acció (TIMESTAMP automàtic).

#### Restriccions del negoci
&emsp;&emsp;Aplica correctament totes les restriccions del negoci: Claus primàries, Claus foranes, NOT NULL, UNIQUE, CHECK, DEFAULT.

- Cada taula ha de tenir el seu propi identificador de taula.
- Els usuaris han de ser majors d´edad
- Dos llibres no poden tenir el mateix ISBN.  A més, l'ISBN no pot ser nul.
- El camp del correu electrònic ha de ser únic i obligatori.
- Si no s'especifica la data de registre d'un usuari, s'ha d'assignar automàticament la data actual del sistema.
- L'any de publicació no pot ser superior a l'any actual.
- El nom de l'autor no pot ser nul.
- Si no s'indica la nacionalitat de l'autor, s'ha de desar com a 'Desconeguda'.
- La data de devolució d'un préstec no pot ser anterior a la data en què es va realitzar el préstec (data_prestec).
- Estat del préstec: El camp estat només pot admetre tres valors: 'Actiu', 'Retornat' o 'Retardat'. Per defecte, tot nou préstec comença com a 'Actiu'.
- Un préstec ha d'estar vinculat obligatòriament a un usuari existent i a un llibre existent.



<br>

### TASCA 2.-El programa 
Crea els objectes java necessaris per poder fer el CRUD a cada taula. Es recomana escriure el codi dintre classes java que tinguin el mateix nom que la seva corresponent taula sempre que sigui posible.\
\
Crea el següent menú:

#### &emsp; Pulsa 1 - SELECT
&emsp;&emsp;Mostrar tots els llibres publicats després d’una certa data.


#### &emsp; Pulsa 2- INSERT
&emsp;&emsp;Inserir llibres nous.

#### &emsp; Pulsa 3 - UPDATE
&emsp;&emsp;Modificar l'autor d'un llibre a partir del seu id


#### &emsp; Pulsa 4 -DELETE
&emsp;&emsp;Eliminar un llibre determinat pel seu identificador.


#### &emsp; Pulsa 5- Llistat de préstecs
&emsp;&emsp;Mostrar un llistat de préstecs realitzats amb  el títol de llibre, el nom de l'autor i la persona que té el llibre.

#### &emsp; Pulsa 6- Llistats per autor
&emsp;&emsp;Mostrar un llistat amb el nombre de llibres de cada autor.

#### &emsp; Pulsa 7 - buscarPerAutor
&emsp;&emsp;Implementar un mètode: List<Llibre> buscarPerAutor(String autor)


#### &emsp; Pulsa 8-  Executa un procediment
&emsp;&emsp;Crear un procediment que permeti consultar els llibres d'un autor i executar-lo des de Java mitjançant *CallableStatement*.

#### &emsp; Pulsa 9- Crea un préstec
&emsp;&emsp;Cal implementar una operació de préstec mitjançant transaccions: \
&emsp;&emsp;&emsp;&emsp;1. Crear préstec. \
&emsp;&emsp;&emsp;&emsp;2. Actualitzar disponibilitat del llibre. \
&emsp;&emsp;&emsp;&emsp;3. Confirmar transacció. \

&emsp;&emsp;Si alguna operació falla: ROLLBACK \

&emsp;&emsp;Quan el  usuari premi la Opció 9 del menú ("Crea un préstec"), Java no guardarà les dades immediatament a la base de dades. El procés funciona així: \

&emsp;&emsp;&emsp;&emsp;1. Obertura de la transacció:\
&emsp;&emsp;&emsp;&emsp;2. Pas A (Crear el tiquet): S'insereix la capçalera del préstec indicant quin usuari el fa.\
&emsp;&emsp;&emsp;&emsp;3. Pas B (Afegir els llibres): Per a cada llibre que s'emporta l'usuari, s'afegeix una línia a la taula de detalls.\
&emsp;&emsp;&emsp;&emsp;4. Pas C (Actualitzar el llibre ): Es modifica la taula de llibres per marcar-los com a "No disponibles" perquè ningú més els pugui agafar.\
&emsp;&emsp;&emsp;&emsp;5. Actualitzar l’històric.








### TASCA 3. Seguretat per evitar la SQL Injection
Comprova que en el teu programa no es poden fer injeccions de codi SQL. Explica les mesures de seguretat que s'han implementat.
Objectiu:

- Identificar  problemes.
- Explicar per què es produeix.
- Aplicar una solució segura.

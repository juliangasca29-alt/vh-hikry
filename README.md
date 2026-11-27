# EncantamientosInfinitos

Plugin para **Paper 26.3**. Cada vez que un jugador usa una herramienta o una armadura para lo que está hecha,
el objeto gana un encantamiento aleatorio de los que le son aplicables. Si ya lo tiene, sube un nivel.
No usa el límite de nivel de vanilla (el máximo real es 255, el límite del propio juego).

| Objeto | Se encanta cuando... |
|---|---|
| Pico, hacha, pala, azada, tijeras | rompes un bloque para el que sirven |
| Azada, hacha, pala | aras, pelas un tronco o haces un camino |
| Espada, hacha, maza, lanza, tridente | golpeas a una criatura |
| Arco, ballesta | disparas |
| Tridente | lo lanzas |
| Caña de pescar | pescas algo |
| Tijeras | esquilas |
| Mechero | enciendes fuego |
| Escudo | bloqueas un golpe |
| Armadura y élitros | recibes daño que la armadura afecta |

Ajustes en `plugins/EncantamientosInfinitos/config.yml`: nivel máximo, maldiciones, conflictos, modo creativo,
mensajes, pausa de la armadura y lista de encantamientos desactivados.

Comando (OP): `/encantamientos [estado|activar|desactivar|recargar]`. Alias `/ench`.
Permiso `encantamientos.usar` (por defecto todos): quien no lo tenga no recibe la mecánica.

## Compilar

JDK 25: `gradle build`. El `.jar` queda en `build/libs/`.
O sube el contenido de la carpeta a GitHub y usa el flujo `.github/workflows/build.yml`.

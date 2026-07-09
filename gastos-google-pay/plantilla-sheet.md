# Plantilla del Google Sheet

Esta es la estructura que debe tener tu hoja de cálculo. Créala **antes** de pegar el
script (README paso 1).

Ve a [sheets.new](https://sheets.new) para crear una hoja nueva y ponle un nombre, por
ejemplo **"Mis Gastos Google Pay"**.

---

## Pestaña 1: `Gastos`

Renómbrala a `Gastos` (doble clic en la pestaña de abajo). En la **fila 1** escribe estos
encabezados, uno por columna (de A a F):

| A | B | C | D | E | F |
|---|---|---|---|---|---|
| Fecha | Monto | Comercio | Categoría | Notas | Texto original |

> El script escribe las filas en **este mismo orden**. No cambies el orden de las columnas.
> La columna **Notas** queda vacía; es tuya para escribir a mano lo que quieras.

**Recomendado:** selecciona la columna **B (Monto)** → menú `Formato` → `Número` →
`Moneda`, para que se vea `$45.00`.

---

## Pestaña 2: `Resumen`

Crea una segunda pestaña (botón **+** abajo a la izquierda) y llámala `Resumen`. Pega esto
empezando en la celda **A1**:

| A (Categoría) | B (Total) |
|---|---|
| Gastos hormiga | `=SUMIF(Gastos!$D:$D, A2, Gastos!$B:$B)` |
| Comida | `=SUMIF(Gastos!$D:$D, A3, Gastos!$B:$B)` |
| Super | `=SUMIF(Gastos!$D:$D, A4, Gastos!$B:$B)` |
| Otros | `=SUMIF(Gastos!$D:$D, A5, Gastos!$B:$B)` |
| Revisar | `=SUMIF(Gastos!$D:$D, A6, Gastos!$B:$B)` |
| **TOTAL** | `=SUM(B2:B6)` |

> Escribe los nombres de categoría en la columna A **exactamente igual** a como los usa el
> script: `Gastos hormiga`, `Comida`, `Super`, `Otros`, `Revisar`.

### Total del mes en curso (opcional)

En la celda **A9** escribe `Gasto del mes actual` y en **B9** pega:

```
=SUMPRODUCT((YEAR(Gastos!$A$2:$A$100000)=YEAR(TODAY()))*(MONTH(Gastos!$A$2:$A$100000)=MONTH(TODAY()))*Gastos!$B$2:$B$100000)
```

### Total de gastos hormiga del mes (opcional)

En **A10** escribe `Gastos hormiga del mes` y en **B10** pega:

```
=SUMPRODUCT((Gastos!$D$2:$D$100000="Gastos hormiga")*(YEAR(Gastos!$A$2:$A$100000)=YEAR(TODAY()))*(MONTH(Gastos!$A$2:$A$100000)=MONTH(TODAY()))*Gastos!$B$2:$B$100000)
```

> Nota: para que las fórmulas de mes funcionen, la columna A debe interpretarse como fecha.
> El script guarda la fecha como texto `2026-07-09 14:30:00`; Google Sheets normalmente lo
> reconoce como fecha automáticamente. Si no, selecciona la columna A → `Formato` → `Número`
> → `Fecha y hora`.

---

## Cómo exportar a Excel o PDF

Cuando quieras tu archivo:

- **Excel:** menú `Archivo` → `Descargar` → `Microsoft Excel (.xlsx)`.
- **PDF:** menú `Archivo` → `Descargar` → `Documento PDF (.pdf)`.

Los datos se siguen guardando solos en la nube; exportar solo genera una copia.

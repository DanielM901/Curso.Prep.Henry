# Reglas de categorización

El script decide la categoría buscando **palabras clave** dentro del nombre del comercio y
del texto de la notificación. Las reglas se evalúan **en orden**: la primera categoría que
tenga una palabra que aparezca, gana.

Estas mismas listas están dentro de `apps-script/Codigo.gs` en la constante `CATEGORIAS`.
Si quieres agregar un comercio, edítalo **en el script** (es el que manda) y, si gustas,
apúntalo también aquí para tenerlo documentado.

> Consejo: escribe las palabras clave **en MAYÚSCULAS y sin acentos**. El script ignora
> mayúsculas/minúsculas y tildes al comparar, así que `oxxo`, `OXXO` y `Oxxo` funcionan igual.

---

## 1. Gastos hormiga  🐜
Compras chicas y frecuentes (tienditas de conveniencia, café, snacks).

`OXXO`, `7-ELEVEN`, `7 ELEVEN`, `SEVEN`, `CIRCLE K`, `CIRCLEK`, `KIOSKO`, `TIENDA`,
`ABARROTES`, `MISCELANEA`, `STARBUCKS`, `CAFE`, `COFFEE`, `SNACK`, `DULCE`, `EXTRA`,
`MODELORAMA`

## 2. Super  🛒
Despensa / compras grandes de supermercado.

`WALMART`, `BODEGA AURRERA`, `AURRERA`, `SORIANA`, `CHEDRAUI`, `HEB`, `H-E-B`, `LA COMER`,
`CITY MARKET`, `FRESKO`, `SUPERAMA`, `COSTCO`, `SAMS`, `SAM'S`, `MERCADO`, `SUPERMERCADO`,
`SUPER`

## 3. Comida  🍔
Restaurantes y comida a domicilio.

`UBER EATS`, `UBEREATS`, `RAPPI`, `DIDI FOOD`, `DIDIFOOD`, `RESTAURANTE`, `MCDONALD`,
`BURGER`, `KFC`, `DOMINO`, `PIZZA`, `TACOS`, `TAQUERIA`, `FONDA`, `VIPS`, `TOKS`, `SUSHI`,
`SANBORNS`, `WINGS`, `SUBWAY`, `CARLS`

## 4. Otros
Todo lo que **no** coincida con las categorías anteriores cae aquí automáticamente.

## Revisar
No es una categoría de gasto: el script marca `Revisar` cuando **no pudo extraer el monto o
el comercio** del texto. Cuando veas una fila así, corrígela a mano en el Sheet y, si el
comercio se repite, agrégalo a la lista de arriba para que la próxima vez se clasifique solo.

---

## Cómo agregar un comercio nuevo (ejemplo)

Supón que compras seguido en "La Michoacana" y quieres que sea **Gastos hormiga**:

1. Abre `apps-script/Codigo.gs` en el editor de Apps Script.
2. Busca el bloque `nombre: 'Gastos hormiga'`.
3. Dentro de `claves: [...]` agrega `'MICHOACANA'` (en mayúsculas, entre comillas y con coma).
4. Guarda (💾) y **vuelve a desplegar** (README paso 3, "Administrar implementaciones" →
   editar → nueva versión).

Ejemplo del resultado:

```js
claves: ['OXXO', '7-ELEVEN', /* ... */, 'MODELORAMA', 'MICHOACANA']
```

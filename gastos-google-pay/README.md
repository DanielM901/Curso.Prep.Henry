# 🐜 Gastos de Google Pay → Google Sheets (automático)

Registra **solo** cada pago que haces con Google Pay en una hoja de cálculo, ya
**categorizado** (Gastos hormiga, Comida, Súper, Otros), para controlar tus *gastos hormiga*.

## ¿Cómo funciona?

Una hoja de cálculo no puede "escuchar" tus notificaciones sola, así que usamos una cadena
sencilla y estándar:

```
  📱 Notificación de Google Pay
        │  (la lee...)
        ▼
  🤖 MacroDroid  ── envía por internet (HTTP) ──►  ☁️ Google Apps Script
                                                        │ (saca monto + comercio,
                                                        │  lo categoriza)
                                                        ▼
                                                  📊 Fila nueva en tu Google Sheet
```

- **MacroDroid**: app gratuita de Android que "reacciona" a cosas del teléfono (aquí, a la
  notificación de Google Pay).
- **Google Apps Script**: un pequeño programa que vive en tu propia cuenta de Google y
  recibe el aviso, lo interpreta y lo escribe en tu hoja.

Todo el código ya está listo en esta carpeta. Tú solo sigues los pasos de abajo (son cosas
de **tu** cuenta de Google y **tu** teléfono; yo no puedo entrar a ellas por ti).

### Archivos de esta carpeta
| Archivo | Para qué |
|---|---|
| `README.md` | Esta guía. |
| `apps-script/Codigo.gs` | El programa que recibe y guarda los gastos. |
| `plantilla-sheet.md` | Cómo debe quedar tu hoja de cálculo (columnas y fórmulas). |
| `categorias.md` | Las palabras clave de cada categoría y cómo agregar comercios. |

---

## Paso 1 · Crear tu Google Sheet

1. Entra a [sheets.new](https://sheets.new) (con tu cuenta de Google).
2. Ponle nombre, por ejemplo **"Mis Gastos Google Pay"**.
3. Arma las pestañas `Gastos` y `Resumen` **tal cual** las indica
   **[`plantilla-sheet.md`](./plantilla-sheet.md)** (encabezados y fórmulas).

> ⚠️ Importante: la pestaña debe llamarse exactamente `Gastos` y los encabezados ir en el
> orden `Fecha | Monto | Comercio | Categoría | Notas | Texto original`.

---

## Paso 2 · Pegar el programa (Apps Script)

1. Con tu hoja abierta, ve al menú **Extensiones → Apps Script**. Se abre una pestaña nueva.
2. Borra el código de ejemplo que aparece (`function myFunction() {}`).
3. Abre el archivo **[`apps-script/Codigo.gs`](./apps-script/Codigo.gs)** de esta carpeta,
   copia **todo** su contenido y pégalo ahí.
4. Arriba del archivo, cambia esta línea por una contraseña tuya (letras y números, sin
   espacios). **Anótala**, la vas a necesitar en el Paso 4:

   ```js
   var TOKEN_SECRETO = 'CAMBIA_ESTE_TOKEN_123';
   ```

5. Da clic en **💾 Guardar** (o `Ctrl/Cmd + S`).
6. (Opcional pero recomendado) Prueba que escribe bien: en la barra de arriba elige la
   función **`prueba_`** y da **▶ Ejecutar**. La primera vez Google te pedirá **autorizar**
   → *Revisar permisos* → elige tu cuenta → *Configuración avanzada* → *Ir a (nombre)
   (no seguro)* → *Permitir*. (Es seguro: es **tu** propio script sobre **tu** hoja.)
   Al terminar, revisa la pestaña `Gastos`: deben aparecer varias filas de ejemplo ya
   categorizadas. Bórralas después si quieres empezar limpio.

---

## Paso 3 · Publicar el programa como "Web App"

Esto le da una **dirección de internet (URL)** a tu script para que MacroDroid le pueda enviar los datos.

1. En el editor de Apps Script, arriba a la derecha: **Implementar → Nueva implementación**.
2. Clic en el engrane ⚙ **Seleccionar tipo → Aplicación web**.
3. Configura así:
   - **Descripción:** `Gastos Google Pay` (lo que quieras).
   - **Ejecutar como:** *Yo (tu correo)*.
   - **Quién tiene acceso:** **Cualquier persona**.
     > Es necesario para que MacroDroid entre sin iniciar sesión. Tu **token secreto**
     > (Paso 2) es lo que impide que un extraño escriba en tu hoja.
4. Clic en **Implementar**. Copia la **URL de la aplicación web** (termina en `/exec`).
   **Guárdala**, la usas en el Paso 4.

> 🔁 Si más adelante editas el código (por ejemplo agregas un comercio en `categorias.md`),
> debes actualizar: **Implementar → Administrar implementaciones → ✏️ editar → Versión: Nueva
> versión → Implementar**. Así la URL sigue siendo la misma.

### Probar la URL desde el navegador (rápido)

Pega esto en tu navegador cambiando `TU_URL` y `TU_TOKEN`:

```
TU_URL?token=TU_TOKEN&texto=Pagaste $45.00 en OXXO
```

Debe responder algo como `{"ok":true,...,"categoria":"Gastos hormiga"}` y aparecer la fila
en tu hoja. Prueba también con `...en Walmart` (Súper) y `...en Uber Eats` (Comida).

---

## Paso 4 · Configurar MacroDroid en tu Android

1. Instala **MacroDroid** desde Google Play y ábrela.
2. Concédele el permiso de **acceso a las notificaciones** cuando lo pida (Ajustes del
   teléfono → Acceso a notificaciones → activa MacroDroid). Sin esto no puede leer Google Pay.
3. Toca **Macros → +** (agregar) para crear una macro nueva.

### 4.1 Disparador (Trigger)
1. **Agregar disparador → Aplicaciones → Notificación recibida.**
2. En **Aplicaciones**, selecciona **Google Pay** (puede llamarse *GPay* o *Google Wallet*).
3. Deja el resto vacío para captar cualquier notificación de esa app. Acepta.

### 4.2 Acción (Action)
1. **Agregar acción → Conectividad → Petición HTTP (GET/POST).**
2. **Método:** `POST`.
3. **URL:** pega la URL del Paso 3 (la que termina en `/exec`).
4. **Tipo de contenido:** `application/x-www-form-urlencoded`.
5. En el **cuerpo (body)** escribe esto, reemplazando `TU_TOKEN` por tu token del Paso 2:

   ```
   token=TU_TOKEN&texto={notification_text}
   ```

   - Para insertar `{notification_text}`: toca el botón de **texto mágico** (el `{ }` o la
     lupa) → **Notificación → Texto de la notificación**. MacroDroid pondrá la variable que
     corresponda (a veces se ve como `[notification_text]`).
   - Si tu versión también ofrece "Título de la notificación", puedes concatenar:
     `token=TU_TOKEN&texto={notification_title} {notification_text}`.

### 4.3 Guardar
1. Ponle nombre, p. ej. **"Gastos Google Pay"**, y guarda (✔).
2. Asegúrate de que la macro quede **activada** (interruptor encendido).

---

## Paso 5 · Probar de punta a punta

1. **Prueba sin gastar:** en la pantalla de tu macro, usa el botón de **probar la acción**
   (⋮ o el ícono de "play" en la acción HTTP). Debe agregarse una fila en tu hoja.
2. **Prueba real:** haz un pago chico con Google Pay (por ejemplo en un OXXO). En segundos
   debe aparecer la fila con el monto, el comercio y la categoría.
3. Revisa la pestaña **`Resumen`**: los totales deben ir sumando.

### Si algo no sale bien
- **No llega ninguna fila:** revisa que la macro esté activada y que MacroDroid tenga el
  permiso de acceso a notificaciones. Vuelve a probar la URL en el navegador (Paso 3) para
  descartar problemas del script.
- **Llega pero dice `Revisar` o el comercio sale raro:** el texto de la notificación de tu
  Google Pay tiene otro formato. **No pasa nada**: el script **siempre guarda el texto
  completo** en la última columna (`Texto original`). Cópiame uno o dos de esos textos tal
  cual aparecen y ajusto los patrones para tu caso. También puedes agregar comercios tú
  mismo siguiendo **[`categorias.md`](./categorias.md)**.
- **Responde `Token invalido`:** el token del cuerpo de MacroDroid no es idéntico al de
  `Codigo.gs`. Deben coincidir letra por letra.

---

## Paso 6 · Descargar como Excel o PDF (cuando quieras)

Tus datos ya viven en la nube y se guardan solos. Para tener una copia:

- **Excel:** en el Sheet, `Archivo → Descargar → Microsoft Excel (.xlsx)`.
- **PDF:** `Archivo → Descargar → Documento PDF (.pdf)`.

---

## 🔒 Privacidad y seguridad

- El script corre en **tu** cuenta de Google y escribe en **tu** hoja; nadie más la ve.
- La URL es pública, pero pedimos un **token secreto**: sin él, el script responde
  `Token invalido` y no guarda nada. Cámbialo si crees que se filtró (Paso 2) y vuelve a
  desplegar (Paso 3).
- Solo se envía el **texto de la notificación** de Google Pay (monto y comercio). No se
  envían contraseñas ni datos de tu tarjeta: Google Pay nunca los pone en la notificación.
```

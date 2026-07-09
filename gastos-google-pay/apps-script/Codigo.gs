/**
 * Registro automático de gastos de Google Pay en Google Sheets
 * ------------------------------------------------------------
 * Este script es un "Web App" de Google Apps Script. MacroDroid (en tu Android)
 * le envía por HTTP el texto de la notificación de Google Pay; el script saca el
 * MONTO y el COMERCIO, lo CATEGORIZA solo y agrega una fila a tu hoja de cálculo.
 *
 * Cadena completa:
 *   Notificación Google Pay -> MacroDroid (HTTP POST) -> este script -> fila en el Sheet
 *
 * Cómo usarlo: sigue el README.md de esta carpeta (paso 2 y 3).
 */

// ======================= CONFIGURACIÓN (edita esto) =======================

// 1) Cambia esto por una contraseña propia (letras y números, sin espacios).
//    Debe coincidir EXACTAMENTE con el "token" que pongas en MacroDroid.
var TOKEN_SECRETO = 'CAMBIA_ESTE_TOKEN_123';

// 2) Nombre de la pestaña donde se guardan los gastos (déjalo así si seguiste
//    la plantilla; ver plantilla-sheet.md).
var HOJA_GASTOS = 'Gastos';

// 3) Zona horaria para la fecha/hora de cada registro.
var ZONA_HORARIA = 'America/Mexico_City';

// ======================= REGLAS DE CATEGORIZACIÓN =========================
// Se evalúan EN ORDEN: la primera categoría con una palabra que aparezca en el
// comercio/texto gana. Para agregar un comercio nuevo, solo añádelo a la lista
// correcta (sin acentos y en MAYÚSCULAS). Ver también categorias.md.

var CATEGORIAS = [
  {
    nombre: 'Gastos hormiga',
    claves: ['OXXO', '7-ELEVEN', '7 ELEVEN', 'SEVEN', 'CIRCLE K', 'CIRCLEK',
             'KIOSKO', 'TIENDA', 'ABARROTES', 'MISCELANEA', 'STARBUCKS',
             'CAFE', 'COFFEE', 'SNACK', 'DULCE', 'EXTRA', 'MODELORAMA']
  },
  {
    nombre: 'Super',
    claves: ['WALMART', 'BODEGA AURRERA', 'AURRERA', 'SORIANA', 'CHEDRAUI',
             'HEB', 'H-E-B', 'LA COMER', 'CITY MARKET', 'FRESKO', 'SUPERAMA',
             'COSTCO', 'SAMS', "SAM'S", 'MERCADO', 'SUPERMERCADO', 'SUPER']
  },
  {
    nombre: 'Comida',
    claves: ['UBER EATS', 'UBEREATS', 'RAPPI', 'DIDI FOOD', 'DIDIFOOD',
             'RESTAURANTE', 'MCDONALD', 'BURGER', 'KFC', 'DOMINO', 'PIZZA',
             'TACOS', 'TAQUERIA', 'FONDA', 'VIPS', 'TOKS', 'SUSHI',
             'SANBORNS', 'WINGS', 'SUBWAY', 'CARLS']
  }
  // Si nada coincide -> "Otros" (categoría por defecto).
];

var CATEGORIA_DEFECTO = 'Otros';
var CATEGORIA_REVISAR = 'Revisar'; // cuando no se pudo sacar monto/comercio

// ==========================================================================
//   A partir de aquí normalmente no necesitas cambiar nada.
// ==========================================================================

/**
 * Recibe los datos que envía MacroDroid por POST.
 * Parámetros esperados: token, texto, (opcional) monto, (opcional) comercio.
 */
function doPost(e) {
  var params = (e && e.parameter) ? e.parameter : {};
  return procesar_(params);
}

/**
 * Permite probar el script desde el navegador (GET), por ejemplo:
 *   https://.../exec?token=TU_TOKEN&texto=Pagaste $45.00 en OXXO
 */
function doGet(e) {
  var params = (e && e.parameter) ? e.parameter : {};
  return procesar_(params);
}

/**
 * Lógica central: valida token, parsea, categoriza y guarda la fila.
 */
function procesar_(params) {
  // 1) Seguridad: verificar el token secreto.
  if (String(params.token || '') !== TOKEN_SECRETO) {
    return respuesta_(401, { ok: false, error: 'Token invalido' });
  }

  var texto = String(params.texto || '').trim();

  // 2) Monto y comercio: usa lo que mande MacroDroid; si no, lo saca del texto.
  var monto = params.monto ? limpiarMonto_(params.monto) : extraerMonto_(texto);
  var comercio = params.comercio
    ? String(params.comercio).trim()
    : extraerComercio_(texto);

  // 3) Categorizar.
  var faltanDatos = (monto === '' || comercio === '');
  var categoria = faltanDatos
    ? CATEGORIA_REVISAR
    : categorizar_(comercio + ' ' + texto);

  // 4) Guardar la fila.
  var hoja = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(HOJA_GASTOS);
  if (!hoja) {
    return respuesta_(500, {
      ok: false,
      error: 'No existe la pestaña "' + HOJA_GASTOS + '". Revisa plantilla-sheet.md.'
    });
  }

  var fecha = Utilities.formatDate(new Date(), ZONA_HORARIA, 'yyyy-MM-dd HH:mm:ss');
  // Columnas: Fecha | Monto | Comercio | Categoria | Notas | Texto original
  hoja.appendRow([fecha, monto, comercio, categoria, '', texto]);

  return respuesta_(200, {
    ok: true,
    fecha: fecha,
    monto: monto,
    comercio: comercio,
    categoria: categoria
  });
}

/**
 * Extrae el primer monto tipo $1,234.56 / $45 / 45.00 del texto.
 * Devuelve un número (ej. 45.5) o '' si no encuentra.
 */
function extraerMonto_(texto) {
  var m = texto.match(/\$?\s?(\d{1,3}(?:[,\s]\d{3})*(?:\.\d{1,2})?|\d+(?:\.\d{1,2})?)/);
  if (!m) return '';
  return limpiarMonto_(m[1]);
}

/**
 * Convierte "1,234.56" -> 1234.56 (número). Devuelve '' si no es válido.
 */
function limpiarMonto_(valor) {
  var limpio = String(valor).replace(/[^\d.]/g, '');
  if (limpio === '' || limpio === '.') return '';
  var n = parseFloat(limpio);
  return isNaN(n) ? '' : n;
}

/**
 * Saca el nombre del comercio del texto de la notificación.
 * Google Pay MX suele usar frases como:
 *   "Pagaste $45.00 en OXXO"
 *   "Se realizó un pago de $120 en Walmart"
 *   "$99.00 a Uber Eats"
 * Tomamos lo que va después de " en " o " a ", y limpiamos colas comunes.
 */
function extraerComercio_(texto) {
  if (!texto) return '';

  var m = texto.match(/\b(?:en|a|para|to|at)\s+(.+)$/i);
  var comercio = m ? m[1] : '';

  if (!comercio) {
    // Sin conector claro: si el texto es corto úsalo tal cual como comercio.
    var sinMonto = texto.replace(/\$?\s?\d[\d,\.]*/g, '').trim();
    comercio = sinMonto.length > 0 && sinMonto.length <= 40 ? sinMonto : '';
  }

  // Cortar frases de más que a veces vienen al final.
  comercio = comercio
    .replace(/\s+(con|usando|desde|mediante|el|tu)\b.*$/i, '')
    .replace(/[.·•|].*$/, '')
    .replace(/\s{2,}/g, ' ')
    .trim();

  return comercio;
}

/**
 * Devuelve la categoría según las palabras clave. Ignora acentos y mayúsculas.
 */
function categorizar_(textoBusqueda) {
  var t = normalizar_(textoBusqueda);
  for (var i = 0; i < CATEGORIAS.length; i++) {
    var cat = CATEGORIAS[i];
    for (var j = 0; j < cat.claves.length; j++) {
      if (t.indexOf(normalizar_(cat.claves[j])) !== -1) {
        return cat.nombre;
      }
    }
  }
  return CATEGORIA_DEFECTO;
}

/**
 * Quita acentos y pasa a MAYÚSCULAS para comparar sin importar tildes.
 */
function normalizar_(s) {
  return String(s)
    .toUpperCase()
    .replace(/[ÁÀÄÂ]/g, 'A')
    .replace(/[ÉÈËÊ]/g, 'E')
    .replace(/[ÍÌÏÎ]/g, 'I')
    .replace(/[ÓÒÖÔ]/g, 'O')
    .replace(/[ÚÙÜÛ]/g, 'U')
    .replace(/Ñ/g, 'N');
}

/**
 * Arma una respuesta JSON para MacroDroid / el navegador.
 */
function respuesta_(codigo, obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}

/**
 * Prueba rápida DESDE el editor de Apps Script (menú Ejecutar -> prueba_).
 * Inserta varias filas de ejemplo para verificar la categorización.
 */
function prueba_() {
  var ejemplos = [
    'Pagaste $45.00 en OXXO',
    'Se realizó un pago de $1,250.50 en Walmart',
    'Pagaste $180 en Uber Eats',
    'Pagaste $99.00 en una tienda desconocida XYZ',
    'Compra por $60'
  ];
  ejemplos.forEach(function (texto) {
    procesar_({ token: TOKEN_SECRETO, texto: texto });
  });
  Logger.log('Listo: revisa la pestaña "' + HOJA_GASTOS + '".');
}

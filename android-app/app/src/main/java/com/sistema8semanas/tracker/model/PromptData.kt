package com.sistema8semanas.tracker.model

data class Prompt(
    val id: String,
    val title: String,
    val category: String,
    val template: String,
    val weekIntroduced: Int = 2
)

object PromptCategories {
    const val CORREO = "Correo y Comunicación"
    const val REUNIONES = "Reuniones"
    const val ANALISIS = "Análisis y Reportes"
    const val PLANIFICACION = "Planificación Diaria"
    const val CREATIVIDAD = "Creatividad e Ideas"
    const val APRENDIZAJE = "Aprendizaje y Sistema"
    const val AUDITORIA = "Auditoría de Tiempo"
}

val ALL_PROMPTS = listOf(
    // AUDITORÍA
    Prompt(
        id = "audit_time",
        title = "Auditoría Completa de Tiempo",
        category = PromptCategories.AUDITORIA,
        weekIntroduced = 1,
        template = """Tengo esta lista de tareas semanales:
[PEGA TU LISTA — una tarea por línea]

Para cada tarea dime:
1. ¿Es repetitiva? (aparece 3+ veces por semana): SÍ / NO
2. ¿Es predecible? (mismo patrón siempre): SÍ / NO
3. ¿Requiere mi expertise único?: SÍ / NO
4. Clasificación: AUTOMATIZABLE TOTAL / PARCIAL / DELEGAR / SOLO YO
5. Estimado de horas semanales recuperables con IA

Presenta el resultado en formato de tabla.
Al final dame:
- Total de horas semanales recuperables
- Las 3 tareas de mayor impacto para empezar primero
- Una frase que resuma mi situación actual"""
    ),

    // CORREO
    Prompt(
        id = "email_reply",
        title = "Respuesta de Correo Profesional",
        category = PromptCategories.CORREO,
        weekIntroduced = 2,
        template = """Actúa como mi asistente de comunicación profesional.
Mi rol/industria: [ej. gerente de ventas en empresa de tecnología]
Tono que uso con esta persona: [ej. formal pero cercano]

El correo que recibí:
[PEGA EL CORREO COMPLETO AQUÍ]

Redacta una respuesta que:
- Responda todos los puntos planteados
- Use mi tono habitual
- No exceda 3 párrafos
- Termine con un siguiente paso claro

Dame 2 versiones: una formal y una más directa."""
    ),
    Prompt(
        id = "email_new",
        title = "Correo Nuevo desde Cero",
        category = PromptCategories.CORREO,
        weekIntroduced = 4,
        template = """Necesito escribir un correo a [NOMBRE/ROL].
Objetivo: [QUÉ QUIERO QUE SUCEDA después de que lo lean]
Contexto: [INFORMACIÓN RELEVANTE]
Relación: [cliente / colega / jefe / proveedor nuevo]
Urgencia: [alta / media / no urgente]

Escribe el correo con:
- Asunto claro (máx. 7 palabras)
- Máximo 200 palabras
- CTA específico al final
- Tono [FORMAL / PROFESIONAL CERCANO / INFORMAL]"""
    ),
    Prompt(
        id = "msg_whatsapp",
        title = "Mensaje WhatsApp o Slack",
        category = PromptCategories.CORREO,
        weekIntroduced = 4,
        template = """Necesito escribir un mensaje de [PLATAFORMA] a [QUIÉN].
Contexto: [QUÉ PASÓ o CUÁL ES LA SITUACIÓN]
Lo que quiero comunicar: [MENSAJE CENTRAL]
Tono deseado: [directo pero amigable / urgente pero no alarmante / etc.]

Dame 2 versiones:
Versión 1: corta y directa (máx. 3 oraciones)
Versión 2: con un poco más de contexto (máx. 6 oraciones)

Que suene a persona real, no a robot."""
    ),
    Prompt(
        id = "msg_delicate",
        title = "Mensaje Delicado o Difícil",
        category = PromptCategories.CORREO,
        weekIntroduced = 4,
        template = """Necesito comunicar algo delicado a [QUIÉN] por [MEDIO].
La situación: [DESCRIBE QUÉ PASÓ con todos los detalles]
Lo que necesito comunicar: [EL MENSAJE PRINCIPAL]
Lo que quiero preservar: [ej. la relación, la confianza]
Lo que quiero evitar: [ej. sonar agresivo, crear malentendido]

Escribe el mensaje considerando estos factores.
Al final, indica si alguna frase podría sonar diferente de lo que pretendo."""
    ),

    // REUNIONES
    Prompt(
        id = "meeting_prep",
        title = "Preparación de Reunión en 10 min",
        category = PromptCategories.REUNIONES,
        weekIntroduced = 2,
        template = """Soy [TU ROL] y tengo una reunión con [PERSONAS/ROLES].
Contexto: [2–3 oraciones de qué se trata]
Resultado que quiero: [lo que necesitas que suceda al terminar]

Prepárame:
1. Los 3 puntos que debo comunicar con claridad
2. Las 2 preguntas clave que debo hacer
3. Las posibles objeciones y cómo responderlas
4. El siguiente paso concreto que propondré al final
5. Cómo abrir la reunión en los primeros 60 segundos"""
    ),
    Prompt(
        id = "meeting_notes",
        title = "Notas de Reunión Organizadas",
        category = PromptCategories.REUNIONES,
        weekIntroduced = 2,
        template = """Acabo de salir de una reunión. Tengo estas notas desordenadas:
[PEGA TUS NOTAS EXACTAMENTE COMO LAS TIENES]

Organiza en:
1. DECISIONES TOMADAS (lista numerada)
2. TAREAS PARA MÍ (con fecha si se mencionó)
3. TAREAS PARA OTROS (con nombre y fecha si aplica)
4. TEMAS PENDIENTES para la próxima reunión
5. RESUMEN en 3 oraciones para compartir con quien no estuvo

Si algo no está claro en mis notas, márcalo con [VERIFICAR]."""
    ),
    Prompt(
        id = "meeting_agenda",
        title = "Agenda Efectiva",
        category = PromptCategories.REUNIONES,
        weekIntroduced = 3,
        template = """Reunión de [DURACIÓN] con [ASISTENTES].
Objetivo: [OBJETIVO] | Temas: [LISTA]

Crea agenda con: tiempo por punto, formato de discusión,
lo que debe llegar preparado cada asistente."""
    ),

    // ANÁLISIS Y REPORTES
    Prompt(
        id = "doc_summary",
        title = "Resumen Ejecutivo de Documento",
        category = PromptCategories.ANALISIS,
        weekIntroduced = 2,
        template = """Actúa como analista de información para alguien de [TU ROL].

Lee el siguiente documento y extrae:
1. Los 3 puntos más importantes para mi trabajo
2. Los 2 riesgos o problemas que debo conocer
3. Las acciones concretas que debería tomar YO
4. Una frase de resumen para explicarlo en 30 segundos

Documento:
[PEGA EL CONTENIDO AQUÍ]

Formato: bullets concisos, máx. 2 líneas cada uno.
No inventes datos. Si algo no está claro, indica [VERIFICAR]."""
    ),
    Prompt(
        id = "data_insights",
        title = "Extraer Insights de Datos",
        category = PromptCategories.ANALISIS,
        weekIntroduced = 5,
        template = """Actúa como analista de [TU ÁREA: ventas / marketing / operaciones / etc.].
Mi rol: [TU ROL]
Audiencia de este análisis: [QUIÉN LO LEERÁ]

Aquí están los datos o el documento:
[PEGA EL CONTENIDO]

Extrae:
1. Los 3 números o métricas más importantes para mi audiencia
2. Las 2 tendencias o patrones que destacan
3. El problema principal que muestran estos datos
4. La recomendación de acción más urgente
5. Una conclusión de 2 oraciones para presentar verbalmente

No inventes datos. Si algo no está claro, indícalo con [VERIFICAR]."""
    ),
    Prompt(
        id = "report_exec",
        title = "Reporte Ejecutivo Rápido",
        category = PromptCategories.ANALISIS,
        weekIntroduced = 5,
        template = """Necesito hacer un reporte sobre [TEMA] para [AUDIENCIA].
La información que tengo:
[PEGA TUS NOTAS, DATOS O BULLETS CRUDOS]

Objetivo del reporte: [QUÉ QUIERO QUE HAGAN después de leerlo]
Longitud máxima: [1 página / 500 palabras / 5 diapositivas]

Convierte mi información en un reporte con:
- Título que capture la idea central
- Resumen ejecutivo (3 oraciones)
- 3–4 secciones con los puntos clave
- Conclusión con el siguiente paso recomendado

Usa mis datos tal como los tengo. No agregues información externa."""
    ),
    Prompt(
        id = "compare_decide",
        title = "Comparar y Decidir entre Opciones",
        category = PromptCategories.ANALISIS,
        weekIntroduced = 5,
        template = """Necesito decidir entre estas opciones:
Opción A: [DESCRIPCIÓN]
Opción B: [DESCRIPCIÓN]
[Opción C si aplica: DESCRIPCIÓN]

Criterios en orden de importancia:
1. [CRITERIO MÁS IMPORTANTE]
2. [SEGUNDO CRITERIO]
3. [TERCER CRITERIO]

Mi contexto: [ROL, RECURSOS, RESTRICCIONES]

Dame:
1. Tabla de comparación con los 3 criterios
2. Recomendación clara con razón específica
3. Riesgo principal de la opción recomendada
4. Cómo mitigar ese riesgo"""
    ),

    // PLANIFICACIÓN DIARIA
    Prompt(
        id = "daily_start",
        title = "Inicio del Día",
        category = PromptCategories.PLANIFICACION,
        weekIntroduced = 3,
        template = """Soy [TU ROL]. Tengo [X] horas disponibles hoy.

Pendientes de ayer que no completé:
[LISTA]

Compromisos fijos de hoy (reuniones, fechas límite):
[LISTA]

Cosas que me gustaría avanzar:
[LISTA]

Dame:
1. Mis 3 prioridades del día (máx. 3, no más)
2. Tiempo estimado real para cada una
3. Cuáles puedo acelerar con IA (y cómo)
4. Lo que definitivamente NO entra hoy

Sé realista. No pongas 8 horas en 6 horas disponibles."""
    ),
    Prompt(
        id = "daily_midday",
        title = "Revisión de Mitad del Día",
        category = PromptCategories.PLANIFICACION,
        weekIntroduced = 3,
        template = """Son las [HORA]. Mis prioridades del día eran:
1. [ESTADO: completada / en progreso / sin empezar]
2. [ESTADO]
3. [ESTADO]

Surgió algo urgente: [si aplica]

Ayúdame:
- Evaluar si voy bien para terminar el día
- Dónde encaja lo urgente si aplica
- Qué definitivamente termina hoy vs. mañana"""
    ),
    Prompt(
        id = "daily_end",
        title = "Cierre del Día",
        category = PromptCategories.PLANIFICACION,
        weekIntroduced = 3,
        template = """Estoy cerrando el día. Mi resumen:

Lo que completé hoy:
[LISTA]

Lo que NO completé (y por qué):
[LISTA con razón breve]

Aprendizaje del día:
[TEXTO]

Mañana tengo estos compromisos fijos:
[LISTA]

Dame:
1. Las 3 prioridades para mañana
2. Cómo manejar lo que no completé hoy
3. El primer paso concreto para empezar el día"""
    ),
    Prompt(
        id = "weekly_review",
        title = "Revisión Semanal (Viernes)",
        category = PromptCategories.PLANIFICACION,
        weekIntroduced = 7,
        template = """Es viernes. Aquí están mis datos de esta semana:
- Horas promedio de Trabajo Real por día: [X]
- Horas promedio en Admin/Repetitivo por día: [X]
- Tareas completadas (de 15 posibles): [X]
- Energía promedio al cierre (1–10): [X]

Lo que funcionó muy bien esta semana:
[TEXTO]

Lo que no funcionó o fue más difícil:
[TEXTO]

Analiza y dime:
1. Qué tendencia veo en estas métricas
2. Si hay algo inconsistente que deba revisar
3. El ajuste más importante para la próxima semana
4. Una cosa concreta para probar la siguiente semana"""
    ),

    // CREATIVIDAD
    Prompt(
        id = "brainstorm",
        title = "Lluvia de Ideas sin Bloqueo",
        category = PromptCategories.CREATIVIDAD,
        weekIntroduced = 2,
        template = """Soy [TU ROL] en [TU INDUSTRIA/CONTEXTO].
Necesito generar ideas para: [DESCRIBE EL RETO O PROYECTO]
Audiencia/destinatario: [PARA QUIÉNES]
Restricciones reales: [PRESUPUESTO, TIEMPO, RECURSOS]
Resultado que necesito: [QUÉ QUIERES QUE SUCEDA]

Genera 15 ideas. Para cada una incluye:
- Nombre o título de la idea
- Por qué funcionaría en mi contexto específico
- El primer paso concreto para implementarla

Mezcla ideas convencionales y radicales. No te autocensures."""
    ),
    Prompt(
        id = "content_structure",
        title = "Estructurar Contenido",
        category = PromptCategories.CREATIVIDAD,
        weekIntroduced = 4,
        template = """Necesito estructurar [TIPO] sobre [TEMA] para [AUDIENCIA].
Objetivo: [RESULTADO] | Extensión: [LÍMITE]

Dame: gancho de apertura, estructura (3–5 partes),
cierre con CTA."""
    ),
    Prompt(
        id = "creative_block",
        title = "Resolver Bloqueo Creativo",
        category = PromptCategories.CREATIVIDAD,
        weekIntroduced = 4,
        template = """Soy [ROL]. Bloqueado en [PROBLEMA].
Contexto: [SITUACIÓN] | Ya intenté: [QUÉ NO FUNCIONÓ]

Dame 10 formas de abordarlo.
Para las 3 mejores, explica por qué funcionarían."""
    ),

    // APRENDIZAJE
    Prompt(
        id = "learn_fast",
        title = "Aprender un Tema Rápido",
        category = PromptCategories.APRENDIZAJE,
        weekIntroduced = 6,
        template = """Necesito entender [TEMA] a nivel [NIVEL].
Mi contexto: [ROL/INDUSTRIA] | Tiempo: [X min]

Enséñamelo con analogías.
Dame: 3 conceptos clave, 2 errores a evitar,
primer paso práctico."""
    ),
    Prompt(
        id = "doc_process",
        title = "Documentar Proceso Optimizado",
        category = PromptCategories.APRENDIZAJE,
        weekIntroduced = 6,
        template = """Acabo de optimizar el proceso de [NOMBRE DEL PROCESO].
Antes lo hacía así: [DESCRIPCIÓN DEL PROCESO ANTERIOR]
Ahora lo hago así: [DESCRIPCIÓN DEL NUEVO PROCESO con IA]
Los prompts que usé: [LISTA]
Tiempo antes: [X min/horas] | Tiempo ahora: [Y min/horas]

Convierte esto en una ficha de proceso con:
1. Nombre del proceso
2. Cuándo usarlo
3. Pasos exactos (incluyendo los prompts)
4. Resultado esperado
5. Notas o variaciones importantes

Que alguien que nunca lo hizo pueda seguirlo desde cero."""
    ),
    Prompt(
        id = "daily_learning",
        title = "Captura Diaria de Aprendizaje",
        category = PromptCategories.APRENDIZAJE,
        weekIntroduced = 6,
        template = """Hoy aprendí o descubrí:
[TEXTO LIBRE — lo que quieras recordar]

Contexto de por qué importa:
[1–2 oraciones]

Convierte esto en una nota con:
1. Título buscable
2. El aprendizaje en 2–3 oraciones
3. Cómo aplicarlo la próxima vez
4. Categoría: Productividad / Comunicación / Técnico / Relaciones / Otro

Breve y útil. Sin relleno."""
    ),
    Prompt(
        id = "final_eval",
        title = "Evaluación Final Semana 1 vs 8",
        category = PromptCategories.APRENDIZAJE,
        weekIntroduced = 8,
        template = """Tengo dos mediciones de mi trabajo:

SEMANA 1 (cuando empecé):
- Horas de Trabajo Real por día: [X]
- Horas en Admin/Repetitivo por día: [X]
- Energía promedio al cierre (1–10): [X]
- Las 3 tareas que más tiempo consumían: [LISTA]

SEMANA 8 (hoy):
- Horas de Trabajo Real por día: [X]
- Horas en Admin/Repetitivo por día: [X]
- Energía promedio al cierre (1–10): [X]
- Las 3 tareas que más tiempo consumen ahora: [LISTA]

Analiza y dime:
1. Mejora porcentual en cada métrica
2. Horas semanales recuperadas en total
3. Áreas donde aún hay potencial de mejora
4. Lo que cambiaría si empezara el sistema de nuevo
5. Mi siguiente paso natural de aquí en adelante"""
    )
)

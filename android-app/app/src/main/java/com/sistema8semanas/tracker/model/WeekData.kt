package com.sistema8semanas.tracker.model

data class WeekData(
    val number: Int,
    val title: String,
    val subtitle: String,
    val objective: String,
    val tasks: List<String>,
    val expectedResult: String,
    val tip: String = ""
)

val ALL_WEEKS = listOf(
    WeekData(
        number = 1,
        title = "Auditoría",
        subtitle = "Descubre exactamente dónde se va tu tiempo",
        objective = "Tener un mapa exacto de dónde estás perdiendo entre 8 y 20 horas semanales en tareas automatizables.",
        tasks = listOf(
            "Escribe tu lista completa de tareas semanales (sin omitir ninguna)",
            "Clasifica cada tarea con el método de las 3 preguntas",
            "Usa el prompt de auditoría con ChatGPT o Claude para validar tu clasificación",
            "Calcula tu 'Potencial de Recuperación' total en horas",
            "Identifica tus TOP 3 tareas de mayor impacto para la Semana 2"
        ),
        expectedResult = "Un mapa claro de qué eliminar, delegar o automatizar. Sabes exactamente dónde se va tu tiempo.",
        tip = "Si calculas menos de 5 horas automatizables, tu lista es demasiado general. Desglosa más."
    ),
    WeekData(
        number = 2,
        title = "Prompts",
        subtitle = "Tus primeras 5 herramientas que cambian todo",
        objective = "Reducir en al menos 50% el tiempo en las 3 tareas de mayor impacto identificadas en la Semana 1.",
        tasks = listOf(
            "Identifica 3 situaciones reales donde puedas aplicar los prompts esta semana",
            "Usa al menos 2 prompts en situaciones reales (no de práctica)",
            "Mide el tiempo antes vs. el tiempo con el prompt. Anótalo",
            "Ajusta los prompts con tu contexto específico (rol, industria, tono)",
            "Guarda las versiones personalizadas en tu biblioteca de prompts"
        ),
        expectedResult = "Tareas que tomaban horas ahora toman minutos, con igual o mayor calidad.",
        tip = "Los usuarios avanzados no tienen mejores herramientas. Tienen mejores prompts."
    ),
    WeekData(
        number = 3,
        title = "Workflow",
        subtitle = "El sistema que conecta todo",
        objective = "Tener un ritual de inicio y cierre del día que use IA de forma consistente y sin fricción.",
        tasks = listOf(
            "Configura el workflow de 3 momentos y úsalo todos los días laborables (mínimo 5 días)",
            "Usa el prompt de inicio CADA mañana antes de revisar el correo",
            "Usa el prompt de cierre al menos 4 de los 5 días",
            "Al final de la semana: calcula cuántas horas recuperaste vs. la Semana 1"
        ),
        expectedResult = "Consistencia diaria en el uso de IA sin depender de fuerza de voluntad.",
        tip = "En las primeras 2 semanas pon una alarma para el inicio y cierre del día. Después de 14 días ya es automático."
    ),
    WeekData(
        number = 4,
        title = "Comunicación",
        subtitle = "Recupera 2+ horas semanales",
        objective = "Reducir el tiempo en correos y mensajes a máximo 1 hora diaria concentrada.",
        tasks = listOf(
            "Establece tus 2 bloques fijos de correo y mantenlos durante toda la semana",
            "Usa IA para al menos el 50% de los correos que normalmente tardarías más de 5 min",
            "Mide cuánto tiempo dedicaste a correos vs. semanas anteriores",
            "Guarda en tu biblioteca los prompts de comunicación que mejor funcionaron"
        ),
        expectedResult = "Comunicación más rápida y efectiva, con menos estrés y mayor calidad en los mensajes.",
        tip = "El problema de los correos no es el volumen, es el método. Un bloque único elimina el 70% del problema."
    ),
    WeekData(
        number = 5,
        title = "Reportes y Análisis",
        subtitle = "De horas a minutos",
        objective = "Reducir el tiempo de producción de cualquier análisis o reporte en al menos 60%.",
        tasks = listOf(
            "Identifica el reporte o análisis que más tiempo te toma normalmente",
            "Úsalo como caso de prueba con los prompts de esta semana",
            "Compara: tiempo antes vs. después, y calidad del resultado",
            "Crea tu plantilla personal de reporte para usarla semanalmente"
        ),
        expectedResult = "Análisis en minutos en lugar de horas, con igual claridad y mejor estructura.",
        tip = "El tiempo no se va en pensar — se va en formatear y buscar datos. La IA puede hacer exactamente eso."
    ),
    WeekData(
        number = 6,
        title = "Conocimiento",
        subtitle = "Tu sistema acumulativo",
        objective = "Construir un sistema de captura que mejore solo con el tiempo, sin esfuerzo adicional.",
        tasks = listOf(
            "Crear la estructura base de tu sistema de conocimiento (4 secciones)",
            "Migrar todos los prompts personalizados que ya tienes a MIS PROMPTS",
            "Documentar al menos 2 procesos que ya optimizaste",
            "Usar la captura diaria al menos 4 de los 5 días laborables"
        ),
        expectedResult = "Un sistema que se mejora solo cada semana sin esfuerzo adicional.",
        tip = "Documentar 5 minutos al día, compuesto en 8 semanas, crea un sistema que trabaja por ti."
    ),
    WeekData(
        number = 7,
        title = "Métricas",
        subtitle = "Saber exactamente si estás mejorando",
        objective = "Un sistema de seguimiento semanal que tome menos de 20 minutos y te diga dónde estás.",
        tasks = listOf(
            "Crear tu tracker de las 4 métricas (en esta app)",
            "Registrar las 4 métricas todos los días laborables",
            "Hacer tu primera revisión semanal el viernes",
            "Ajustar lo que no está funcionando basado en los datos"
        ),
        expectedResult = "Mejora continua basada en datos reales, no en suposiciones.",
        tip = "No puedes mejorar lo que no mides. Pero mide solo lo que importa: las 4 métricas del sistema."
    ),
    WeekData(
        number = 8,
        title = "Integración",
        subtitle = "Tu sistema propio",
        objective = "Sistema personal documentado, optimizado y listo para mantenerse solo con 20 minutos semanales.",
        tasks = listOf(
            "Rehacer el Mapa de Tiempo y comparar con la Semana 1",
            "Consolidar y limpiar tu base de conocimiento",
            "Definir tu plan de mantenimiento (la revisión semanal de los viernes)",
            "Decidir tu próximo paso natural",
            "Celebrar: completar 8 semanas de cambio consistente es un logro real"
        ),
        expectedResult = "Un sistema funcionando de forma autónoma que trabaja por ti semana tras semana.",
        tip = "Esta semana no aprendes nada nuevo. Integras, ajustas y cierras el ciclo."
    )
)

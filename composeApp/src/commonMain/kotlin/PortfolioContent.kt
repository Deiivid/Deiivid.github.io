import davidweb_kmp.composeapp.generated.resources.Res
import davidweb_kmp.composeapp.generated.resources.portfolio_card_neverachef
import davidweb_kmp.composeapp.generated.resources.portfolio_card_permission
import org.jetbrains.compose.resources.DrawableResource

/**
 * Contenido publicable del portfolio. Solo hechos comprobables: nada de cifras sin respaldo.
 * Cada texto nuevo pasa por la aprobación de David antes de publicarse (issue #3).
 */
internal const val ContactEmail = "davidnavarrom3@gmail.com"
internal const val ContactMailto = "mailto:$ContactEmail?subject=Contacto%20desde%20tu%20portfolio"
internal const val GitHubUrl = "https://github.com/Deiivid"
internal const val MediumUrl = "https://medium.com/@davidnavarrom3"
internal const val CvUrl = "/assets/cv/cv.pdf"

internal data class ProjectLink(val label: String, val url: String)

internal data class ToolUse(val tool: String, val task: String)

internal data class Decision(
    val choice: String,
    val why: String,
    val alternatives: List<String>
)

internal data class ProjectPreview(
    val image: DrawableResource,
    val description: String
)

internal data class ProjectCase(
    val slug: String,
    val name: String,
    val kind: String,
    val status: String,
    val summary: String,
    val problem: String,
    val contribution: String,
    val decision: Decision,
    val result: String,
    val tools: List<ToolUse>,
    val links: List<ProjectLink>,
    val preview: ProjectPreview? = null
)

internal val neverachefCase = ProjectCase(
    slug = "neverachef",
    name = "NeveraChef",
    kind = "App Android e iOS con web pública · Kotlin Multiplatform",
    status = "Publicada en Google Play y App Store. Web en neverachefai.com",
    summary = "Inventario de casa, lista de la compra y recetas con lo que ya tienes, compartido entre quienes viven juntos.",
    problem = "Saber qué hay en la nevera antes de comprar y qué cocinar con ello, aunque la compra la hagan varias personas y no siempre haya conexión.",
    contribution = "Producto de principio a fin: arquitectura KMP con la interfaz compartida entre Android e iOS, sincronización con Supabase, búsqueda de recetas y la web pública con privacidad y borrado de cuenta.",
    decision = Decision(
        choice = "Primero local: SQLDelight es la fuente de verdad y una cola sincroniza con Supabase cuando hay sesión y red.",
        why = "La app tiene que funcionar sin cuenta y sin conexión. Sin sesión, la parte de nube no existe y todo sigue funcionando en el dispositivo.",
        alternatives = listOf(
            "Leer y escribir directamente en Supabase: más simple, pero deja la app inservible sin red o sin cuenta.",
            "Generar recetas con un LLM: descartado; las recetas salen de una búsqueda local sobre un catálogo propio, sin enviar el inventario fuera."
        )
    ),
    result = "Disponible en las dos tiendas. La web pública, con privacidad y borrado de cuenta, está en línea en neverachefai.com.",
    tools = listOf(
        ToolUse("Android Studio", "Desarrollo del módulo compartido y de los arranques de Android e iOS."),
        ToolUse("Supabase", "Inicio de sesión, datos con permisos por fila y la función que borra la cuenta."),
        ToolUse("GitHub", "Actions publica la web en Cloudflare Pages con cada cambio."),
        ToolUse("Asistentes de IA", "Trabajan con reglas acotadas: un AGENTS.md en la raíz y otro en cada zona del código.")
    ),
    links = listOf(ProjectLink("Abrir neverachefai.com", "https://neverachefai.com/")),
    preview = ProjectPreview(
        image = Res.drawable.portfolio_card_neverachef,
        description = "Pantalla de NeveraChef: «¿Qué tienes en la nevera?» con recetas sugeridas"
    )
)

internal val projectCases = listOf(
    neverachefCase,
    ProjectCase(
        slug = "permissionprotect",
        name = "PermissionProtect",
        kind = "App Android · Kotlin y Jetpack Compose",
        status = "Publicada en Google Play",
        summary = "Enseña qué permisos usa cada app instalada en el móvil.",
        problem = "Ver de un vistazo qué permisos tiene cada app instalada, sin crear cuentas ni enviar datos a ningún servidor.",
        contribution = "Diseño y desarrollo de la app y su publicación en Google Play.",
        decision = Decision(
            choice = "Cargar las apps instaladas en páginas de 36.",
            why = "Con muchas apps instaladas, leerlas todas antes de pintar retrasa la lista. Por páginas, lo primero aparece enseguida.",
            alternatives = listOf(
                "Leer todas las apps al abrir: más simple, pero la primera pantalla espera a la lectura completa.",
                "Un servidor con la información de permisos: descartado; todo se lee del propio dispositivo, sin cuenta."
            )
        ),
        result = "La app está publicada en Google Play y funciona sin servidor ni cuenta.",
        tools = listOf(
            ToolUse("Android Studio", "Compose, Hilt y WorkManager para reactivar los anuncios tras la recompensa.")
        ),
        links = listOf(
            ProjectLink(
                "Ver en Google Play",
                "https://play.google.com/store/apps/details?id=es.permissionprotect&hl=es"
            )
        ),
        preview = ProjectPreview(
            image = Res.drawable.portfolio_card_permission,
            description = "Pantalla de PermissionProtect: «Permisos bajo control» con la lista de apps"
        )
    ),
    ProjectCase(
        slug = "glassmorphism-compose",
        name = "Glassmorphism Compose",
        kind = "Librería open source · Compose, Kotlin y C++",
        status = "Código público en GitHub",
        summary = "Efecto de cristal esmerilado en Compose con un solo modificador.",
        problem = "Aplicar un efecto de cristal en Jetpack Compose sin reescribir cada pantalla y sin dejar fuera los móviles anteriores a Android 12.",
        contribution = "La librería, su motor nativo y una app de muestra con nueve ejemplos.",
        decision = Decision(
            choice = "Desenfoque del sistema (RenderEffect) en Android 12 o superior, y uno propio en C++ en las versiones anteriores.",
            why = "Cubre desde Android 9 sin renunciar al camino nativo donde existe. Un Modifier.Node con caché solo recalcula si cambian el tamaño o la configuración.",
            alternatives = listOf(
                "Solo Android 12 o superior: menos código, pero deja fuera los dispositivos más antiguos.",
                "Solo el motor en C++: un único camino, pero más trabajo en móviles que ya lo resuelven de serie."
            )
        ),
        result = "Se usa con Modifier.glassMorphism { radius = 10 }. El código y la muestra están en GitHub.",
        tools = listOf(
            ToolUse("Android Studio", "Compose, Modifier.Node y JNI con CMake para el desenfoque nativo."),
            ToolUse("GitHub", "Código y capturas públicas del repositorio.")
        ),
        links = listOf(ProjectLink("Ver código en GitHub", "https://github.com/Deiivid/Glassmorphism-Compose"))
    ),
    ProjectCase(
        slug = "clean-architecture",
        name = "Clean Architecture KMP",
        kind = "Proyecto de referencia · Android e iOS",
        status = "Código público en GitHub",
        summary = "Cómo monto una app: dominio, datos y presentación separados, con la interfaz compartida.",
        problem = "Tener una referencia pública de cómo estructuro una app real para Android e iOS, con capas claras y pruebas.",
        contribution = "Catálogo de Rick and Morty en Kotlin Multiplatform, con módulos por función, inyección con Koin y análisis estático.",
        decision = Decision(
            choice = "Errores tipados que cruzan la capa de datos; la cancelación se relanza.",
            why = "La interfaz decide qué mostrar según un error conocido, y cancelar una carga nunca se confunde con un fallo.",
            alternatives = listOf(
                "Dejar subir las excepciones hasta la interfaz: menos código, pero cada pantalla adivina qué falló.",
                "Un resultado genérico sin tipo de error: oculta la diferencia entre sin red, error del servidor y cancelación."
            )
        ),
        result = "Pruebas en Android y en el simulador de iOS, Detekt y ktlint. Las funciones dependen del dominio, nunca de los datos ni entre ellas.",
        tools = listOf(
            ToolUse("Android Studio", "Módulos por función y pruebas de ViewModel compartidas."),
            ToolUse("GitHub", "Integración continua que pasa pruebas y análisis en cada cambio."),
            ToolUse("Asistentes de IA", "Reglas en AGENTS.md por zona; el comportamiento cambia primero en el diseño y las pruebas.")
        ),
        links = listOf(
            ProjectLink("Ver código en GitHub", "https://github.com/Deiivid/Android-Clean-Architecture-Sample")
        )
    )
)

internal fun findCase(slug: String): ProjectCase? = projectCases.firstOrNull { it.slug == slug }

/** Ejemplo de «Cómo trabajo»: el propio rediseño de este portfolio, comprobable en esta página. */
internal data class Iteration(
    val label: String,
    val title: String,
    val points: List<String>
)

internal val workflowIterations = listOf(
    Iteration(
        label = "Iteración 1",
        title = "Tarjetas como imagen",
        points = listOf(
            "El nombre y la descripción de cada proyecto estaban dentro de una imagen.",
            "Un solo botón en la portada: descargar el CV.",
            "No había forma de enlazar un proyecto concreto."
        )
    ),
    Iteration(
        label = "Iteración 2",
        title = "Fichas con dirección propia",
        points = listOf(
            "Cada proyecto cuenta problema, aportación, decisión y resultado en texto real.",
            "La portada ofrece ver proyectos y contactar.",
            "Cada ficha tiene su enlace y al volver el listado sigue donde estaba."
        )
    )
)

internal data class WorkStep(val title: String, val body: String, val code: String? = null)

internal val workflowSteps = listOf(
    WorkStep(
        title = "Decisión",
        body = "Cada proyecto tiene una dirección propia para poder compartirlo. Descarté una ventana emergente sin dirección: no se puede enlazar ni recuperar con el botón Atrás."
    ),
    WorkStep(
        title = "Implementación",
        body = "Una ruta sellada se lee y se escribe en el historial del navegador. La posición del listado vive fuera de la pantalla, así sobrevive al ir y volver.",
        code = "#/proyectos/neverachef"
    ),
    WorkStep(
        title = "Prueba",
        body = "Abrir el enlace en una pestaña nueva lleva a la ficha; Atrás devuelve el listado en la misma posición. Revisado en móvil y escritorio, con teclado."
    )
)

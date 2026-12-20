package com.tendondiario.app

/**
 * workSec = 0 significa ejercicio por repeticiones (sin temporizador).
 * EJEMPLOS: reemplaza estas rutinas por las que te indique tu kinesiólogo o fisioterapeuta.
 */
data class Exercise(
    val name: String,
    val info: String,
    val sets: Int = 1,
    val workSec: Int = 0,
    val restSec: Int = 0
)

data class Routine(val zone: String, val exercises: List<Exercise>)

object Routines {
    val all = listOf(
        Routine(
            "Rodilla (tendón rotuliano)", listOf(
                Exercise("Calentamiento: caminata suave o bicicleta", "5 min"),
                Exercise("Sentadilla isométrica en pared", "5 × 30 s", 5, 30, 30),
                Exercise("Extensión isométrica de rodilla sentado", "5 × 30 s", 5, 30, 30),
                Exercise("Sentadilla lenta (3 s bajando, 3 s subiendo)", "3 × 12 repeticiones"),
                Exercise("Estiramiento suave de cuádriceps", "2 × 30 s", 2, 30, 10)
            )
        ),
        Routine(
            "Tobillo (tendón de Aquiles)", listOf(
                Exercise("Calentamiento: caminata suave", "5 min"),
                Exercise("Elevación de talones isométrica (mantener arriba)", "5 × 30 s", 5, 30, 30),
                Exercise("Elevación de talones lenta con ambas piernas", "3 × 15 repeticiones"),
                Exercise("Descenso lento de talón en escalón", "3 × 12 repeticiones"),
                Exercise("Estiramiento de gemelo", "2 × 30 s", 2, 30, 10)
            )
        ),
        Routine(
            "Hombro (manguito rotador)", listOf(
                Exercise("Movimientos pendulares del brazo", "1 × 60 s", 1, 60, 0),
                Exercise("Rotación externa isométrica contra la pared", "5 × 30 s", 5, 30, 30),
                Exercise("Rotación externa con banda elástica", "3 × 12 repeticiones"),
                Exercise("Retracción de escápulas con banda", "3 × 12 repeticiones"),
                Exercise("Estiramiento cruzado de hombro", "2 × 30 s", 2, 30, 10)
            )
        ),
        Routine(
            "Codo (epicondilitis)", listOf(
                Exercise("Extensión isométrica de muñeca", "5 × 30 s", 5, 30, 30),
                Exercise("Extensión de muñeca lenta con peso ligero", "3 × 15 repeticiones"),
                Exercise("Giro de antebrazo con peso ligero", "3 × 12 repeticiones"),
                Exercise("Estiramiento de antebrazo", "2 × 30 s", 2, 30, 10)
            )
        ),
        Routine(
            "Cadera (glúteo medio)", listOf(
                Exercise("Puente de glúteos isométrico", "5 × 30 s", 5, 30, 30),
                Exercise("Abducción de cadera acostado", "3 × 12 repeticiones"),
                Exercise("Caminata lateral con banda elástica", "3 × 10 pasos"),
                Exercise("Estiramiento de cadera", "2 × 30 s", 2, 30, 10)
            )
        )
    )
}

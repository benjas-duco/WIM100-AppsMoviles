package com.example.wim_100.pantallas

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.wim_100.Rutas
import android.widget.Toast
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.wim_100.datos.EvaluacionEnCurso
import com.example.wim_100.datos.SesionUsuario
import com.example.wim_100.red.Api
import com.example.wim_100.red.Repositorio
import com.example.wim_100.red.Sesion
import kotlinx.coroutines.launch
import java.io.IOException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val contexto = LocalContext.current
    // Estado de Compose: además de bloquear toques repetidos, deshabilita los botones en pantalla
    var ocupado by remember { mutableStateOf(false) }

    fun irALogin() {
        Sesion.borrar()
        SesionUsuario.cerrarSesion()
        navController.navigate(Rutas.LOGIN) { popUpTo(0) { inclusive = true } }
    }

    /**
     * Corre la llamada a la API; solo si sale bien ejecuta alTerminar.
     * Si ya hay una llamada en curso, ignora el toque (evita enviar lo mismo dos veces).
     */
    fun llamar(bloque: suspend () -> Unit, alTerminar: () -> Unit) {
        if (ocupado) return
        ocupado = true
        scope.launch {
            var exito = false
            try {
                bloque()
                exito = true
                alTerminar()
            } catch (e: Api.SesionExpirada) {
                Toast.makeText(contexto, e.message, Toast.LENGTH_LONG).show()
                irALogin() // solo un refresh fallido cierra la sesión
            } catch (e: Api.ErrorApi) {
                Toast.makeText(contexto, e.message, Toast.LENGTH_LONG).show() // un 403 no cierra sesión
            } catch (e: IOException) {
                Toast.makeText(contexto, "Sin conexión con el servidor", Toast.LENGTH_LONG).show()
            } finally {
                // Si salió bien, la pantalla sigue visible mientras dura la animación de salida:
                // se mantiene bloqueado hasta que termine, para que no entren toques de más.
                if (exito) delay(600)
                ocupado = false
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(350))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(350))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(350))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(350))
        }
    ) {

        composable(Rutas.LOGIN) {
            PantallaLogin(
                onIngresar = {
                    navController.navigate(Rutas.MENU) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.MENU) {
            PantallaMenu(
                onAgregar = { navController.navigate(Rutas.AGREGAR) },
                onEvaluar = { id -> navController.navigate(Rutas.evaluar(id)) },
                onAdministrarCriterios = { navController.navigate(Rutas.EDITAR_CRITERIOS) },
                onCerrarSesion = { irALogin() }
            )
        }

        composable(
            route = Rutas.EVALUAR,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            val id = entrada.arguments?.getInt("id") ?: return@composable
            PantallaEvaluacion(
                postulanteId = id,
                onCancelar = { navController.popBackStack() },
                onTerminar = { resultado ->
                    EvaluacionEnCurso.resultado = resultado
                    navController.navigate(Rutas.resultado(id))
                }
            )
        }

        composable(
            route = Rutas.RESULTADO,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            val id = entrada.arguments?.getInt("id") ?: return@composable
            PantallaResultado(
                postulanteId = id,
                enviando = ocupado,
                onReevaluar = { navController.popBackStack() },
                onTerminarProceso = { aprobado ->
                    llamar(
                        bloque = { Repositorio.cambiarEstado(id, aprobado) },
                        alTerminar = { navController.popBackStack(Rutas.MENU, inclusive = false) }
                    )
                }
            )
        }

        composable(Rutas.AGREGAR) {
            PantallaAgregar(
                enviando = ocupado,
                onCancelar = { navController.popBackStack() },
                onGuardar = { postulante ->
                    llamar(
                        bloque = { Repositorio.agregarPostulante(postulante) },
                        alTerminar = { navController.popBackStack() }
                    )
                }
            )
        }

        composable(Rutas.EDITAR_CRITERIOS) {
            PantallaCriterios(
                enviando = ocupado,
                onCancelar = { navController.popBackStack() },
                onGuardar = { nuevos ->
                    llamar(
                        bloque = { Repositorio.guardarCriterios(nuevos) },
                        alTerminar = { navController.popBackStack() }
                    )
                }
            )
        }
    }
}
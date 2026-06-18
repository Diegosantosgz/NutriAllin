package com.nutriallin.util;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.prefs.Preferences;


public class SincronizacionAutomaticaSupabase {

    private static final int minutosEntreCopias = 15;
    private static final String claveSincronizacionAutomatica = "autosync_supabase";
    private static final Preferences preferencias = Preferences.userNodeForPackage(SincronizacionAutomaticaSupabase.class);
    private static ScheduledExecutorService ejecutor;

    private SincronizacionAutomaticaSupabase() {
    }

    // Inicia una tarea en segundo plano para sincronizar periodicamente
    public static void iniciar() {
        if (ejecutor != null && !ejecutor.isShutdown()) {
            return;
        }

        // El hilo es daemon para que no impida cerrar la aplicacion
        ejecutor = Executors.newSingleThreadScheduledExecutor(tarea -> {
            Thread hilo = new Thread(tarea);
            hilo.setDaemon(true);
            hilo.setName("nutriallin-autosync-supabase");
            return hilo;
        });

        // Espera 15 minutos antes de la primera copia y repite cada 15 minutos
        ejecutor.scheduleWithFixedDelay(
                SincronizacionAutomaticaSupabase::sincronizarSiEsPosible,
                minutosEntreCopias,
                minutosEntreCopias,
                TimeUnit.MINUTES);
    }

    // Detiene la tarea automatica cuando se cierra la aplicacion
    public static void detener() {
        if (ejecutor != null) {
            ejecutor.shutdownNow();
            ejecutor = null;
        }
    }

    public static boolean estaActivada() {
        return preferencias.getBoolean(claveSincronizacionAutomatica, true);
    }

    public static void establecerActivada(boolean activada) {
        preferencias.putBoolean(claveSincronizacionAutomatica, activada);
    }

    // Sube una copia solo si hay configuracion, credenciales y sincronizacion activada
    private static void sincronizarSiEsPosible() {
        if (!estaActivada() || !SincronizacionSupabase.estaConfigurado() || !SesionUsuario.tieneCredencialesSupabase()) {
            return;
        }

        try {
            SincronizacionSupabase sincronizacionSupabase = new SincronizacionSupabase();
            sincronizacionSupabase.iniciarSesionOCrearCuenta(
                    SesionUsuario.getEmailUsuario(),
                    SesionUsuario.getPasswordTemporal());
            sincronizacionSupabase.subirCopiaActual();
        } catch (Exception e) {
          
        }
    }
}

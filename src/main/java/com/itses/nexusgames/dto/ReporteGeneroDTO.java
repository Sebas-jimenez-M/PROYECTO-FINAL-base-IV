package com.itses.nexusgames.dto;

/**
 * Resultado de agregación para el resumen de catálogo agrupado por género.
 */
public record ReporteGeneroDTO(
        String genero,
        long totalTitulos,
        long stockTotal,
        double precioPromedio
) {
}

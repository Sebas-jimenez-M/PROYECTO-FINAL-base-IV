package com.itses.nexusgames.dto;

/**
 * Resultado de agregación para ventas reales agrupadas por plataforma mediante {@code $unwind}.
 */
public record ReporteVentasPlataformaDTO(
        String plataforma,
        long unidadesVendidas,
        double ingresosTotales
) {
}

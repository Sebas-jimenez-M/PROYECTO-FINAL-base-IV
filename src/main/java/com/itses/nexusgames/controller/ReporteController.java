package com.itses.nexusgames.controller;

import com.itses.nexusgames.dto.ReporteGeneroDTO;
import com.itses.nexusgames.dto.ReporteVentasPlataformaDTO;
import com.itses.nexusgames.service.ReporteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Controlador MVC para la vista estadística alimentada por Aggregation Pipelines.
 */
@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping
    public String verReportes(Model model) {
        List<ReporteGeneroDTO> estadisticasGenero = reporteService.obtenerEstadisticasPorGenero();
        List<ReporteVentasPlataformaDTO> ventasPlataforma = reporteService.obtenerVentasPorPlataforma();

        long maxStockGenero = estadisticasGenero.stream()
                .mapToLong(ReporteGeneroDTO::stockTotal)
                .max()
                .orElse(1L);
        long totalStockCatalogo = estadisticasGenero.stream()
                .mapToLong(ReporteGeneroDTO::stockTotal)
                .sum();
        long totalTitulosCatalogo = estadisticasGenero.stream()
                .mapToLong(ReporteGeneroDTO::totalTitulos)
                .sum();

        double totalIngresos = ventasPlataforma.stream()
                .mapToDouble(ReporteVentasPlataformaDTO::ingresosTotales)
                .sum();
        long totalUnidadesVendidas = ventasPlataforma.stream()
                .mapToLong(ReporteVentasPlataformaDTO::unidadesVendidas)
                .sum();

        model.addAttribute("estadisticasGenero", estadisticasGenero);
        model.addAttribute("ventasPlataforma", ventasPlataforma);
        model.addAttribute("maxStockGenero", Math.max(maxStockGenero, 1L));
        model.addAttribute("totalStockCatalogo", totalStockCatalogo);
        model.addAttribute("totalTitulosCatalogo", totalTitulosCatalogo);
        model.addAttribute("totalIngresos", totalIngresos);
        model.addAttribute("totalUnidadesVendidas", totalUnidadesVendidas);
        return "reportes/index";
    }
}

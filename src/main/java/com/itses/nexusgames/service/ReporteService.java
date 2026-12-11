package com.itses.nexusgames.service;

import com.itses.nexusgames.dto.ReporteGeneroDTO;
import com.itses.nexusgames.dto.ReporteVentasPlataformaDTO;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de analítica basado en MongoDB Aggregation Pipeline mediante {@link MongoTemplate}.
 */
@Service
public class ReporteService {

    private final MongoTemplate mongoTemplate;

    public ReporteService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    /**
     * Pipeline 1: agrupa {@code videojuegos} por {@code genero} calculando
     * conteo de títulos, suma de stock y promedio de precio.
     */
    public List<ReporteGeneroDTO> obtenerEstadisticasPorGenero() {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.group("genero")
                        .count().as("totalTitulos")
                        .sum("stock").as("stockTotal")
                        .avg("precio").as("precioPromedio"),
                Aggregation.project("totalTitulos", "stockTotal", "precioPromedio")
                        .and("_id").as("genero"),
                Aggregation.sort(Sort.Direction.DESC, "totalTitulos")
        );

        return mongoTemplate
                .aggregate(aggregation, "videojuegos", ReporteGeneroDTO.class)
                .getMappedResults();
    }

    /**
     * Pipeline 2: aplica {@code $unwind} sobre {@code pedidos.items} (excluyendo pedidos cancelados)
     * y agrupa por {@code items.plataforma} para obtener unidades vendidas e ingresos totales.
     */
    public List<ReporteVentasPlataformaDTO> obtenerVentasPorPlataforma() {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("estado").ne("CANCELADO")),
                Aggregation.unwind("items"),
                Aggregation.group("items.plataforma")
                        .sum("items.cantidad").as("unidadesVendidas")
                        .sum("items.subtotal").as("ingresosTotales"),
                Aggregation.project("unidadesVendidas", "ingresosTotales")
                        .and("_id").as("plataforma"),
                Aggregation.sort(Sort.Direction.DESC, "ingresosTotales")
        );

        return mongoTemplate
                .aggregate(aggregation, "pedidos", ReporteVentasPlataformaDTO.class)
                .getMappedResults();
    }
}

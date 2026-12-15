package cl.duoc.fuerzafit.controller;

import cl.duoc.fuerzafit.model.*;

public class FormularioPlanController {
    public PlanEntrenamiento construirPlan(
            String codigo,
            Socio socio,
            String tipoPlan,
            String nombrePlan,
            String duracionTexto,
            String precioBaseTexto,
            EstadoPlan estado,
            String sesionesTexto,
            String zona,
            String horasTexto,
            String modalidad,
            String diasPresencialesTexto,
            String porcentajeRemotoTexto
    ) {
        if (tipoPlan == null || tipoPlan.isBlank()) {
            throw new ValidacionException("Debe seleccionar un tipo de plan.");
        }

        int duracion = parsearEntero(duracionTexto, "La duración en semanas debe ser un número entero.");
        double precioBase = parsearDouble(precioBaseTexto, "El precio base debe ser un número válido.");
        EstadoPlan estadoFinal = (estado != null) ? estado : EstadoPlan.CREADO;

        return switch (tipoPlan) {
            case "PRESENCIAL" -> {
                int sesiones = parsearEntero(sesionesTexto, "Las sesiones semanales deben ser un número entero.");
                yield new PlanPresencial(codigo, socio, nombrePlan, duracion, precioBase, estadoFinal, sesiones, zona);
            }
            case "ONLINE" -> {
                int horas = parsearEntero(horasTexto, "Las horas de seguimiento deben ser un número entero.");
                yield new PlanOnline(codigo, socio, nombrePlan, duracion, precioBase, estadoFinal, horas, modalidad);
            }
            case "MIXTO" -> {
                int dias = parsearEntero(diasPresencialesTexto, "Los días presenciales deben ser un número entero.");
                int porcentaje = parsearEntero(porcentajeRemotoTexto, "El porcentaje remoto debe ser un número entero.");
                yield new PlanMixto(codigo, socio, nombrePlan, duracion, precioBase, estadoFinal, dias, porcentaje);
            }
            default -> throw new ValidacionException("Tipo de plan no válido: " + tipoPlan);
        };
    }

    private int parsearEntero(String valor, String mensajeError) {
        if (valor == null) {
            throw new ValidacionException(mensajeError);
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (Exception e) {
            throw new ValidacionException(mensajeError);
        }
    }

    private double parsearDouble(String valor, String mensajeError) {
        if (valor == null) {
            throw new ValidacionException(mensajeError);
        }
        try {
            return Double.parseDouble(valor.trim().replace(",", "."));
        } catch (Exception e) {
            throw new ValidacionException(mensajeError);
        }
    }
}

package com.example.demo.controller;

import com.example.demo.model.Prestamo;
import com.example.demo.repository.PrestamoRepository;
import com.example.demo.repository.ElementoRepository;
import com.example.demo.service.QrService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class InicioController {

    private final PrestamoRepository prestamoRepository;
    private final QrService qrService;
    private final ElementoRepository elementoRepository;

    public InicioController(
            PrestamoRepository prestamoRepository,
            QrService qrService,
            ElementoRepository elementoRepository) {

        this.prestamoRepository = prestamoRepository;
        this.qrService = qrService;
        this.elementoRepository = elementoRepository;
    }

    // MOSTRAR PANTALLA PRINCIPAL
    @GetMapping("/")
    public String inicio(Model model) {

        List<Prestamo> prestamos = prestamoRepository.findAll();

        long total = prestamos.size();

        long pendientes = prestamos.stream()
                .filter(p -> "PENDIENTE".equals(p.getEstado()))
                .count();

        long devueltos = prestamos.stream()
                .filter(p -> "DEVUELTO".equals(p.getEstado()))
                .count();

        // GENERAR CODIGOS QR
        Map<Long, String> codigosQR = new HashMap<>();

        for (Prestamo prestamo : prestamos) {
            String qr = qrService.generarQR(prestamo.getId());
            codigosQR.put(prestamo.getId(), qr);
        }

        model.addAttribute("listaElementos",
                elementoRepository.findAllByOrderByNombreAsc());
        model.addAttribute("prestamos", prestamos);
        model.addAttribute("totalPrestamos", total);
        model.addAttribute("prestamosPendientes", pendientes);
        model.addAttribute("devolucionesRealizadas", devueltos);
        model.addAttribute("codigosQR", codigosQR);

        return "index";
    }

    // GUARDAR NUEVO PRESTAMO
    @PostMapping("/guardar-prestamo")
    public String guardarPrestamo(@ModelAttribute Prestamo prestamo) {

        prestamo.setEstado("PENDIENTE");
        prestamo.setFechaDevolucion(null);

        prestamoRepository.save(prestamo);

        return "redirect:/";
    }

    // REGISTRAR DEVOLUCION MANUAL
    @PostMapping("/devolver/{id}")
    public String registrarDevolucion(@PathVariable Long id) {

        Prestamo prestamo = buscarPrestamo(id);

        if ("PENDIENTE".equals(prestamo.getEstado())) {

            prestamo.setEstado("DEVUELTO");
            prestamo.setFechaDevolucion(LocalDate.now());

            prestamoRepository.save(prestamo);
        }

        return "redirect:/";
    }

    // CAMBIAR ESTADO MANUALMENTE
    @PostMapping("/cambiar-estado/{id}")
    public String cambiarEstado(@PathVariable Long id) {

        Prestamo prestamo = buscarPrestamo(id);

        if ("PENDIENTE".equals(prestamo.getEstado())) {

            prestamo.setEstado("DEVUELTO");
            prestamo.setFechaDevolucion(LocalDate.now());

        } else if ("DEVUELTO".equals(prestamo.getEstado())) {

            prestamo.setEstado("PENDIENTE");
            prestamo.setFechaDevolucion(null);
        }

        prestamoRepository.save(prestamo);

        return "redirect:/";
    }

    // MOSTRAR FORMULARIO DE EDICION
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEdicion(
            @PathVariable Long id,
            Model model) {

        Prestamo prestamo = buscarPrestamo(id);

        model.addAttribute("prestamo", prestamo);

        return "editar-prestamo";
    }

    // GUARDAR CAMBIOS DEL PRESTAMO
    @PostMapping("/editar/{id}")
    public String editarPrestamo(
            @PathVariable Long id,
            @ModelAttribute Prestamo datos) {

        Prestamo prestamo = buscarPrestamo(id);

        prestamo.setNombreApellido(datos.getNombreApellido());
        prestamo.setTipoDestinatario(datos.getTipoDestinatario());
        prestamo.setFechaPrestamo(datos.getFechaPrestamo());
        prestamo.setElementos(datos.getElementos());

        prestamoRepository.save(prestamo);

        return "redirect:/";
    }

    // REGISTRAR OBSERVACIONES
    @PostMapping("/registrar-observacion/{id}")
    public String registrarObservacion(
            @PathVariable Long id,
            @RequestParam String tipoObservacion,
            @RequestParam String descripcion) {

        Prestamo prestamo = buscarPrestamo(id);

        // VALIDAR LOS DATOS
        if (tipoObservacion == null || tipoObservacion.isBlank()
                || descripcion == null || descripcion.isBlank()) {

            return "redirect:/";
        }

        // CREAR LA NUEVA OBSERVACION CON FECHA
        String nuevaObservacion =
                "[" + LocalDate.now() + "] "
                + tipoObservacion.trim()
                + ": "
                + descripcion.trim();

        // CONSERVAR LAS OBSERVACIONES ANTERIORES
        String observacionActual = prestamo.getIncidencia();

        String resultado;

        if (observacionActual == null || observacionActual.isBlank()) {

            resultado = nuevaObservacion;

        } else {

            resultado = observacionActual
                    + "\n"
                    + nuevaObservacion;
        }

        // VERIFICAR EL LIMITE DE 1000 CARACTERES
        if (resultado.length() > 1000) {
            return "redirect:/";
        }

        // GUARDAR LAS OBSERVACIONES
        prestamo.setIncidencia(resultado);

        prestamoRepository.save(prestamo);

        return "redirect:/";
    }

    // ABRIR ESCANER QR
    @GetMapping("/escaner")
    public String mostrarEscaner() {
        return "escaner";
    }

    // REGISTRAR DEVOLUCION MEDIANTE QR
    @PostMapping("/devolver-qr")
    public String registrarDevolucionQR(
            @RequestParam String codigo) {

        try {

            if (codigo == null ||
                    !codigo.matches("SIGRES-\\d+")) {

                return "redirect:/";
            }

            Long id = Long.parseLong(codigo.substring(7));

            Prestamo prestamo = prestamoRepository.findById(id)
                    .orElse(null);

            if (prestamo != null &&
                    "PENDIENTE".equals(prestamo.getEstado())) {

                prestamo.setEstado("DEVUELTO");
                prestamo.setFechaDevolucion(LocalDate.now());

                prestamoRepository.save(prestamo);
            }

        } catch (NumberFormatException e) {
            return "redirect:/";
        }

        return "redirect:/";
    }

    // EXPORTAR HISTORIAL DE PRESTAMOS A EXCEL
    @GetMapping("/exportar-excel")
    public void exportarExcel(HttpServletResponse response)
            throws IOException {

        List<Prestamo> prestamos = prestamoRepository.findAll();

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Historial_SIGRES.xlsx");

        try (Workbook libro = new XSSFWorkbook()) {

            Sheet hoja = libro.createSheet("Historial de prestamos");

            // ENCABEZADOS
            String[] encabezados = {
                    "N° Registro",
                    "Nombre y apellido",
                    "Destinatario",
                    "Fecha del préstamo",
                    "Elemento/s",
                    "Estado",
                    "Fecha de devolución",
                    "Observaciones"
            };

            Row filaEncabezado = hoja.createRow(0);

            // ESTILO DEL ENCABEZADO
            CellStyle estiloEncabezado = libro.createCellStyle();

            Font fuente = libro.createFont();
            fuente.setBold(true);
            fuente.setColor(IndexedColors.WHITE.getIndex());

            estiloEncabezado.setFont(fuente);
            estiloEncabezado.setFillForegroundColor(
                    IndexedColors.DARK_BLUE.getIndex());
            estiloEncabezado.setFillPattern(
                    FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i < encabezados.length; i++) {

                Cell celda = filaEncabezado.createCell(i);
                celda.setCellValue(encabezados[i]);
                celda.setCellStyle(estiloEncabezado);
            }

            // CARGAR LOS REGISTROS
            int numeroFila = 1;

            for (Prestamo prestamo : prestamos) {

                Row fila = hoja.createRow(numeroFila++);

                fila.createCell(0).setCellValue(
                        prestamo.getId() != null
                                ? prestamo.getId().doubleValue() : 0);

                fila.createCell(1).setCellValue(
                        prestamo.getNombreApellido() != null
                                ? prestamo.getNombreApellido() : "");

                fila.createCell(2).setCellValue(
                        prestamo.getTipoDestinatario() != null
                                ? prestamo.getTipoDestinatario() : "");

                fila.createCell(3).setCellValue(
                        prestamo.getFechaPrestamo() != null
                                ? prestamo.getFechaPrestamo().toString() : "");

                fila.createCell(4).setCellValue(
                        prestamo.getElementos() != null
                                ? prestamo.getElementos() : "");

                fila.createCell(5).setCellValue(
                        prestamo.getEstado() != null
                                ? prestamo.getEstado() : "");

                fila.createCell(6).setCellValue(
                        prestamo.getFechaDevolucion() != null
                                ? prestamo.getFechaDevolucion().toString() : "");

                fila.createCell(7).setCellValue(
                        prestamo.getIncidencia() != null
                                ? prestamo.getIncidencia() : "");
            }

            // AJUSTAR EL ANCHO DE LAS COLUMNAS
            for (int i = 0; i < encabezados.length; i++) {
                hoja.autoSizeColumn(i);
            }

            // GENERAR ARCHIVO
            libro.write(response.getOutputStream());
        }
    }

    // BUSCAR PRESTAMO POR ID
    private Prestamo buscarPrestamo(Long id) {

        return prestamoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Préstamo no encontrado"));
    }
}
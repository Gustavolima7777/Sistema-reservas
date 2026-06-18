package com.gustavo.sistemareservas.controller;

import com.gustavo.sistemareservas.model.Reserva;
import com.gustavo.sistemareservas.model.StatusReservas;
import com.gustavo.sistemareservas.model.Morador;
import com.gustavo.sistemareservas.repository.EspacoRepository;
import com.gustavo.sistemareservas.repository.MoradorRepository;
import com.gustavo.sistemareservas.repository.ReservasRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

// IMPORTS SIMPLIFICADOS DO OPENPDF
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
public class ReservasController {

    @Autowired
    private ReservasRepository reservasRepository;

    @Autowired
    private MoradorRepository moradorRepository;

    @Autowired
    private EspacoRepository espacoRepository;

    @GetMapping("/reservas")
    public String listarReservas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            Model model, HttpSession session) {

        String tipoUsuario = (String) session.getAttribute("tipoUsuario");
        if (tipoUsuario == null) return "redirect:/";

        List<Reserva> listaFiltrada;

        if ("SINDICO".equals(tipoUsuario)) {
            if (dataInicio != null && dataFim != null) {
                listaFiltrada = reservasRepository.findByDataReservaBetween(dataInicio, dataFim);
            } else {
                listaFiltrada = reservasRepository.findAll();
            }
            model.addAttribute("reservas", listaFiltrada);
        } else if ("MORADOR".equals(tipoUsuario)) {
            Morador moradorLogado = (Morador) session.getAttribute("moradorAtivo");
            if (dataInicio != null && dataFim != null) {
                listaFiltrada = reservasRepository.findByMoradorAndDataReservaBetween(moradorLogado, dataInicio, dataFim);
            } else {
                listaFiltrada = reservasRepository.findByMorador(moradorLogado);
            }
            model.addAttribute("reservas", listaFiltrada);
        }

        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);

        return "listar-reservas";
    }

    // ======================================================================
    // ROTA BLINDADA DE GERAÇÃO DO PDF (Método nativo de Servlet)
    // ======================================================================
    @GetMapping("/reservas/relatorio")
    public void gerarRelatorioPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            HttpServletResponse response, HttpSession session) throws IOException {

        String tipoUsuario = (String) session.getAttribute("tipoUsuario");
        if (!"SINDICO".equals(tipoUsuario)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            return;
        }

        try {
            List<Reserva> reservas;
            if (dataInicio != null && dataFim != null) {
                reservas = reservasRepository.findByDataReservaBetween(dataInicio, dataFim);
            } else {
                reservas = reservasRepository.findAll();
            }

            // Força o navegador a entender que é um arquivo obrigatório para download
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=\"relatorio-reservas.pdf\"");

            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, response.getOutputStream());

            document.open();

            Paragraph titulo = new Paragraph("Relatorio de Reservas - CondoGestao");
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(20);
            document.add(titulo);

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2.5f, 1.5f, 2.5f, 2.0f, 2.0f, 2.0f});

            String[] headers = {"Morador", "Unidade", "Espaço", "Data", "Horário", "Status"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h));
                cell.setBackgroundColor(Color.LIGHT_GRAY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6);
                table.addCell(cell);
            }

            for (Reserva r : reservas) {
                String morador = r.getMorador() != null ? r.getMorador().getNome() : "-";
                String unidade = r.getMorador() != null ? r.getMorador().getUnidade() : "-";
                String espaco = r.getEspaco() != null ? r.getEspaco().getNome() : "-";
                String data = r.getDataReserva() != null ? r.getDataReserva().toString() : "-";
                String horario = r.getHorarioInicio() + " às " + r.getHorarioFim();
                String status = r.getStatus() != null ? r.getStatus().toString() : "-";

                PdfPCell c1 = new PdfPCell(new Phrase(morador));
                PdfPCell c2 = new PdfPCell(new Phrase(unidade));
                PdfPCell c3 = new PdfPCell(new Phrase(espaco));
                PdfPCell c4 = new PdfPCell(new Phrase(data));
                PdfPCell c5 = new PdfPCell(new Phrase(horario));
                PdfPCell c6 = new PdfPCell(new Phrase(status));

                c2.setHorizontalAlignment(Element.ALIGN_CENTER);
                c4.setHorizontalAlignment(Element.ALIGN_CENTER);
                c5.setHorizontalAlignment(Element.ALIGN_CENTER);
                c6.setHorizontalAlignment(Element.ALIGN_CENTER);

                table.addCell(c1);
                table.addCell(c2);
                table.addCell(c3);
                table.addCell(c4);
                table.addCell(c5);
                table.addCell(c6);
            }

            document.add(table);
            document.close();

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno ao gerar o PDF.");
        }
    }

    @GetMapping("/reservas/nova")
    public String telaNovaReserva(Model model) {
        model.addAttribute("reserva", new Reserva());
        model.addAttribute("listaMoradores", moradorRepository.findByAtivoTrueOrderByNomeAscUnidadeAsc());
        model.addAttribute("listaEspacos", espacoRepository.findByAtivoTrueOrderByNomeAsc());
        return "cadastrar-reserva";
    }

    @GetMapping("/reservas/editar/{id}")
    public String editarReserva(@PathVariable Long id, Model model) {
        Reserva reserva = reservasRepository.findById(id).orElse(null);
        if (reserva != null) {
            model.addAttribute("reserva", reserva);
            model.addAttribute("listaMoradores", moradorRepository.findByAtivoTrueOrderByNomeAscUnidadeAsc());
            model.addAttribute("listaEspacos", espacoRepository.findByAtivoTrueOrderByNomeAsc());
            return "cadastrar-reserva";
        }
        return "redirect:/reservas";
    }

    @PostMapping("/reservas/salvar")
    public String salvarReserva(Reserva reserva, Model model, HttpSession session) {
        String tipoUsuario = (String) session.getAttribute("tipoUsuario");

        if ("MORADOR".equals(tipoUsuario)) {
            Morador moradorLogado = (Morador) session.getAttribute("moradorAtivo");
            reserva.setMorador(moradorLogado);
        }

        boolean jaExiste = (reserva.getId() == null)
                ? reservasRepository.existsByEspacoAndDataReserva(reserva.getEspaco(), reserva.getDataReserva())
                : reservasRepository.existsByEspacoAndDataReservaAndIdNot(reserva.getEspaco(), reserva.getDataReserva(), reserva.getId());

        if (jaExiste) {
            model.addAttribute("erro", "Ops! Este espaço já está reservado para esta data.");
            model.addAttribute("listaMoradores", moradorRepository.findByAtivoTrueOrderByNomeAscUnidadeAsc());
            model.addAttribute("listaEspacos", espacoRepository.findByAtivoTrueOrderByNomeAsc());
            return "cadastrar-reserva";
        }

        if (reserva.getId() == null) {
            reserva.setStatus(StatusReservas.PENDENTE);
        } else {
            Reserva reservaAntiga = reservasRepository.findById(reserva.getId()).orElse(null);
            if (reservaAntiga != null) reserva.setStatus(reservaAntiga.getStatus());
        }

        reservasRepository.save(reserva);
        return "redirect:/reservas";
    }

    @GetMapping("/reservas/confirmar/{id}")
    public String confirmarReserva(@PathVariable Long id) {
        Reserva reserva = reservasRepository.findById(id).orElse(null);
        if (reserva != null) {
            reserva.setStatus(StatusReservas.CONFIRMADO);
            reservasRepository.save(reserva);
        }
        return "redirect:/reservas";
    }

    @GetMapping("/reservas/cancelar/{id}")
    public String cancelarReserva(@PathVariable Long id) {
        Reserva reserva = reservasRepository.findById(id).orElse(null);
        if (reserva != null) {
            reserva.setStatus(StatusReservas.CANCELADO);
            reservasRepository.save(reserva);
        }
        return "redirect:/reservas";
    }

    @GetMapping("/reservas/deletar/{id}")
    public String deletarReserva(@PathVariable Long id) {
        reservasRepository.deleteById(id);
        return "redirect:/reservas";
    }

    @GetMapping("/reservas/horarios-livres")
    @ResponseBody
    public List<String> getHorariosLivres(@RequestParam Long espacoId, @RequestParam String data, @RequestParam(required = false) Long reservaId) {
        LocalDate dataReserva = LocalDate.parse(data);
        List<Reserva> reservasDoDia = reservasRepository.findByEspacoIdAndDataReserva(espacoId, dataReserva);

        List<String> HORARIOS_PADRAO = Arrays.asList(
                "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00",
                "15:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00", "22:00"
        );
        List<String> horasLivres = new ArrayList<>();

        for (String horaStr : HORARIOS_PADRAO) {
            LocalTime horaAvaliada = LocalTime.parse(horaStr);
            boolean ocupado = false;

            for (Reserva r : reservasDoDia) {
                if (reservaId != null && r.getId().equals(reservaId)) continue;

                if ((horaAvaliada.isAfter(r.getHorarioInicio()) || horaAvaliada.equals(r.getHorarioInicio()))
                        && horaAvaliada.isBefore(r.getHorarioFim())) {
                    ocupado = true;
                    break;
                }
            }
            if (!ocupado) horasLivres.add(horaStr);
        }
        return horasLivres;
    }
}
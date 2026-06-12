package com.sighosp.service;

import com.sighosp.dto.LaboratorioDtos.*;
import com.sighosp.entity.*;
import com.sighosp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de Laboratorio – Sprint 4 (F-27, F-28, F-31).
 */
@Service
public class LaboratorioService {

    private final OrdenLaboratorioRepository ordenRepo;
    private final ResultadoLaboratorioRepository resultadoRepo;
    private final HistoriaClinicaRepository hceRepo;
    private final UsuarioRepository usuarioRepo;

    public LaboratorioService(OrdenLaboratorioRepository ordenRepo,
                               ResultadoLaboratorioRepository resultadoRepo,
                               HistoriaClinicaRepository hceRepo,
                               UsuarioRepository usuarioRepo) {
        this.ordenRepo = ordenRepo;
        this.resultadoRepo = resultadoRepo;
        this.hceRepo = hceRepo;
        this.usuarioRepo = usuarioRepo;
    }

    @Transactional
    public OrdenDetalle crearOrden(CrearOrdenRequest req, Long medicoId) {
        HistoriaClinica hce = hceRepo.findById(req.historiaClinicaId())
                .orElseThrow(() -> new RuntimeException("HCE no encontrada"));
        Usuario medico = usuarioRepo.findById(medicoId)
                .orElseThrow(() -> new RuntimeException("Médico no encontrado"));
        Usuario paciente = usuarioRepo.findById(req.pacienteId())
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

        OrdenLaboratorio orden = new OrdenLaboratorio();
        orden.setHistoriaClinica(hce);
        orden.setMedico(medico);
        orden.setPaciente(paciente);
        orden.setIndicaciones(req.indicaciones());
        orden = ordenRepo.save(orden);

        for (LineaOrdenRequest linea : req.examenes()) {
            ResultadoLaboratorio res = new ResultadoLaboratorio();
            res.setOrden(orden);
            res.setLoincCodigo(linea.loincCodigo());
            res.setNombreExamen(linea.nombreExamen());
            res.setEstadoResultado(ResultadoLaboratorio.EstadoResultado.PENDIENTE);
            resultadoRepo.save(res);
        }

        return toDetalle(ordenRepo.findById(orden.getId()).orElseThrow());
    }

    @Transactional
    public ResultadoResumen registrarResultado(RegistrarResultadoRequest req, Long laboratistaId) {
        ResultadoLaboratorio resultado = resultadoRepo.findById(req.resultadoId())
                .orElseThrow(() -> new RuntimeException("Resultado no encontrado"));
        Usuario laboratorista = usuarioRepo.findById(laboratistaId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        resultado.setValorResultado(req.valorResultado());
        resultado.setUnidadMedida(req.unidadMedida());
        resultado.setRangoReferencia(req.rangoReferencia());
        resultado.setEstadoResultado(req.estadoResultado());
        resultado.setObservaciones(req.observaciones());
        resultado.setRegistradoPor(laboratorista);
        resultado = resultadoRepo.save(resultado);

        // Actualizar estado de la orden si todos los resultados están completados
        OrdenLaboratorio orden = resultado.getOrden();
        List<ResultadoLaboratorio> todos = resultadoRepo.findByOrdenId(orden.getId());
        boolean todoCompleto = todos.stream()
                .allMatch(r -> r.getEstadoResultado() != ResultadoLaboratorio.EstadoResultado.PENDIENTE);
        if (todoCompleto) {
            orden.setEstado(OrdenLaboratorio.EstadoOrden.COMPLETADA);
            ordenRepo.save(orden);
        }

        return toResultadoResumen(resultado);
    }

    @Transactional(readOnly = true)
    public List<OrdenResumen> getOrdenesPaciente(Long pacienteId) {
        return ordenRepo.findByPacienteIdOrderByFechaSolicitudDesc(pacienteId)
                .stream().map(this::toResumen).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrdenResumen> getOrdenesMedico(Long medicoId) {
        return ordenRepo.findByMedicoIdOrderByFechaSolicitudDesc(medicoId)
                .stream().map(this::toResumen).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrdenDetalle getOrdenDetalle(Long ordenId) {
        return toDetalle(ordenRepo.findById(ordenId)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada")));
    }

    @Transactional(readOnly = true)
    public List<OrdenResumen> getTodasOrdenes() {
        return ordenRepo.findAll().stream().map(this::toResumen).collect(Collectors.toList());
    }

    // ---- Mappers ----

    private OrdenResumen toResumen(OrdenLaboratorio o) {
        List<ResultadoLaboratorio> res = resultadoRepo.findByOrdenId(o.getId());
        long completados = res.stream()
                .filter(r -> r.getEstadoResultado() != ResultadoLaboratorio.EstadoResultado.PENDIENTE).count();
        return new OrdenResumen(o.getId(), o.getCodigoOrden(),
                o.getPaciente().getNombreCompleto(), o.getMedico().getNombreCompleto(),
                o.getEstado(), o.getFechaSolicitud(), res.size(), (int) completados);
    }

    private OrdenDetalle toDetalle(OrdenLaboratorio o) {
        List<ResultadoLaboratorio> res = resultadoRepo.findByOrdenId(o.getId());
        return new OrdenDetalle(o.getId(), o.getCodigoOrden(),
                o.getPaciente().getNombreCompleto(), o.getMedico().getNombreCompleto(),
                o.getEstado(), o.getIndicaciones(), o.getFechaSolicitud(),
                res.stream().map(this::toResultadoResumen).collect(Collectors.toList()));
    }

    private ResultadoResumen toResultadoResumen(ResultadoLaboratorio r) {
        return new ResultadoResumen(r.getId(), r.getLoincCodigo(), r.getNombreExamen(),
                r.getValorResultado(), r.getUnidadMedida(), r.getRangoReferencia(),
                r.getEstadoResultado(), r.getFechaRegistro());
    }
}

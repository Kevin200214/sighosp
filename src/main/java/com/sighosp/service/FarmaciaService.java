package com.sighosp.service;

import com.sighosp.dto.FarmaciaDtos.*;
import com.sighosp.entity.*;
import com.sighosp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de Farmacia – Sprint 4 (F-29, F-30).
 */
@Service
public class FarmaciaService {

    private final MedicamentoInventarioRepository medRepo;
    private final DispensacionRepository dispRepo;
    private final PrescripcionRepository prescRepo;
    private final UsuarioRepository usuarioRepo;

    public FarmaciaService(MedicamentoInventarioRepository medRepo,
                            DispensacionRepository dispRepo,
                            PrescripcionRepository prescRepo,
                            UsuarioRepository usuarioRepo) {
        this.medRepo = medRepo;
        this.dispRepo = dispRepo;
        this.prescRepo = prescRepo;
        this.usuarioRepo = usuarioRepo;
    }

    @Transactional(readOnly = true)
    public List<MedicamentoResumen> getInventario() {
        return medRepo.findAll().stream().map(this::toResumen).collect(Collectors.toList());
    }

    @Transactional
    public MedicamentoResumen crearMedicamento(CrearMedicamentoRequest req) {
        MedicamentoInventario med = new MedicamentoInventario();
        med.setNombreMedicamento(req.nombreMedicamento());
        med.setCodigoAtc(req.codigoAtc());
        med.setFormaFarmaceutica(req.formaFarmaceutica());
        med.setConcentracion(req.concentracion());
        med.setStockDisponible(req.stockDisponible());
        if (req.stockMinimo() != null) med.setStockMinimo(req.stockMinimo());
        med.setFechaVencimiento(req.fechaVencimiento());
        med.setEstado(calcularEstado(med));
        return toResumen(medRepo.save(med));
    }

    @Transactional
    public DispensacionResumen dispensar(DispensarRequest req, Long farmaceuticoId) {
        MedicamentoInventario med = medRepo.findById(req.medicamentoId())
                .orElseThrow(() -> new RuntimeException("Medicamento no encontrado"));
        if (med.getStockDisponible() < req.cantidadDispensada())
            throw new RuntimeException("Stock insuficiente");

        Prescripcion presc = prescRepo.findById(req.prescripcionId())
                .orElseThrow(() -> new RuntimeException("Prescripción no encontrada"));
        Usuario farmaceutico = usuarioRepo.findById(farmaceuticoId)
                .orElseThrow(() -> new RuntimeException("Farmacéutico no encontrado"));
        Usuario paciente = usuarioRepo.findById(req.pacienteId())
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

        // Descontar stock
        med.setStockDisponible(med.getStockDisponible() - req.cantidadDispensada());
        med.setEstado(calcularEstado(med));
        medRepo.save(med);

        // Actualizar estado prescripción
        presc.setEstado(Prescripcion.EstadoPrescripcion.DISPENSADA);
        prescRepo.save(presc);

        Dispensacion disp = new Dispensacion();
        disp.setPrescripcion(presc);
        disp.setMedicamento(med);
        disp.setFarmaceutico(farmaceutico);
        disp.setPaciente(paciente);
        disp.setCantidadDispensada(req.cantidadDispensada());
        disp.setObservaciones(req.observaciones());
        disp = dispRepo.save(disp);

        return toDispensacionResumen(disp);
    }

    @Transactional
    public MedicamentoResumen actualizarStock(ActualizarStockRequest req) {
        MedicamentoInventario med = medRepo.findById(req.medicamentoId())
                .orElseThrow(() -> new RuntimeException("Medicamento no encontrado"));
        med.setStockDisponible(req.nuevoStock());
        med.setEstado(calcularEstado(med));
        return toResumen(medRepo.save(med));
    }

    @Transactional(readOnly = true)
    public List<DispensacionResumen> getDispensacionesPorPaciente(Long pacienteId) {
        return dispRepo.findByPacienteIdOrderByFechaDispensacionDesc(pacienteId)
                .stream().map(this::toDispensacionResumen).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DispensacionResumen> getTodasDispensaciones() {
        return dispRepo.findAll().stream().map(this::toDispensacionResumen).collect(Collectors.toList());
    }

    // ---- Helpers ----

    private MedicamentoInventario.EstadoMedicamento calcularEstado(MedicamentoInventario med) {
        if (med.getStockDisponible() <= 0) return MedicamentoInventario.EstadoMedicamento.AGOTADO;
        if (med.getFechaVencimiento() != null) {
            if (med.getFechaVencimiento().isBefore(LocalDate.now()))
                return MedicamentoInventario.EstadoMedicamento.VENCIDO;
            if (med.getFechaVencimiento().isBefore(LocalDate.now().plusMonths(3)))
                return MedicamentoInventario.EstadoMedicamento.POR_VENCER;
        }
        return MedicamentoInventario.EstadoMedicamento.DISPONIBLE;
    }

    private MedicamentoResumen toResumen(MedicamentoInventario m) {
        return new MedicamentoResumen(m.getId(), m.getNombreMedicamento(), m.getCodigoAtc(),
                m.getFormaFarmaceutica(), m.getConcentracion(), m.getStockDisponible(),
                m.getStockMinimo(), m.getFechaVencimiento(), m.getEstado(),
                m.getStockDisponible() <= m.getStockMinimo());
    }

    private DispensacionResumen toDispensacionResumen(Dispensacion d) {
        return new DispensacionResumen(d.getId(),
                d.getPrescripcion().getCodigoPrescripcion(),
                d.getMedicamento().getNombreMedicamento(),
                d.getPaciente().getNombreCompleto(),
                d.getFarmaceutico().getNombreCompleto(),
                d.getCantidadDispensada(),
                d.getFechaDispensacion());
    }
}

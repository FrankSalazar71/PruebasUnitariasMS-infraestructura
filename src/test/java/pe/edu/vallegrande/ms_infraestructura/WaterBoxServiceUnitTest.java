
package pe.edu.vallegrande.ms_infraestructura;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pe.edu.vallegrande.ms_infraestructura.application.services.impl.WaterBoxService;
import pe.edu.vallegrande.ms_infraestructura.application.services.impl.WaterBoxAssignmentService;
import pe.edu.vallegrande.ms_infraestructura.application.services.impl.WaterBoxTransferService;
import pe.edu.vallegrande.ms_infraestructura.infrastructure.dto.request.WaterBoxRequest;
import pe.edu.vallegrande.ms_infraestructura.infrastructure.dto.request.WaterBoxAssignmentRequest;
import pe.edu.vallegrande.ms_infraestructura.infrastructure.dto.request.WaterBoxTransferRequest;
import pe.edu.vallegrande.ms_infraestructura.infrastructure.dto.response.WaterBoxResponse;
import pe.edu.vallegrande.ms_infraestructura.infrastructure.dto.response.WaterBoxAssignmentResponse;
import pe.edu.vallegrande.ms_infraestructura.infrastructure.dto.response.WaterBoxTransferResponse;
import pe.edu.vallegrande.ms_infraestructura.infrastructure.repository.WaterBoxRepository;
import pe.edu.vallegrande.ms_infraestructura.infrastructure.repository.WaterBoxAssignmentRepository;
import pe.edu.vallegrande.ms_infraestructura.infrastructure.repository.WaterBoxTransferRepository;
import pe.edu.vallegrande.ms_infraestructura.domain.enums.BoxType;
import pe.edu.vallegrande.ms_infraestructura.domain.enums.Status;
import pe.edu.vallegrande.ms_infraestructura.infrastructure.exceptions.NotFoundException;
import java.util.Optional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;

public class WaterBoxServiceUnitTest {
    @Mock
    private WaterBoxRepository waterBoxRepository;
    @Mock
    private WaterBoxAssignmentRepository waterBoxAssignmentRepository;
    @Mock
    private WaterBoxTransferRepository waterBoxTransferRepository;

    @InjectMocks
    private WaterBoxService waterBoxService;
    @InjectMocks
    private WaterBoxAssignmentService waterBoxAssignmentService;
    @InjectMocks
    private WaterBoxTransferService waterBoxTransferService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registrarCajaDeAguaValida() {
    System.out.println("Ejecutando: registrarCajaDeAguaValida");
    WaterBoxRequest request = WaterBoxRequest.builder()
        .organizationId("ORG3")
        .boxCode("BX001")
        .boxType(BoxType.CAÑO)
        .installationDate(LocalDate.now())
        .build();
    WaterBoxResponse response = WaterBoxResponse.builder()
        .id(1L)
        .organizationId("ORG3")
        .boxCode("BX001")
        .boxType(BoxType.CAÑO)
        .installationDate(request.getInstallationDate())
        .status(Status.ACTIVE)
        .build();
    // Simular entidad y respuesta
    // No es necesario mockear findById aquí, solo save
    when(waterBoxRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    WaterBoxResponse result = waterBoxService.save(request);
    assertNotNull(result);
    assertEquals("BX001", result.getBoxCode());
    assertEquals(Status.ACTIVE, result.getStatus());
    System.out.println("✔ Prueba registrarCajaDeAguaValida completada correctamente");
    }

    @Test
    void asignarCajaDeAguaAUsuarioExistente() {
        WaterBoxAssignmentRequest request = WaterBoxAssignmentRequest.builder()
                .waterBoxId(1L)
                .userId("USR1")
                .startDate(LocalDateTime.now())
                .monthlyFee(new BigDecimal("10.00"))
                .build();
        WaterBoxAssignmentResponse response = WaterBoxAssignmentResponse.builder()
                .id(1L)
                .waterBoxId(1L)
                .userId("USR1")
                .startDate(request.getStartDate())
                .monthlyFee(request.getMonthlyFee())
                .status(Status.ACTIVE)
                .build();
    System.out.println("Ejecutando: asignarCajaDeAguaAUsuarioExistente");
    // Simular WaterBox existente y activa
    var waterBox = pe.edu.vallegrande.ms_infraestructura.domain.models.WaterBox.builder()
        .id(1L)
        .organizationId("ORG1")
        .boxCode("BX001")
        .boxType(BoxType.CAÑO)
        .installationDate(LocalDate.now())
        .status(Status.ACTIVE)
        .build();
    when(waterBoxRepository.findById(eq(1L))).thenReturn(Optional.of(waterBox));
    when(waterBoxAssignmentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    WaterBoxAssignmentResponse result = waterBoxAssignmentService.save(request);
    assertNotNull(result);
    assertEquals("USR1", result.getUserId());
    assertEquals(Status.ACTIVE, result.getStatus());
    System.out.println("✔ Prueba asignarCajaDeAguaAUsuarioExistente completada correctamente");
    }

    @Test
    void transferirCajaDeAguaEntreUsuarios() {
        WaterBoxTransferRequest request = WaterBoxTransferRequest.builder()
                .waterBoxId(1L)
                .oldAssignmentId(1L)
                .newAssignmentId(2L)
                .transferReason("Cambio de titular")
                .documents(Collections.emptyList())
                .build();
        WaterBoxTransferResponse response = WaterBoxTransferResponse.builder()
                .build();
    System.out.println("Ejecutando: transferirCajaDeAguaEntreUsuarios");
    // Simular WaterBox y asignaciones válidas
    var waterBox = pe.edu.vallegrande.ms_infraestructura.domain.models.WaterBox.builder()
        .id(1L)
        .organizationId("ORG1")
        .boxCode("BX001")
        .boxType(BoxType.CAÑO)
        .installationDate(LocalDate.now())
        .status(Status.ACTIVE)
        .currentAssignmentId(1L)
        .build();
    var oldAssignment = pe.edu.vallegrande.ms_infraestructura.domain.models.WaterBoxAssignment.builder()
        .id(1L)
        .waterBoxId(1L)
        .userId("USR1")
        .status(Status.ACTIVE)
        .build();
    var newAssignment = pe.edu.vallegrande.ms_infraestructura.domain.models.WaterBoxAssignment.builder()
        .id(2L)
        .waterBoxId(1L)
        .userId("USR2")
        .status(Status.ACTIVE)
        .build();
    when(waterBoxRepository.findById(eq(1L))).thenReturn(Optional.of(waterBox));
    when(waterBoxAssignmentRepository.findById(eq(1L))).thenReturn(Optional.of(oldAssignment));
    when(waterBoxAssignmentRepository.findById(eq(2L))).thenReturn(Optional.of(newAssignment));
    when(waterBoxTransferRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    WaterBoxTransferResponse result = waterBoxTransferService.save(request);
    assertNotNull(result);
    System.out.println("✔ Prueba transferirCajaDeAguaEntreUsuarios completada correctamente");
    }

    @Test
    void intentarAsignarCajaInexistente() {
    System.out.println("Ejecutando: intentarAsignarCajaInexistente");
        WaterBoxAssignmentRequest request = WaterBoxAssignmentRequest.builder()
                .waterBoxId(999L)
                .userId("USR1")
                .startDate(LocalDateTime.now())
                .monthlyFee(new BigDecimal("10.00"))
                .build();
    when(waterBoxRepository.findById(eq(999L))).thenReturn(Optional.empty());
        Exception exception = assertThrows(NotFoundException.class, () -> {
            waterBoxAssignmentService.save(request);
        });
        assertTrue(exception.getMessage().contains("no encontrada"));
    System.out.println("✔ Prueba intentarAsignarCajaInexistente completada correctamente");
    }
}

//mvn -Dtest=WaterBoxServiceUnitTest#registrarCajaDeAguaValida test
//mvn -Dtest=WaterBoxServiceUnitTest#asignarCajaDeAguaAUsuarioExistente test
//mvn -Dtest=WaterBoxServiceUnitTest#transferirCajaDeAguaEntreUsuarios test
//mvn -Dtest=WaterBoxServiceUnitTest#intentarAsignarCajaInexistente test
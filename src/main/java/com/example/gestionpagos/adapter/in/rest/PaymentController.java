package com.example.gestionpagos.adapter.in.rest;

import com.example.gestionpagos.adapter.in.rest.dto.PaymentRequest;
import com.example.gestionpagos.adapter.in.rest.dto.PaymentResponse;
import com.example.gestionpagos.application.port.in.PaymentUseCase;
import com.example.gestionpagos.domain.Payment;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Adaptador REST: expone la API de pagos.
 * Delega en el puerto de entrada (PaymentUseCase); las excepciones se traducen a HTTP en Fase 4.
 */
@RestController
@RequestMapping
public class PaymentController {

    private final PaymentUseCase paymentUseCase;

    public PaymentController(PaymentUseCase paymentUseCase) {
        this.paymentUseCase = paymentUseCase;
    }

    /**
     * Registra un pago. Validacion del body (400) y idempotencia (409) se manejan por excepciones.
     */
    @PostMapping("/payments")
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        Payment payment = paymentUseCase.registerPayment(
                request.getNumeroCredito(),
                request.getValor(),
                request.getFecha()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(payment));
    }

    /**
     * Lista los pagos de un credito ordenados por fecha. 404 si no hay pagos.
     */
    @GetMapping("/payments/{numeroCredito}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByNumeroCredito(@PathVariable String numeroCredito) {
        List<Payment> payments = paymentUseCase.listByNumeroCredito(numeroCredito);
        List<PaymentResponse> body = payments.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(body);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getNumeroCredito(),
                payment.getValor(),
                payment.getFecha()
        );
    }
}

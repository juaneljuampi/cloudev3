package cl.pedidos360.events;

import java.math.BigDecimal;
import java.time.Instant;

/** Event contract shared with the Pedidos API producer. */
public record OrderEvent(Long pedidoId, String cliente, String producto, int cantidad,
    BigDecimal total, String estado, Instant fecha) {}

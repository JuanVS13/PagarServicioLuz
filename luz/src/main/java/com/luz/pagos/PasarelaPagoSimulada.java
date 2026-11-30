package com.luz.pagos;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class PasarelaPagoSimulada implements PasarelaPago {

	@Override
	public String autorizar(Long adeudoId, String tarjetaUltimos4, BigDecimal importe) {
		return "SIM-" + UUID.randomUUID();
	}
}

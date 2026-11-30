package com.luz.pagos;

import java.math.BigDecimal;

public interface PasarelaPago {

	String autorizar(Long adeudoId, String tarjetaUltimos4, BigDecimal importe);
}

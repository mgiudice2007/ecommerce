package com.ecommerce.vuelos.service;

import com.ecommerce.vuelos.dto.embarque.EmbarqueResponse;

public interface EmbarqueService {

    EmbarqueResponse validar(String codigoEmbarque);

    EmbarqueResponse embarcar(String codigoEmbarque);
}

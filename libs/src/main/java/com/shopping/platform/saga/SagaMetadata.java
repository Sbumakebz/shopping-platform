package com.shopping.platform.saga;

import java.util.UUID;

public record SagaMetadata(
        UUID sagaId,
        String step,
        String correlationId
) {}

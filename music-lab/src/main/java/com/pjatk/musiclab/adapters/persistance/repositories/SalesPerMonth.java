package com.pjatk.musiclab.adapters.persistance.repositories;

import java.math.BigDecimal;

public record SalesPerMonth(String yearMonth, BigDecimal total) {
}

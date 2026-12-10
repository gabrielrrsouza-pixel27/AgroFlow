package com.agroflow.model;

public record AreaAgricola(double areaTotal, double areaTalhaoA, double areaTalhaoB) {
    public double areaUtilizada() {
        return areaTalhaoA + areaTalhaoB;
    }

    public double areaDisponivel() {
        return areaTotal - areaUtilizada();
    }

    public boolean operacaoPermitida() {
        return areaDisponivel() >= 0 && areaTotal > 0 && areaTalhaoA > 0 && areaTalhaoB > 0;
    }
}

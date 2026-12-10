record AreaAgricola(double areaTotal, double areaTalhaoA, double areaTalhaoB) {
    double areaUtilizada() {
        return areaTalhaoA + areaTalhaoB;
    }

    double areaDisponivel() {
        return areaTotal - areaUtilizada();
    }

    boolean operacaoPermitida() {
        return areaDisponivel() >= 0 && areaTotal > 0 && areaTalhaoA > 0 && areaTalhaoB > 0;
    }
}

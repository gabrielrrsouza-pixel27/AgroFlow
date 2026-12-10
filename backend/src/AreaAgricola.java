record AreaAgricola(double areaTotal, double areaTalhaoA, double areaTalhaoB) {
    double areaUtilizada() {
        return areaTalhaoA + areaTalhaoB;
    }

    double areaDisponivel() {
        return areaTotal - areaUtilizada();
    }
}

public class Main {
    public static void main(String[] args) {
        AreaAgricola area = new AreaAgricola(500.0, 200.0, 156.0);

        if (area.areaDisponivel() >= 0 && area.areaTotal() > 0
                && area.areaTalhaoA() > 0 && area.areaTalhaoB() > 0) {
            System.out.println("A operação é permitida.");
        } else {
            System.out.println("A operação não é permitida.");
        }

        System.out.println("Área total: " + area.areaTotal());
        System.out.println("Área utilizada: " + area.areaUtilizada());
        System.out.println("Área disponível: " + area.areaDisponivel());
    }
}

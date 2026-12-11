package com.agroflow;
import com.agroflow.model.AreaAgricola;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
class AreaAgricolaTest {
    @ParameterizedTest
    @CsvSource({"500,200,156,144,true","500,200,300,0,true","500,200,301,-1,false","500,0,156,344,false","500,200,-1,301,false","0,200,156,-356,false"})
    void preservaRegraOriginal(double total,double a,double b,double disponivel,boolean permitida) {
        var area=new AreaAgricola(total,a,b);
        assertEquals(disponivel,area.areaDisponivel());
        assertEquals(permitida,area.operacaoPermitida());
    }
}

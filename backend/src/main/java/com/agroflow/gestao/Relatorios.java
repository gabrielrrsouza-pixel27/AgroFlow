package com.agroflow.gestao;
import java.time.LocalDate;
import java.util.*;
import com.agroflow.seguranca.Titular;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api/v1")
public class Relatorios {
    private final NamedParameterJdbcTemplate db;
    public Relatorios(NamedParameterJdbcTemplate db) { this.db=db; }
    private static final String BASE = """
        with f as (select * from fazendas where dono=:dono and (:fazenda=0 or id=:fazenda)),
        t as (select t.* from talhoes t join f on f.id=t.fazenda_id),
        s as (select s.*,t.fazenda_id from safras s join t on t.id=s.talhao_id),
        d as (select d.*,s.fazenda_id from despesas d join s on s.id=d.safra_id where d.data between :inicio and :fim),
        c as (select c.*,s.fazenda_id from colheitas c join s on s.id=c.safra_id where c.data_colheita between :inicio and :fim)
        """;
    @GetMapping({"/dashboard","/relatorios"})
    public Map<String,Object> resumo(Authentication auth,@RequestParam(defaultValue="0") long fazenda,
            @RequestParam(defaultValue="1900-01-01") LocalDate inicio,@RequestParam(defaultValue="9999-12-31") LocalDate fim) {
        if(fim.isBefore(inicio)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Período inválido.");
        var p=Map.of("dono",Titular.daConta(auth),"fazenda",fazenda,"inicio",inicio,"fim",fim);
        var totais=db.queryForMap(BASE+"""
            , valores as (select (select count(*) from f) propriedades,
            coalesce((select sum(area_total) from f),0) area_total,
            coalesce((select sum(area_hectares) from t),0) area_utilizada,
            (select count(*) from s where status='ATIVA') safras_ativas,
            coalesce((select sum(valor) from d),0) custo_total,
            coalesce((select sum(quantidade_produzida) from c),0) producao_kg,
            coalesce((select sum(area_colhida) from c),0) area_colhida,
            (select count(*) from insumos i join f on f.id=i.fazenda_id where i.quantidade_estoque<i.estoque_minimo) estoque_baixo)
            select *,area_total-area_utilizada area_disponivel,custo_total/nullif(area_utilizada,0) custo_hectare,
            producao_kg/nullif(area_colhida,0) produtividade,custo_total/nullif(producao_kg,0) custo_kg from valores
            """,p);
        var fazendas=db.queryForList(BASE+"""
            select f.id,f.nome,f.area_total,coalesce(sum(c.quantidade_produzida),0) producao_kg,
            sum(c.quantidade_produzida)/nullif(sum(c.area_colhida),0) produtividade,
            coalesce((select sum(valor) from d where d.fazenda_id=f.id),0) custo
            from f left join c on c.fazenda_id=f.id group by f.id,f.nome,f.area_total order by f.nome
            """,p);
        var despesas=db.queryForList(BASE+"select to_char(data,'YYYY-MM') mes,sum(valor) valor from d group by 1 order by 1",p);
        var culturas=db.queryForList(BASE+"select cultura,count(*) safras from s where data_plantio between :inicio and :fim group by cultura order by 2 desc",p);
        return Map.of("totais",totais,"fazendas",fazendas,"despesas",despesas,"culturas",culturas);
    }
}

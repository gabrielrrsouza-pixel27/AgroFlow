package com.agroflow.gestao;
import java.util.*;
import com.agroflow.seguranca.Titular;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

@RestController
@RequestMapping("/api/v1")
public class GestaoController {
    private final GestaoService service;
    private final ObjectMapper mapper;
    public GestaoController(GestaoService service, ObjectMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }
    private Map<String,Object> salvar(String modulo, Long id, Object dados, Authentication auth) {
        Map<String,Object> campos = mapper.convertValue(dados, new TypeReference<LinkedHashMap<String,Object>>() {});
        return service.salvar(modulo, Titular.daConta(auth), id, campos);
    }
    @PostMapping("/fazendas") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> criarFazenda(@Valid @RequestBody Dados.Fazenda dados, Authentication auth) {
        return salvar("fazendas", null, dados, auth);
    }
    @PutMapping("/fazendas/{id}")
    public Map<String,Object> editarFazenda(@PathVariable long id, @Valid @RequestBody Dados.Fazenda dados, Authentication auth) {
        return salvar("fazendas", id, dados, auth);
    }
    @PostMapping("/talhoes") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> criarTalhao(@Valid @RequestBody Dados.Talhao dados, Authentication auth) {
        return salvar("talhoes", null, dados, auth);
    }
    @PutMapping("/talhoes/{id}")
    public Map<String,Object> editarTalhao(@PathVariable long id, @Valid @RequestBody Dados.Talhao dados, Authentication auth) {
        return salvar("talhoes", id, dados, auth);
    }
    @PostMapping("/safras") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> criarSafra(@Valid @RequestBody Dados.Safra dados, Authentication auth) {
        return salvar("safras", null, dados, auth);
    }
    @PutMapping("/safras/{id}")
    public Map<String,Object> editarSafra(@PathVariable long id, @Valid @RequestBody Dados.Safra dados, Authentication auth) {
        return salvar("safras", id, dados, auth);
    }
    @PostMapping("/insumos") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> criarInsumo(@Valid @RequestBody Dados.Insumo dados, Authentication auth) {
        return salvar("insumos", null, dados, auth);
    }
    @PutMapping("/insumos/{id}")
    public Map<String,Object> editarInsumo(@PathVariable long id, @Valid @RequestBody Dados.Insumo dados, Authentication auth) {
        return salvar("insumos", id, dados, auth);
    }
    @PostMapping("/despesas") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> criarDespesa(@Valid @RequestBody Dados.Despesa dados, Authentication auth) {
        return salvar("despesas", null, dados, auth);
    }
    @PutMapping("/despesas/{id}")
    public Map<String,Object> editarDespesa(@PathVariable long id, @Valid @RequestBody Dados.Despesa dados, Authentication auth) {
        return salvar("despesas", id, dados, auth);
    }
    @PostMapping("/colheitas") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> criarColheita(@Valid @RequestBody Dados.Colheita dados, Authentication auth) {
        return salvar("colheitas", null, dados, auth);
    }
    @PutMapping("/colheitas/{id}")
    public Map<String,Object> editarColheita(@PathVariable long id, @Valid @RequestBody Dados.Colheita dados, Authentication auth) {
        return salvar("colheitas", id, dados, auth);
    }
    @GetMapping("/{modulo}")
    public List<Map<String,Object>> listar(@PathVariable String modulo, Authentication auth,
            @RequestParam(defaultValue="0") int pagina, @RequestParam(defaultValue="50") int tamanho,
            @RequestParam(defaultValue="desc") String ordem, @RequestParam(defaultValue="") String busca) {
        return service.listar(modulo, Titular.daConta(auth), pagina, tamanho, ordem, busca);
    }
    @GetMapping("/{modulo}/{id}")
    public Map<String,Object> obter(@PathVariable String modulo,@PathVariable long id,Authentication auth) {
        return service.obter(modulo, Titular.daConta(auth), id);
    }
    @DeleteMapping("/{modulo}/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String modulo,@PathVariable long id,Authentication auth) {
        service.excluir(modulo, Titular.daConta(auth), id);
    }
    @PostMapping("/estoque/{tipo}") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> movimentar(@PathVariable String tipo,@Valid @RequestBody Dados.Movimento dados,Authentication auth) {
        return service.movimentar(Titular.daConta(auth), Long.parseLong(auth.getName()), tipo, dados);
    }
}
